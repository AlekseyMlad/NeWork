package ru.netology.nework.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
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
import ru.netology.nework.dto.PostItem
import ru.netology.nework.viewmodel.UserWallViewModel
import javax.inject.Inject
import ru.netology.nework.model.FeedModelState

@AndroidEntryPoint
class UserWallFragment : Fragment(), OnInteractionListener {

    private val viewModel: UserWallViewModel by viewModels()
    private val adapter by lazy { FeedAdapter(this) }

    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var appAuth: AppAuth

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
            val userId = arguments?.getLong("userId") ?: 0L
            viewModel.load(userId)
        }

        binding.swiperefresh.setOnRefreshListener {
            val userId = arguments?.getLong("userId") ?: 0L
            viewModel.load(userId)
            binding.swiperefresh.isRefreshing = false
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val userId = arguments?.getLong("userId") ?: 0L
        if (userId != 0L) { // Only load if userId is valid
            viewModel.load(userId)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                appAuth.authState.collect { state ->
                    adapter.currentUserId = state.id
                    adapter.notifyItemRangeChanged(0, adapter.itemCount)
                }
            }
        }
    }

    override fun onDestroyView() {
        adapter.releasePlayer()
        super.onDestroyView()
        _binding = null
    }

    override fun onEdit(item: DisplayableItem) {
        if (item !is PostItem) return
        findNavController().navigate(
            R.id.action_global_editPostFragment,
            bundleOf("postId" to item.post.id)
        )
    }

    override fun onRemove(item: DisplayableItem) {
        if (item !is PostItem) return
        viewModel.removeById(item.post.id)
    }

    override fun onItemClick(item: DisplayableItem) {
        if (item !is PostItem) return
        findNavController().navigate(
            R.id.postDetailsFragment,
            bundleOf("postId" to item.post.id)
        )
    }

    override fun onLike(item: DisplayableItem) {
        if (item !is PostItem) return
        if (item.post.likedByMe) {
            viewModel.unlikeById(item.post.id)
        } else {
            viewModel.likeById(item.post.id)
        }
    }

    override fun onAvatarClick(item: DisplayableItem) {
        if (item !is PostItem) return
        findNavController().navigate(
            R.id.action_global_userDetailsFragment,
            bundleOf("userId" to item.post.authorId)
        )
    }

    override fun onShare(item: DisplayableItem) {
        if (item !is PostItem) return
        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, item.post.content)
            type = "text/plain"
        }

        val shareIntent =
            Intent.createChooser(intent, getString(R.string.share))
        startActivity(shareIntent)
    }
}
