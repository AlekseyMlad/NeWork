package ru.netology.nework.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import coil.load
import kotlinx.coroutines.launch
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem
import java.time.OffsetDateTime
import com.google.android.material.imageview.ShapeableImageView
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.R
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.databinding.FragmentPostDetailsBinding
import ru.netology.nework.dto.AttachmentType
import ru.netology.nework.dto.UserPreview
import ru.netology.nework.util.PlayerLifecycleObserver
import ru.netology.nework.util.AvatarGenerator
import ru.netology.nework.viewmodel.PostDetailsViewModel
import ru.netology.nework.viewmodel.PostViewModel
import javax.inject.Inject

@AndroidEntryPoint
class PostDetailsFragment : Fragment() {

    @Inject
    lateinit var appAuth: AppAuth

    private val viewModel: PostDetailsViewModel by viewModels()
    private val postViewModel: PostViewModel by activityViewModels()


    private var _binding: FragmentPostDetailsBinding? = null
    private val binding get() = _binding!!

    private var player: ExoPlayer? = null
    private lateinit var playerObserver: PlayerLifecycleObserver


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostDetailsBinding.inflate(inflater, container, false)

        player = ExoPlayer.Builder(requireContext()).build()
        playerObserver = PlayerLifecycleObserver(player)
        lifecycle.addObserver(playerObserver)

        viewModel.data.observe(viewLifecycleOwner) { post ->
            if (post == null) {
                findNavController().navigateUp()
                return@observe
            }

            binding.author.text = post.author
            binding.published.text = post.published
            binding.content.text = post.content
            val placeholder = AvatarGenerator.createAvatar(post.authorId, post.author)
            binding.avatar.load(post.authorAvatar) {
                placeholder(placeholder)
                error(placeholder)
            }
            binding.avatar.setOnClickListener {
                findNavController().navigate(
                    R.id.action_global_userDetailsFragment,
                    bundleOf("userId" to post.authorId)
                )
            }
            binding.authorJob.text = post.authorJob ?: "В поиске работы"

            binding.like.isChecked = post.likedByMe
            binding.likeCount.text = post.likeOwnerIds.size.toString()


            val likers = post.likeOwnerIds.mapNotNull { id ->
                post.users[id]?.let {
                    UserPreview(id = id, name = it.name, avatar = it.avatar)
                }
            }
            setupAvatarChain(
                binding.likersAvatarsChain.root,
                likers,
                onAvatarClick = { user ->
                    if (user.id != 0L) {
                        findNavController().navigate(
                            R.id.action_global_userDetailsFragment,
                            bundleOf("userId" to user.id)
                        )
                    }
                },
                onMoreClick = {
                    findNavController().navigate(
                        R.id.action_postDetailsFragment_to_likersListFragment,
                        bundleOf("likerIds" to post.likeOwnerIds.toLongArray())
                    )
                }
            )

            val mentioned = post.mentionIds.mapNotNull { id ->
                post.users[id]?.let {
                    UserPreview(id = id, name = it.name, avatar = it.avatar)
                }
            }
            setupAvatarChain(
                binding.mentionedAvatarsChain.root,
                mentioned,
                onAvatarClick = { user ->
                    if (user.id != 0L) {
                        findNavController().navigate(
                            R.id.action_global_userDetailsFragment,
                            bundleOf("userId" to user.id)
                        )
                    }
                },
                onMoreClick = {
                    findNavController().navigate(
                        R.id.action_postDetailsFragment_to_mentionedListFragment,
                        bundleOf("mentionedIds" to post.mentionIds.toLongArray())
                    )
                }
            )
            binding.mentionedContainer.isVisible = mentioned.isNotEmpty()
            binding.mentionedCount.text = mentioned.size.toString()

            binding.menu.isVisible = post.authorId == appAuth.authState.value.id

            post.coords?.let {
                binding.map.isVisible = true
                val map = binding.map.mapWindow.map
                map.move(
                    CameraPosition(Point(it.lat, it.long), 15.0f, 0.0f, 0.0f)
                )
                map.mapObjects.addPlacemark().apply {
                    geometry = Point(it.lat, it.long)
                    setIcon(
                        com.yandex.runtime.image.ImageProvider.fromResource(
                            requireContext(),
                            R.drawable.ic_location_on
                        )
                    )
                }
            } ?: run {
                binding.map.isVisible = false
            }

            binding.attachmentContainer.isVisible = post.attachment != null

            player?.stop()
            player?.clearMediaItems()
            binding.videoPlayer.player = null
            binding.audioPlayer.player = null

            if (post.attachment != null) {
                when (post.attachment.type) {
                    AttachmentType.IMAGE -> {
                        binding.imageAttachment.isVisible = true
                        binding.videoThumbnail.isVisible = false
                        binding.videoPlayer.isVisible = false
                        binding.audioPlayer.isVisible = false
                        binding.videoPlayButton.isVisible = false
                        binding.imageAttachment.load(post.attachment.url)
                        binding.imageAttachment.setOnClickListener { _ ->
                            findNavController().navigate(
                                R.id.action_global_imagePreviewFragment,
                                bundleOf("imageUrl" to post.attachment.url)
                            )
                        }
                    }
                    AttachmentType.VIDEO -> {
                        binding.imageAttachment.isVisible = false
                        binding.videoPlayer.isVisible = false
                        binding.audioPlayer.isVisible = false
                        binding.videoThumbnail.isVisible = true
                        binding.videoPlayButton.isVisible = true

                        viewLifecycleOwner.lifecycleScope.launch {
                            val thumbnail = ru.netology.nework.util.VideoUtils.extractThumbnail(post.attachment.url)
                            if (thumbnail != null) {
                                binding.videoThumbnail.setImageBitmap(thumbnail)
                            }
                        }

                        player?.setMediaItem(MediaItem.fromUri(post.attachment.url))
                        player?.prepare()

                        binding.videoPlayButton.setOnClickListener {
                            binding.videoThumbnail.isVisible = false
                            binding.videoPlayButton.isVisible = false
                            binding.videoPlayer.isVisible = true
                            binding.videoPlayer.player = player
                            player?.play()
                        }

                        binding.videoPlayer.setOnClickListener {
                            if (player?.isPlaying == true) {
                                player?.pause()
                            } else {
                                player?.play()
                            }
                        }
                    }
                    AttachmentType.AUDIO -> {
                        binding.audioPlayer.player = player
                        binding.imageAttachment.isVisible = false
                        binding.videoThumbnail.isVisible = false
                        binding.videoPlayer.isVisible = false
                        binding.videoPlayButton.isVisible = false
                        binding.audioPlayer.isVisible = true
                        player?.setMediaItem(MediaItem.fromUri(post.attachment.url))
                        player?.prepare()
                    }
                }
            } else {
                binding.imageAttachment.isVisible = false
                binding.videoThumbnail.isVisible = false
                binding.videoPlayer.isVisible = false
                binding.videoPlayButton.isVisible = false
                binding.audioPlayer.isVisible = false
            }
        }

