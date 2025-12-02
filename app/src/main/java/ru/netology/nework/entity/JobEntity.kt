package ru.netology.nework.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class JobEntity(
    @PrimaryKey
    val id: Long,
    val ownerId: Long,
    val name: String,
    val position: String,
    val start: String,
    val finish: String?,
    val link: String?,
)
