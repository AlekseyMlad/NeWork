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
import com.google.android.material.imageview.ShapeableImageView
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.runtime.image.ImageProvider
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.R
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.databinding.FragmentEventDetailsBinding
import ru.netology.nework.dto.AttachmentType
import ru.netology.nework.dto.UserPreview
import ru.netology.nework.util.PlayerLifecycleObserver
import ru.netology.nework.util.AvatarGenerator
import ru.netology.nework.util.VideoUtils
import ru.netology.nework.viewmodel.EventDetailsViewModel
import ru.netology.nework.viewmodel.EventViewModel
import javax.inject.Inject

@AndroidEntryPoint
class EventDetailsFragment : Fragment() {

    @Inject
    lateinit var appAuth: AppAuth

    private val viewModel: EventDetailsViewModel by viewModels()
    private val eventViewModel: EventViewModel by activityViewModels()

    private var _binding: FragmentEventDetailsBinding? = null
    private val binding get() = _binding!!

    private var player: ExoPlayer? = null
    private lateinit var playerObserver: PlayerLifecycleObserver

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventDetailsBinding.inflate(inflater, container, false)

        player = ExoPlayer.Builder(requireContext()).build()
        playerObserver = PlayerLifecycleObserver(player)
        lifecycle.addObserver(playerObserver)

        viewModel.data.observe(viewLifecycleOwner) { event ->
            if (event == null) {
                findNavController().navigateUp()
                return@observe
            }


            binding.author.text = event.author
            binding.authorJob.text = event.authorJob ?: "В поиске работы"
            binding.published.text = event.published
            binding.content.text = event.content
            val placeholder = AvatarGenerator.createAvatar(event.authorId, event.author)
            binding.avatar.load(event.authorAvatar) {
                placeholder(placeholder)
                error(placeholder)
            }
            binding.avatar.setOnClickListener {
                findNavController().navigate(
                    R.id.action_global_userDetailsFragment,
                    bundleOf("userId" to event.authorId)
                )
            }
            binding.datetime.text = event.datetime
            binding.type.text = event.type?.toString() ?: ""

            binding.like.isChecked = event.likedByMe
            binding.likeCount.text = event.likeOwnerIds.size.toString()
            binding.mentioned.isChecked = event.participatedByMe
            binding.mentionedCount.text = event.participantsIds.size.toString()

            binding.menu.isVisible = event.authorId == appAuth.authState.value.id

            val likers = event.likeOwnerIds.mapNotNull { id ->
                event.users[id]?.let {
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
                        R.id.action_eventDetailsFragment_to_likersListFragment,
                        bundleOf("likerIds" to event.likeOwnerIds.toLongArray())
                    )
                }
            )

            val participants = event.participantsIds.mapNotNull { id ->
                event.users[id]?.let {
                    UserPreview(id = id, name = it.name, avatar = it.avatar)
                }
            }
            binding.mentionedContainer.isVisible = participants.isNotEmpty()
            setupAvatarChain(
                binding.mentionedAvatarsChain.root,
                participants,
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
                        R.id.action_eventDetailsFragment_to_participantsListFragment,
                        bundleOf("participantIds" to event.participantsIds.toLongArray())
                    )
                }
            )

            val speakers = event.speakerIds.mapNotNull { id ->
                event.users[id]?.let {
                    UserPreview(id = id, name = it.name, avatar = it.avatar)
                }
            }
            binding.speakersContainer.isVisible = speakers.isNotEmpty()
            setupAvatarChain(
                binding.speakersAvatarsChain.root,
                speakers,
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
                        R.id.action_eventDetailsFragment_to_speakersListFragment,
                        bundleOf("speakerIds" to event.speakerIds.toLongArray())
                    )
                }
            )


            event.coords?.let { coords ->
                binding.map.isVisible = true
                val map = binding.map.mapWindow.map
                map.move(
                    CameraPosition(Point(coords.lat, coords.long), 15.0f, 0.0f, 0.0f)
                )
                map.mapObjects.addPlacemark().apply {
                    geometry = Point(coords.lat, coords.long)
                    setIcon(ImageProvider.fromResource(requireContext(), R.drawable.ic_location_on))
                }
            } ?: run {
                binding.map.isVisible = false
            }

            binding.attachmentContainer.isVisible = event.attachment != null

            player?.stop()
            player?.clearMediaItems()
            binding.videoPlayer.player = null
            binding.audioPlayer.player = null

            if (event.attachment != null) {
                when (event.attachment.type) {
                    AttachmentType.IMAGE -> {
                        binding.imageAttachment.isVisible = true
                        binding.videoPlayer.isVisible = false
                        binding.audioPlayer.isVisible = false
                        binding.imageAttachment.load(event.attachment.url)
                        binding.imageAttachment.setOnClickListener { _ ->
                            findNavController().navigate(
                                R.id.action_global_imagePreviewFragment,
                                bundleOf("imageUrl" to event.attachment.url)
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
                            val thumbnail = VideoUtils.extractThumbnail(event.attachment.url)
                            if (thumbnail != null) {
                                binding.videoThumbnail.setImageBitmap(thumbnail)
                            }
                        }

                        player?.setMediaItem(MediaItem.fromUri(event.attachment.url))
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
                        binding.videoPlayer.isVisible = false
                        binding.audioPlayer.isVisible = true
                        player?.setMediaItem(MediaItem.fromUri(event.attachment.url))
                        player?.prepare()
                    }
                }
            } else {
                binding.imageAttachment.isVisible = false
                binding.videoPlayer.isVisible = false
                binding.audioPlayer.isVisible = false
            }
        }
        binding.like.setOnClickListener {
            viewModel.data.value?.let { event ->
                if (event.likedByMe) {
                    eventViewModel.unlikeById(event.id)
                } else {
                    eventViewModel.likeById(event.id)
                }
                viewModel.loadEvent()
            }
        }

        binding.mentioned.setOnClickListener {
             viewModel.data.value?.let { event ->
                if (event.participatedByMe) {
                    eventViewModel.unparticipate(event.id)
                } else {
                    eventViewModel.participate(event.id)
                }
                viewModel.loadEvent()
            }
        }

        binding.speakers.setOnClickListener {
            viewModel.data.value?.let { event ->
                if (event.participatedByMe) {
                    eventViewModel.unparticipate(event.id)
                } else {
                    eventViewModel.participate(event.id)
                }
                viewModel.loadEvent()
            }
        }

        binding.menu.setOnClickListener { view ->
            viewModel.data.value?.let { event ->
                PopupMenu(view.context, view).apply {
                    inflate(R.menu.item_menu)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.action_edit -> {
                                findNavController().navigate(
                                    R.id.action_global_editEventFragment,
                                    bundleOf("eventId" to event.id)
                                )
                                true
                            }
                            R.id.action_remove -> {
                                eventViewModel.removeById(event.id)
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