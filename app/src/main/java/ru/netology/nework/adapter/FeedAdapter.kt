package ru.netology.nework.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.databinding.ItemEventBinding
import ru.netology.nework.databinding.ItemJobBinding
import ru.netology.nework.databinding.ItemPostBinding
import ru.netology.nework.databinding.ItemUserBinding
import ru.netology.nework.dto.Attachment
import ru.netology.nework.dto.AttachmentType
import ru.netology.nework.dto.DisplayableItem
import ru.netology.nework.dto.EventItem
import ru.netology.nework.dto.JobItem
import ru.netology.nework.dto.PostItem
import ru.netology.nework.dto.UserItem
import ru.netology.nework.dto.UserResponse
import ru.netology.nework.util.AvatarGenerator
import ru.netology.nework.util.VideoUtils
import ru.netology.nework.util.formatDate

interface OnInteractionListener {
    fun onEdit(item: DisplayableItem) {}
    fun onRemove(item: DisplayableItem) {}
    fun onItemClick(item: DisplayableItem) {}
    fun onAvatarClick(item: DisplayableItem) {}
    fun onLike(item: DisplayableItem) {}
    fun onShare(item: DisplayableItem) {}
    fun onParticipate(item: DisplayableItem) {}
    fun onPlayMedia(item: DisplayableItem) {}
}

interface SelectionInteractionListener : OnInteractionListener {
    fun isUserSelected(userId: Long): Boolean
}

