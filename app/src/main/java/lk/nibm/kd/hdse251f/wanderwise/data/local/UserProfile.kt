package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String = "",
    val phone: String? = null,
    val profileImageUri: String? = null
)
