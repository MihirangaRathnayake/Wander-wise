package lk.nibm.kd.hdse251f.wanderwise.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    width: Dp = 100.dp,
    height: Dp = 16.dp,
    cornerRadius: Dp = 8.dp
) {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f),
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim.value, y = translateAnim.value)
    )

    Spacer(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
    )
}

@Composable
fun ShimmerCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.LightGray.copy(alpha = 0.1f))
            .padding(20.dp)
    ) {
        ShimmerBox(width = 180.dp, height = 20.dp)
        Spacer(modifier = Modifier.height(12.dp))
        ShimmerBox(width = 240.dp, height = 14.dp)
        Spacer(modifier = Modifier.height(8.dp))
        ShimmerBox(width = 140.dp, height = 14.dp)
    }
}

@Composable
fun ShimmerWeatherCard(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.LightGray.copy(alpha = 0.1f))
            .padding(20.dp)
    ) {
        ShimmerBox(width = 80.dp, height = 80.dp, cornerRadius = 12.dp)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            ShimmerBox(width = 100.dp, height = 16.dp)
            Spacer(modifier = Modifier.height(8.dp))
            ShimmerBox(width = 60.dp, height = 32.dp)
            Spacer(modifier = Modifier.height(8.dp))
            ShimmerBox(width = 120.dp, height = 14.dp)
        }
    }
}

