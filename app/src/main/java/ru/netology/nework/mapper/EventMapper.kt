package ru.netology.nework.mapper

import ru.netology.nework.dto.Event
import ru.netology.nework.entity.EventEntity

fun EventEntity.toDto() = Event(
    id,
    authorId,
    author,
    authorJob,
    authorAvatar,
    content,
    datetime,
    published,
    coords,
    type,
    likeOwnerIds,
    likedByMe,
    speakerIds,
    participantsIds,
    participatedByMe,
    attachment,
    link,
    speakers,
    participants,
    users
)

fun Event.toEntity() = EventEntity(
    id,
    authorId,
    author,
    authorJob,
    authorAvatar,
    content,
    datetime,
    published,
    coords,
    type,
    likeOwnerIds,
    likedByMe,
    speakerIds,
    participantsIds,
    participatedByMe,
    attachment,
    link,
    speakers ?: emptyList(),
    participants ?: emptyList(),
    users
)

fun List<EventEntity>.toDto(): List<Event> = map(EventEntity::toDto)
fun List<Event>.toEntity(): List<EventEntity> = map(Event::toEntity)
