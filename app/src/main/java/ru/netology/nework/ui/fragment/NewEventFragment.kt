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
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.yandex.mapkit.Animation
import com.yandex.mapkit.geometry.Point
import androidx.core.view.MenuProvider
import com.yandex.mapkit.map.CameraPosition
import com.google.android.material.snackbar.Snackbar
import com.yandex.runtime.image.ImageProvider
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.R
import ru.netology.nework.databinding.FragmentNewEventBinding
import ru.netology.nework.dto.ActionEvent
import ru.netology.nework.viewmodel.NewEventViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.netology.nework.dto.AttachmentType
import ru.netology.nework.dto.EventType

@AndroidEntryPoint
class NewEventFragment : BaseNewFragment<FragmentNewEventBinding>() {

    override val viewModel: NewEventViewModel by viewModels()
    override val mapActionId: Int = R.id.action_newEventFragment_to_mapPickerFragment

    override fun inflateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentNewEventBinding {
        return FragmentNewEventBinding.inflate(inflater, container, false)
    }

    override fun handleCustomAction(action: ActionEvent) {
        when (action) {
            ActionEvent.ADD_SPEAKERS -> {
                findNavController().navigate(R.id.action_newEventFragment_to_mentionedListFragment)
            }
            ActionEvent.SET_DATETIME -> {
                val calendar = java.util.Calendar.getInstance()
                val datePickerDialog = android.app.DatePickerDialog(
                    requireContext(),
                    { _, year, month, dayOfMonth ->
                        val timePickerDialog = android.app.TimePickerDialog(
                            requireContext(),
                            { _, hourOfDay, minute ->
                                viewModel.setDatetime(year, month, dayOfMonth, hourOfDay, minute)
                            },
                            calendar.get(java.util.Calendar.HOUR_OF_DAY),
                            calendar.get(java.util.Calendar.MINUTE),
                            true
                        )
                        timePickerDialog.show()
                    },
                    calendar.get(java.util.Calendar.YEAR),
                    calendar.get(java.util.Calendar.MONTH),
                    calendar.get(java.util.Calendar.DAY_OF_MONTH)
                )
                datePickerDialog.show()
            }
            else -> {
            }
        }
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

        val eventId = arguments?.getLong("eventId")
        if (eventId != null && eventId != 0L) {
            viewModel.loadEvent(eventId)
        }

        viewModel.edited.value?.content?.let(binding.eventText::setText)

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

        binding.eventText.addTextChangedListener(object : TextWatcher {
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

        binding.buttonAddOptions.setOnClickListener {
            if (binding.motionLayout.currentState == R.id.start) {
                binding.motionLayout.transitionToEnd()
            } else {
                binding.motionLayout.transitionToStart()
            }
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

        viewModel.edited.observe(viewLifecycleOwner) { event ->
            if (event.type == EventType.ONLINE) {
                binding.typeGroup.check(R.id.online_button)
            } else {
                binding.typeGroup.check(R.id.offline_button)
            }
            if (event.datetime.isNotBlank()) {
                binding.datetimeEditText.setText(event.datetime)
            } else {
                binding.datetimeEditText.setText("")
            }

            binding.map.isVisible = event.coords != null
            if (event.coords != null) {
                binding.map.mapWindow.map.mapObjects.clear()
                binding.map.mapWindow.map.move(
                    CameraPosition(
                        Point(event.coords.lat, event.coords.long),
                        15.0f, 0.0f, 0.0f
                    ),
                    Animation(Animation.Type.SMOOTH, 5f),
                    null
                )
                binding.map.mapWindow.map.mapObjects.addPlacemark().apply {
                    geometry = Point(event.coords.lat, event.coords.long)
                    setIcon(ImageProvider.fromResource(requireContext(), R.drawable.ic_location_on))
                }
            }
        }

        binding.datetimeEditText.setOnClickListener {
            sharedViewModel.postActionEvent(ActionEvent.SET_DATETIME)
        }

        binding.typeGroup.setOnCheckedChangeListener { _, checkedId ->
            val type = when (checkedId) {
                R.id.online_button -> EventType.ONLINE
                R.id.offline_button -> EventType.OFFLINE
                else -> null
            }
            viewModel.setType(type)
        }

        viewModel.eventCreated.observe(viewLifecycleOwner) {
            findNavController().navigateUp()
        }

        viewModel.eventCreationFailed.observe(viewLifecycleOwner) {
            Snackbar.make(binding.root, "Failed to create event", Snackbar.LENGTH_SHORT).show()
        }

        setFragmentResultListener("users_picker_result") { _, bundle ->
            val userIds = bundle.getLongArray("userIds")
            viewModel.setSpeakers(userIds?.toList())
        }
    }

}