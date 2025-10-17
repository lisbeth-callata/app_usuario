package com.ecocollet.user.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CollectionRequest(
    val id: Long,
    val code: String,
    val material: String,
    val description: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String?,
    val weight: Double?,
    val latitude: Double?,
    val longitude: Double?,
    val address: String?
) : Parcelable

data class CreateRequestRequest(
    val material: String,
    val description: String,
    val latitude: Double?,
    val longitude: Double?,
    val address: String?,
    val district: String?,
    val province: String?,
    val region: String?,
    val addressUser: String?,
    val reference: String?
)