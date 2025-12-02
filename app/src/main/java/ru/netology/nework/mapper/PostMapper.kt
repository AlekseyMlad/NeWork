package ru.netology.nework.mapper

import ru.netology.nework.dto.Post
import ru.netology.nework.entity.PostEntity

fun PostEntity.toDto() = Post(
    id,
    authorId,
    author,
    authorJob,
    authorAvatar,
    content,
    published,
    coords,
    link,
    mentionIds,
    mentionedMe,
    likeOwnerIds,
    likedByMe,
    attachment,
    users,
)

fun Post.toEntity() = PostEntity(
    id,
    authorId,
    author,
    authorAvatar,
    authorJob,
    content,
    published,
    coords,
    link,
    likeOwnerIds,
    mentionIds,
    mentionedMe,
    likedByMe,
    attachment,
    users
)

fun List<PostEntity>.toDto(): List<Post> = map(PostEntity::toDto)
fun List<Post>.toEntity(): List<PostEntity> = map(Post::toEntity)
