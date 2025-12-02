package ru.netology.nework.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.adapter.UsersAdapter
import ru.netology.nework.databinding.FragmentParticipantsListBinding
import ru.netology.nework.viewmodel.UserViewModel
import ru.netology.nework.dto.toPreview
import ru.netology.nework.model.FeedModelState

@AndroidEntryPoint
class ParticipantsListFragment : Fragment() {

    private val userViewModel: UserViewModel by viewModels()

    private var _binding: FragmentParticipantsListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentParticipantsListBinding.inflate(inflater, container, false)

        val participantIds = arguments?.getLongArray("participantIds")?.toList() ?: emptyList()

        val adapter = UsersAdapter { user ->
            findNavController().navigate(
                ru.netology.nework.R.id.action_global_userDetailsFragment,
                Bundle().apply { putLong("userId", user.id) }
            )
        }
        binding.list.adapter = adapter

        userViewModel.data.observe(viewLifecycleOwner) { state ->
            state?.let { feedModelState ->
                val participants = feedModelState.items
                    .filterIsInstance<ru.netology.nework.dto.UserItem>()
                    .map { userItem -> userItem.user }
                    .filter { user -> user.id in participantIds }
                    .map { user -> user.toPreview() }
                adapter.submitList(participants)
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}