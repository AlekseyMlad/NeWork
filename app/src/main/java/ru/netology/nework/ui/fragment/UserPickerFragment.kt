package ru.netology.nework.ui.fragment

import android.os.Bundle
import android.view.*
import androidx.core.os.bundleOf
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.R
import ru.netology.nework.adapter.UserPickerAdapter
import ru.netology.nework.databinding.FragmentUserPickerBinding
import ru.netology.nework.dto.UserResponse
import ru.netology.nework.viewmodel.UserPickerViewModel

@AndroidEntryPoint
class UserPickerFragment : Fragment(), UserPickerAdapter.OnUserInteractionListener {

    private val viewModel: UserPickerViewModel by viewModels()

    private var _binding: FragmentUserPickerBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: UserPickerAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserPickerBinding.inflate(inflater, container, false)

        adapter = UserPickerAdapter(this)
        binding.list.adapter = adapter

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menu.clear()
                menuInflater.inflate(R.menu.save_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.save -> {
                        val selectedIds = viewModel.getSelectedIds()
                        setFragmentResult("users_picker_result", bundleOf("userIds" to selectedIds))
                        findNavController().navigateUp()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        requireActivity().title = getString(R.string.choose_users_title)

        viewModel.data.observe(viewLifecycleOwner) { users ->
            adapter.submitList(users)
        }

        viewModel.selectedUserIds.observe(viewLifecycleOwner) {
            adapter.notifyDataSetChanged()
        }

        return binding.root
    }

    override fun onUserClicked(user: UserResponse) {
        viewModel.toggleUserSelection(user)
    }

    override fun isUserSelected(userId: Long): Boolean {
        return viewModel.selectedUserIds.value?.contains(userId) ?: false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