class FeedAdapter(private val onInteractionListener: OnInteractionListener) :
    ListAdapter<DisplayableItem, RecyclerView.ViewHolder>(FeedDiffCallback()) {

    var currentUserId: Long = 0L
    var isProfileOwner: Boolean = false
    private var exoPlayer: ExoPlayer? = null
    private var playingItem: DisplayableItem? = null

    fun releasePlayer() {
        exoPlayer?.release()
        exoPlayer = null
        playingItem = null
        notifyDataSetChanged()
    }

    fun playMedia(item: DisplayableItem) {
        val feedItem = when (item) {
            is PostItem -> item.post
            is EventItem -> item.event
            else -> null
        }
        val attachmentUrl = feedItem?.attachment?.url ?: return

        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder((onInteractionListener as Fragment).requireContext()).build()
        }

        val previousPlayingItem = playingItem
        if (previousPlayingItem == item) {
            if (exoPlayer?.isPlaying == true) {
                exoPlayer?.pause()
            } else {
                exoPlayer?.play()
            }
            notifyItemChanged(currentList.indexOf(item))
            return
        }

        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()

        val mediaItem =
            androidx.media3.common.MediaItem.fromUri(attachmentUrl)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.prepare()
        exoPlayer?.play()

        playingItem = item

        previousPlayingItem?.let {
            val position = currentList.indexOf(it)
            if (position != -1) {
                notifyItemChanged(position)
            }
        }
        val position = currentList.indexOf(item)
        if (position != -1) {
            notifyItemChanged(position)
        }
    }


    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is PostItem -> VIEW_TYPE_POST
            is EventItem -> VIEW_TYPE_EVENT
            is UserItem -> VIEW_TYPE_USER
            is JobItem -> VIEW_TYPE_JOB
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_POST -> {
                val binding = ItemPostBinding.inflate(inflater, parent, false)
                PostViewHolder(binding, onInteractionListener)
            }
            VIEW_TYPE_EVENT -> {
                val binding = ItemEventBinding.inflate(inflater, parent, false)
                EventViewHolder(binding, onInteractionListener)
            }
            VIEW_TYPE_USER -> {
                val binding = ItemUserBinding.inflate(inflater, parent, false)
                FeedUserViewHolder(binding, onInteractionListener)
            }
            VIEW_TYPE_JOB -> {
                val binding = ItemJobBinding.inflate(inflater, parent, false)
                JobViewHolder(binding, onInteractionListener)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        val isPlaying = item.id == playingItem?.id && exoPlayer?.isPlaying == true

        when (holder) {
            is PostViewHolder -> {
                val postItem = item as PostItem
                holder.bind(
                    postItem,
                    postItem.post.authorId == currentUserId && currentUserId != 0L,
                    isPlaying,
                    exoPlayer
                )
            }
            is EventViewHolder -> {
                val eventItem = item as EventItem
                holder.bind(
                    eventItem,
                    eventItem.event.authorId == currentUserId && currentUserId != 0L,
                    isPlaying,
                    exoPlayer
                )
            }
            is FeedUserViewHolder -> {
                val userItem = item as UserItem
                val isSelected =
                    (onInteractionListener as? SelectionInteractionListener)?.isUserSelected(userItem.user.id)
                        ?: false
                holder.bind(userItem.user, isSelected)
            }
            is JobViewHolder -> holder.bind(
                item as JobItem,
                isProfileOwner && currentUserId != 0L
            )
        }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is BaseViewHolder) {
            holder.onViewRecycled()
        }
    }

    private fun showMenu(view: View, item: DisplayableItem) {
        PopupMenu(view.context, view).apply {
            inflate(R.menu.item_menu)
            setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_edit -> {
                        onInteractionListener.onEdit(item)
                        true
                    }
                    R.id.action_remove -> {
                        onInteractionListener.onRemove(item)
                        true
                    }
                    else -> false
                }
            }
        }.show()
    }


    inner class PostViewHolder(
        private val binding: ItemPostBinding,
        private val onInteractionListener: OnInteractionListener
    ) : BaseViewHolder(binding.root) {
        override fun onViewRecycled() {
            binding.videoPlayer.player = null
            binding.audioPlayer.player = null
        }

        fun bind(
            item: PostItem,
            isOwner: Boolean,
            isPlaying: Boolean,
            exoPlayer: ExoPlayer?
        ) {
            val post = item.post
            binding.author.text = post.author
            binding.published.text = formatDate(post.published)
            binding.content.text = post.content
            binding.like.isChecked = post.likedByMe
            binding.like.setIconResource(if (post.likedByMe) R.drawable.ic_like else R.drawable.ic_un_like)
            binding.like.text = post.likeOwnerIds.size.toString()
            val placeholder = AvatarGenerator.createAvatar(post.authorId, post.author)
            binding.avatar.load(post.authorAvatar) {
                placeholder(placeholder)
                error(placeholder)
                transformations(CircleCropTransformation())
            }

            binding.avatar.setOnClickListener { onInteractionListener.onAvatarClick(item) }
            binding.like.setOnClickListener { onInteractionListener.onLike(item) }
            binding.share.setOnClickListener { onInteractionListener.onShare(item) }
            binding.root.setOnClickListener { onInteractionListener.onItemClick(item) }

            bindAttachment(
                post.attachment,
                binding.imageAttachment,
                binding.videoThumbnail,
                binding.videoPlayer,
                binding.playButton,
                binding.audioPlayer,
                isPlaying,
                exoPlayer,
            ) { onInteractionListener.onPlayMedia(item) }


            post.link?.let {
                binding.link.text = it
                binding.link.isVisible = true
            } ?: run {
                binding.link.isVisible = false
            }

            binding.menu.isVisible = isOwner
            binding.menu.setOnClickListener { showMenu(it, item) }
        }
    }

    inner class EventViewHolder(
        private val binding: ItemEventBinding,
        private val onInteractionListener: OnInteractionListener
    ) : BaseViewHolder(binding.root) {
        override fun onViewRecycled() {
            binding.videoPlayer.player = null
            binding.audioPlayer.player = null
        }

        fun bind(
            item: EventItem,
            isOwner: Boolean,
            isPlaying: Boolean,
            exoPlayer: ExoPlayer?
        ) {
            val event = item.event
            binding.author.text = event.author
            binding.published.text = formatDate(event.published)
            binding.content.text = event.content
            binding.like.isChecked = event.likedByMe
            binding.like.setIconResource(if (event.likedByMe) R.drawable.ic_like else R.drawable.ic_un_like)
            binding.like.text = event.likeOwnerIds.size.toString()
            val placeholder = AvatarGenerator.createAvatar(event.authorId, event.author)
            binding.avatar.load(event.authorAvatar) {
                placeholder(placeholder)
                error(placeholder)
                transformations(CircleCropTransformation())
            }

            binding.avatar.setOnClickListener { onInteractionListener.onAvatarClick(item) }
            binding.like.setOnClickListener { onInteractionListener.onLike(item) }
            binding.share.setOnClickListener { onInteractionListener.onShare(item) }
            binding.root.setOnClickListener { onInteractionListener.onItemClick(item) }

            bindAttachment(
                event.attachment,
                binding.imageAttachment,
                binding.videoThumbnail,
                binding.videoPlayer,
                binding.playButton,
                binding.audioPlayer,
                isPlaying,
                exoPlayer,
            ) { onInteractionListener.onPlayMedia(item) }

            event.link?.let {
                binding.link.text = it
                binding.link.isVisible = true
            } ?: run {
                binding.link.isVisible = false
            }

            binding.datetime.text = formatDate(event.datetime)
            binding.type.text = event.type.toString()
            binding.mentioned.isChecked = event.participatedByMe
            binding.mentioned.text = event.participantsIds.size.toString()
            binding.mentioned.setOnClickListener { onInteractionListener.onParticipate(item) }

            binding.menu.isVisible = isOwner
            binding.menu.setOnClickListener { showMenu(it, item) }
        }
    }

    inner class JobViewHolder(
        private val binding: ItemJobBinding,
        private val onInteractionListener: OnInteractionListener
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: JobItem, isOwner: Boolean) {
            val job = item.job
            binding.company.text = job.name
            binding.position.text = job.position
            val formattedStart = formatDate(job.start)
            val formattedFinish = job.finish?.let { formatDate(it) } ?: "..."
            binding.experience.text = "$formattedStart - $formattedFinish"

            job.link?.let {
                binding.link.text = it
                binding.link.isVisible = true
            } ?: run {
                binding.link.isVisible = false
            }

            binding.root.setOnClickListener {
                onInteractionListener.onItemClick(item)
            }

            binding.menu.isVisible = isOwner
            binding.menu.setOnClickListener { showMenu(it, item) }
        }
    }


    companion object {
        private const val VIEW_TYPE_POST = 1
        private const val VIEW_TYPE_EVENT = 2
        private const val VIEW_TYPE_USER = 3
        private const val VIEW_TYPE_JOB = 4
    }
}