        binding.like.setOnClickListener {
            viewModel.data.value?.let { post ->
                if (post.likedByMe) {
                    postViewModel.unlikeById(post.id)
                }
                else {
                    postViewModel.likeById(post.id)
                }
            }
        }

        binding.mention.setOnClickListener {
            viewModel.data.value?.let { post ->
                findNavController().navigate(
                    R.id.action_postDetailsFragment_to_mentionedListFragment,
                    bundleOf("mentionedIds" to post.mentionIds.toLongArray())
                )
            }
        }

        binding.menu.setOnClickListener { view ->
            viewModel.data.value?.let { post ->
                PopupMenu(view.context, view).apply {
                    inflate(R.menu.item_menu)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.action_edit -> {
                                findNavController().navigate(
                                    R.id.action_global_editPostFragment,
                                    bundleOf("postId" to post.id)
                                )
                                true
                            }

                            R.id.action_remove -> {
                                postViewModel.removeById(post.id)
                                findNavController().navigateUp()
                                true
                            }

                            else -> false
                        }
                    }
                }.show()
            }
        }

        return binding.root
    }

    private fun setupAvatarChain(
        rootView: View,
        users: List<UserPreview>,
        onAvatarClick: (UserPreview) -> Unit,
        onMoreClick: () -> Unit
    ) {
        val avatarViews = listOf<ShapeableImageView>(
            rootView.findViewById(R.id.avatar_1),
            rootView.findViewById(R.id.avatar_2),
            rootView.findViewById(R.id.avatar_3),
            rootView.findViewById(R.id.avatar_4),
            rootView.findViewById(R.id.avatar_5),
        )

        avatarViews.forEachIndexed { index, imageView ->
            if (index < users.size) {
                val user = users[index]
                imageView.isVisible = true
                val placeholder = AvatarGenerator.createAvatar(user.id, user.name)
                imageView.load(user.avatar) {
                    placeholder(placeholder)
                    error(placeholder)
                }
                imageView.setOnClickListener { onAvatarClick(user) }
            } else {
                imageView.isVisible = false
            }
        }

        val moreButton = rootView.findViewById<ShapeableImageView>(R.id.more_avatars)
        if (users.size > 5) {
            moreButton.isVisible = true
            moreButton.setOnClickListener { onMoreClick() }
        } else {
            moreButton.isVisible = false
        }
    }

    override fun onStart() {
        super.onStart()
        binding.map.onStart()
        MapKitFactory.getInstance().onStart()
    }

    override fun onStop() {
        super.onStop()
        binding.map.onStop()
        MapKitFactory.getInstance().onStop()
    }

    override fun onDestroyView() {
        super.onDestroyView()

        lifecycle.removeObserver(playerObserver)
        _binding = null
    }
}