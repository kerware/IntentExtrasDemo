package com.kerware.shared

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserProfile(
    val id: Long,
    val displayName: String,
    val score: Int
) : Parcelable