package ru.netology.nework.dto

enum class AttachmentType {
    IMAGE, VIDEO, AUDIO
}

data class Attachment(
    val url: String,
    val type: AttachmentType,
)

data class Coordinates(
    val lat: Double,
    val long: Double,
)

interface FeedItem {
    val id: Long
    val authorId: Long
    val author: String
    val authorJob: String?
    val authorAvatar: String?
    val content: String
    val published: String
    val coords: Coordinates?
    val link: String?
    val likeOwnerIds: Set<Long>
    val likedByMe: Boolean
    val attachment: Attachment?
    val users: Map<Long, UserPreview>
}

data class Post(
    override val id: Long,
    override val authorId: Long,
    override val author: String,
    override val authorJob: String? = null,
    override val authorAvatar: String? = null,
    override val content: String,
    override val published: String,
    override val coords: Coordinates? = null,
    override val link: String? = null,
    val mentionIds: Set<Long> = emptySet(),
    val mentionedMe: Boolean = false,
    override val likeOwnerIds: Set<Long> = emptySet(),
    override val likedByMe: Boolean = false,
    override val attachment: Attachment? = null,
    override val users: Map<Long, UserPreview> = emptyMap(),
) : FeedItem

data class UserPreview(
    val id: Long,
    val name: String,
    val avatar: String? = null,
)

data class Token(
    val id: Long,
    val token: String,
    val avatar: String? = null,
    val name: String? = null,
)

data class Job(
    val id: Long,
    val name: String,
    val position: String,
    val start: String,
    val finish: String? = null,
    val link: String? = null,
)

data class JobItem(val job: Job) : DisplayableItem {
    override val id: Long = job.id
}

data class Media(val url: String)

enum class EventType {
    OFFLINE, ONLINE
}

data class Event(
    override val id: Long,
    override val authorId: Long,
    override val author: String,
    override val authorJob: String? = null,
    override val authorAvatar: String? = null,
    override val content: String,
    val datetime: String,
    override val published: String,
    override val coords: Coordinates? = null,
    val type: EventType,
    override val likeOwnerIds: Set<Long> = emptySet(),
    override val likedByMe: Boolean = false,
    val speakerIds: Set<Long> = emptySet(),
    val participantsIds: Set<Long> = emptySet(),
    val participatedByMe: Boolean = false,
    override val attachment: Attachment? = null,
    override val link: String? = null,
    val speakers: List<UserPreview>? = null,
    val participants: List<UserPreview>? = null,
    override val users: Map<Long, UserPreview> = emptyMap(),
) : FeedItem

data class UserResponse(
    val id: Long,
    val login: String,
    val name: String,
    val avatar: String? = null,
)

fun UserResponse.toPreview() = UserPreview(id, name, avatar)