abstract class BaseViewHolder(
    itemView: android.view.View,
) : RecyclerView.ViewHolder(itemView) {
    open fun onViewRecycled() {}

    protected fun bindAttachment(
        attachment: Attachment?,
        imageAttachment: android.widget.ImageView,
        videoThumbnail: android.widget.ImageView,
        videoPlayer: androidx.media3.ui.PlayerView,
        playButton: android.view.View,
        audioPlayer: androidx.media3.ui.PlayerView,
        isPlaying: Boolean,
        exoPlayer: ExoPlayer?,
        onPlay: () -> Unit
    ) {
        attachment?.let {
            when (it.type) {
                AttachmentType.IMAGE -> {
                    imageAttachment.isVisible = true
                    videoThumbnail.isVisible = false
                    videoPlayer.isVisible = false
                    playButton.isVisible = false
                    audioPlayer.isVisible = false
                    imageAttachment.load(it.url)
                }

                AttachmentType.VIDEO -> {
                    imageAttachment.isVisible = false
                    videoPlayer.isVisible = false
                    audioPlayer.isVisible = false

                    if (isPlaying) {
                        videoThumbnail.isVisible = false
                        playButton.isVisible = false
                        videoPlayer.isVisible = true
                        videoPlayer.player = exoPlayer
                    } else {
                        videoThumbnail.isVisible = true
                        playButton.isVisible = true
                        videoPlayer.isVisible = false
                        videoPlayer.player = null

                        itemView.findViewTreeLifecycleOwner()?.lifecycleScope?.launch {
                            val thumbnail = VideoUtils.extractThumbnail(it.url)
                            if (thumbnail != null) {
                                videoThumbnail.setImageBitmap(thumbnail)
                            }
                        }
                    }

                    playButton.setOnClickListener { onPlay() }
                    videoPlayer.setOnClickListener { onPlay() }
                }

                AttachmentType.AUDIO -> {
                    imageAttachment.isVisible = false
                    videoThumbnail.isVisible = false
                    videoPlayer.isVisible = false
                    playButton.isVisible = false
                    audioPlayer.isVisible = true

                    if (isPlaying) {
                        audioPlayer.player = exoPlayer
                    } else {
                        audioPlayer.player = null
                    }
                    audioPlayer.setOnClickListener { onPlay() }
                }
            }
        } ?: run {
            imageAttachment.isVisible = false
            videoThumbnail.isVisible = false
            videoPlayer.isVisible = false
            playButton.isVisible = false
            audioPlayer.isVisible = false
        }
    }
}


