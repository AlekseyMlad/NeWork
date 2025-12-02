package ru.netology.nework.ui.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.yandex.mapkit.Animation
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import androidx.core.view.MenuProvider
import com.yandex.mapkit.map.CameraPosition
import com.google.android.material.snackbar.Snackbar
import com.yandex.runtime.image.ImageProvider
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.R
import ru.netology.nework.databinding.FragmentNewPostBinding
import ru.netology.nework.dto.AttachmentType
import ru.netology.nework.dto.ActionEvent
import ru.netology.nework.viewmodel.NewPostViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import androidx.fragment.app.setFragmentResultListener

@AndroidEntryPoint
class NewPostFragment : BaseNewFragment<FragmentNewPostBinding>() {

    override val viewModel: NewPostViewModel by viewModels()
    override val mapActionId: Int = R.id.action_newPostFragment_to_mapPickerFragment

    override fun handleCustomAction(action: ActionEvent) {
        when (action) {
            ActionEvent.ADD_SPEAKERS -> {
                findNavController().navigate(R.id.action_newPostFragment_to_mentionedListFragment)
            }
            else -> {
                // No-op for other actions not specific to NewPostFragment
            }
        }
    }

    override fun inflateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentNewPostBinding {
        return FragmentNewPostBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menu.clear()
                menuInflater.inflate(R.menu.save_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.save -> {
                        viewModel.save()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner)

        val postId = arguments?.getLong("postId")
        if (postId != null && postId != 0L) {
            viewModel.loadPost(postId)
        }

        viewModel.edited.value?.content?.let(binding.editText::setText)

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                sharedViewModel.coordinates.collect { coordinates ->
                    if (coordinates != null) {
                        viewModel.setCoordinates(coordinates.lat, coordinates.long)
                        sharedViewModel.clearCoordinates()
                    }
                }
            }
        }


        binding.editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.changeContent(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.buttonPhoto.setOnClickListener {
            sharedViewModel.postActionEvent(ActionEvent.TAKE_PHOTO)
        }

        binding.buttonAttach.setOnClickListener {
            sharedViewModel.postActionEvent(ActionEvent.ATTACH_FILE)
        }

        binding.buttonPeople.setOnClickListener {
            sharedViewModel.postActionEvent(ActionEvent.ADD_SPEAKERS)
        }

        binding.buttonLocation.setOnClickListener {
            sharedViewModel.postActionEvent(ActionEvent.ADD_LOCATION)
        }

        binding.clearButton.setOnClickListener {
            viewModel.clearMedia()
        }

        viewModel.media.observe(viewLifecycleOwner) { media ->
            binding.previewContainer.isVisible = media.uri != null
            binding.preview.isVisible = media.type == AttachmentType.IMAGE || media.type == AttachmentType.VIDEO
            if (binding.preview.isVisible) {
                binding.preview.setImageURI(media.uri)
            }
        }

        viewModel.edited.observe(viewLifecycleOwner) { post ->
            binding.map.isVisible = post.coords != null
            if (post.coords != null) {
                binding.map.mapWindow.map.mapObjects.clear()
                binding.map.mapWindow.map.move(
                    CameraPosition(
                        Point(post.coords.lat, post.coords.long),
                        15.0f,
                        0.0f,
                        0.0f
                    ),
                    Animation(Animation.Type.SMOOTH, 5f),
                    null
                )
                binding.map.mapWindow.map.mapObjects.addPlacemark().apply {
                    geometry = Point(post.coords.lat, post.coords.long)
                    setIcon(ImageProvider.fromResource(requireContext(), R.drawable.ic_location_on))
                }
            }
        }



        viewModel.mediaError.observe(viewLifecycleOwner) { error ->
            error?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
                viewModel.clearMediaError()
            }
        }

        viewModel.postCreated.observe(viewLifecycleOwner) {
            findNavController().navigateUp()
        }

        viewModel.postCreationFailed.observe(viewLifecycleOwner) {
            Snackbar.make(binding.root, R.string.error_loading, Snackbar.LENGTH_LONG).show()
        }

        setFragmentResultListener("users_picker_result") { _, bundle ->
            val userIds = bundle.getLongArray("userIds")
            viewModel.setMentioned(userIds?.toList())
        }


    }

    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        binding.map.onStart()
    }

    override fun onStop() {
        binding.map.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }
}