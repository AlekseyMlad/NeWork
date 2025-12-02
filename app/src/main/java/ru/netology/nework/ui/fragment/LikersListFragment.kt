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
import ru.netology.nework.databinding.FragmentLikersListBinding
import ru.netology.nework.viewmodel.UserViewModel
import ru.netology.nework.dto.toPreview
import ru.netology.nework.model.FeedModelState

@AndroidEntryPoint
class LikersListFragment : Fragment() {

    private val userViewModel: UserViewModel by viewModels()

    private var _binding: FragmentLikersListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLikersListBinding.inflate(inflater, container, false)

        val likerIds = arguments?.getLongArray("likerIds")?.toList() ?: emptyList()

        val adapter = UsersAdapter { user ->
            findNavController().navigate(
                ru.netology.nework.R.id.action_global_userDetailsFragment,
                Bundle().apply { putLong("userId", user.id) }
            )
        }
        binding.list.adapter = adapter

        userViewModel.data.observe(viewLifecycleOwner) { state ->
            state?.let { feedModelState ->
                val likers = feedModelState.items
                    .filterIsInstance<ru.netology.nework.dto.UserItem>()
                    .map { userItem -> userItem.user }
                    .filter { user -> user.id in likerIds }
                    .map { user -> user.toPreview() }
                adapter.submitList(likers)
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
