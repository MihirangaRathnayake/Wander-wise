package lk.nibm.kd.hdse251f.wanderwise.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RatingBar(
    rating: Float,
    modifier: Modifier = Modifier,
    starSize: Dp = 24.dp,
    starColor: Color = Color(0xFFFFC107),
    onRatingChanged: ((Float) -> Unit)? = null
) {
    Row(modifier = modifier) {
        for (i in 1..5) {
            val icon = when {
                i <= rating.toInt() -> Icons.Filled.Star
                i - 0.5f <= rating -> Icons.Filled.StarHalf
                else -> Icons.Filled.StarBorder
            }
            Icon(
                imageVector = icon,
                contentDescription = "Star $i",
                tint = starColor,
                modifier = Modifier
                    .size(starSize)
                    .then(
                        if (onRatingChanged != null)
                            Modifier.clickable { onRatingChanged(i.toFloat()) }
                        else Modifier
                    )
            )
        }
    }
}

