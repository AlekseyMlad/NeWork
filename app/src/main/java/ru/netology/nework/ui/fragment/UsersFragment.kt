package ru.netology.nework.ui.fragment

import ru.netology.nework.viewmodel.SharedViewModel
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.adapter.FeedAdapter
import ru.netology.nework.adapter.SelectionInteractionListener
import ru.netology.nework.databinding.FragmentUsersBinding
import ru.netology.nework.dto.DisplayableItem
import ru.netology.nework.dto.UserItem
import ru.netology.nework.viewmodel.ScrollDirection
import ru.netology.nework.viewmodel.UserViewModel
import ru.netology.nework.model.FeedModelState

@AndroidEntryPoint
class UsersFragment : Fragment() {
    private val viewModel: UserViewModel by viewModels()
    private val sharedViewModel: SharedViewModel by viewModels(
        ownerProducer = { requireActivity() }
    )

    private var isSelectionMode = false
    private val selectedUsers = mutableSetOf<Long>()

    private val interactionListener = object : SelectionInteractionListener {
        override fun onItemClick(item: DisplayableItem) {
            if (item !is UserItem) return
            if (isSelectionMode) {
                if (selectedUsers.contains(item.user.id)) {
                    selectedUsers.remove(item.user.id)
                } else {
                    selectedUsers.add(item.user.id)
                }
                adapter.notifyItemChanged(adapter.currentList.indexOf(item))
            } else {
                findNavController().navigate(
                    R.id.action_usersFragment_to_userDetailsFragment,
                    Bundle().apply { putLong("userId", item.user.id) })
            }
        }

        override fun isUserSelected(userId: Long): Boolean = selectedUsers.contains(userId)
    }

    private val adapter: FeedAdapter by lazy { FeedAdapter(interactionListener) }

    private var _binding: FragmentUsersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsersBinding.inflate(inflater, container, false)
        binding.list.adapter = adapter

        var currentScrollState = true
        binding.list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy > 10 && currentScrollState) {
                    currentScrollState = false
                    viewLifecycleOwner.lifecycleScope.launch {
                        sharedViewModel.onScroll(ScrollDirection.DOWN)
                    }
                } else if (dy < -10 && !currentScrollState) {
                    currentScrollState = true
                    viewLifecycleOwner.lifecycleScope.launch {
                        sharedViewModel.onScroll(ScrollDirection.UP)
                    }
                }
            }
        })

        viewModel.data.observe(viewLifecycleOwner) {
            adapter.submitList(it.items)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
