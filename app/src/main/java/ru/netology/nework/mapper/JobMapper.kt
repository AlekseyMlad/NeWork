package ru.netology.nework.mapper

import ru.netology.nework.dto.Job
import ru.netology.nework.entity.JobEntity

fun JobEntity.toDto() = Job(
    id,
    name,
    position,
    start,
    finish,
    link
)

fun Job.toEntity(ownerId: Long) = JobEntity(
    id,
    ownerId,
    name,
    position,
    start,
    finish,
    link
)

fun List<JobEntity>.toDto(): List<Job> = map(JobEntity::toDto)
fun List<Job>.toEntity(ownerId: Long): List<JobEntity> = map { it.toEntity(ownerId) }
