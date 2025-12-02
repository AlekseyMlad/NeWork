package ru.netology.nework.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.adapter.FeedAdapter
import ru.netology.nework.adapter.OnInteractionListener
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.databinding.FragmentFeedBinding
import ru.netology.nework.dto.DisplayableItem
import ru.netology.nework.dto.JobItem
import ru.netology.nework.viewmodel.UserJobsViewModel
import javax.inject.Inject
import androidx.core.view.isVisible
import ru.netology.nework.model.FeedModelState

@AndroidEntryPoint
class UserJobsFragment : Fragment(), OnInteractionListener {

    @Inject
    lateinit var appAuth: AppAuth

    private val viewModel: UserJobsViewModel by viewModels()

    private var userId: Long = 0L

    private val adapter by lazy { FeedAdapter(this) }

    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)

        binding.list.adapter = adapter

        viewModel.errorEvent.observe(viewLifecycleOwner) { error ->
            Snackbar.make(binding.root, error.message ?: getString(R.string.error_loading_failed), Snackbar.LENGTH_LONG).show()
        }

        viewModel.data.observe(viewLifecycleOwner) { state ->
            adapter.submitList(state.items)
            binding.progressBar.isVisible = state.loading
            binding.emptyText.isVisible = state.empty
        }

        binding.retryButton.setOnClickListener {
            viewModel.load(userId)
        }

        binding.swiperefresh.setOnRefreshListener {
            viewModel.load(userId)
            binding.swiperefresh.isRefreshing = false
        }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userId = arguments?.getLong("userId") ?: 0L

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                appAuth.authState.collect { authState ->
                    val wasProfileOwner = adapter.isProfileOwner
                    adapter.currentUserId = authState.id
                    adapter.isProfileOwner = (userId == authState.id)
                    if (wasProfileOwner != adapter.isProfileOwner) {
                        adapter.notifyItemRangeChanged(0, adapter.itemCount)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0L) {
            viewModel.load(userId)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onEdit(item: DisplayableItem) {
        if (item !is JobItem) return
        findNavController().navigate(
            R.id.action_userJobsFragment_to_newJobFragment,
            Bundle().apply { putLong("jobId", item.job.id) })
    }

    override fun onRemove(item: DisplayableItem) {
        if (item !is JobItem) return
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.remove_job_title)
            .setMessage(R.string.remove_job_confirmation)
            .setPositiveButton(R.string.remove) { _, _ ->
                viewModel.removeById(item.job.id)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onItemClick(item: DisplayableItem) {
        if (item !is JobItem) return
        item.job.link?.let { url ->
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
            requireContext().startActivity(intent)
        }
    }
}