class FeedUserViewHolder(
    private val binding: ItemUserBinding,
    private val onInteractionListener: OnInteractionListener
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(user: UserResponse, isSelected: Boolean) {
        binding.login.text = user.login
        binding.name.text = user.name
        val placeholder = ru.netology.nework.util.AvatarGenerator.createAvatar(user.id, user.name)
        binding.avatar.load(user.avatar) {
            placeholder(placeholder)
            error(placeholder)
            transformations(coil.transform.CircleCropTransformation())
        }
        binding.root.setBackgroundColor(
            if (isSelected) itemView.context.getColor(R.color.selected_user_background) else android.graphics.Color.TRANSPARENT
        )

        binding.root.setOnClickListener {
            onInteractionListener.onItemClick(UserItem(user))
        }
    }
}

class FeedDiffCallback : DiffUtil.ItemCallback<DisplayableItem>() {
    override fun areItemsTheSame(oldItem: DisplayableItem, newItem: DisplayableItem): Boolean {
        if (oldItem::class != newItem::class) {
            return false
        }
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: DisplayableItem, newItem: DisplayableItem): Boolean {
        return oldItem == newItem
    }

    override fun getChangePayload(oldItem: DisplayableItem, newItem: DisplayableItem): Any? {
        if (oldItem::class != newItem::class) {
            return null
        }
        val oldPost = (oldItem as? PostItem)?.post
        val newPost = (newItem as? PostItem)?.post
        val oldEvent = (oldItem as? EventItem)?.event
        val newEvent = (newItem as? EventItem)?.event

        val payload = mutableMapOf<String, Any>()

        if (oldPost?.likedByMe != newPost?.likedByMe) {
            payload["likedByMe"] = newPost?.likedByMe as Any
        }
        if (oldPost?.likeOwnerIds?.size != newPost?.likeOwnerIds?.size) {
            payload["likes"] = newPost?.likeOwnerIds?.size as Any
        }
        if (oldEvent?.likedByMe != newEvent?.likedByMe) {
            payload["likedByMe"] = newEvent?.likedByMe as Any
        }
        if (oldEvent?.likeOwnerIds?.size != newEvent?.likeOwnerIds?.size) {
            payload["likes"] = newEvent?.likeOwnerIds?.size as Any
        }
        if (oldEvent?.participatedByMe != newEvent?.participatedByMe) {
            payload["participatedByMe"] = newEvent?.participatedByMe as Any
        }
        if (oldEvent?.participantsIds?.size != newEvent?.participantsIds?.size) {
            payload["participants"] = newEvent?.participantsIds?.size as Any
        }

        return if (payload.isEmpty()) null else payload
    }
}
