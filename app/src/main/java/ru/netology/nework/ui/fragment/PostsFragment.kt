package ru.netology.nework.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.adapter.FeedAdapter
import ru.netology.nework.adapter.OnInteractionListener
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.dto.DisplayableItem
import ru.netology.nework.dto.Post
import ru.netology.nework.dto.PostItem
import ru.netology.nework.viewmodel.PostViewModel
import javax.inject.Inject

@AndroidEntryPoint
class PostsFragment : FeedFragment<Post>(), OnInteractionListener {

    override val viewModel: PostViewModel by viewModels(
        ownerProducer = { requireActivity() }
    )

    override val adapter by lazy { FeedAdapter(this) }

    @Inject
    lateinit var appAuth: AppAuth

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                appAuth.authState.collect {
                    state ->
                    val previousUserId = adapter.currentUserId
                    adapter.currentUserId = state.id
                    if (previousUserId != state.id) {
                        adapter.notifyItemRangeChanged(0, adapter.itemCount)
                    }
                }
            }
        }
    }

    override fun onEdit(item: DisplayableItem) {
        if (item !is PostItem) return
        findNavController().navigate(
            R.id.action_postsFragment_to_newPostFragment,
            Bundle().apply { putLong("postId", item.post.id) })
    }

    override fun onRemove(item: DisplayableItem) {
        if (item !is PostItem) return
        viewModel.removeById(item.post.id)
    }

    override fun onItemClick(item: DisplayableItem) {
        if (item !is PostItem) return
        findNavController().navigate(
            R.id.action_postsFragment_to_postDetailsFragment,
            Bundle().apply { putLong("postId", item.post.id) })

    }

    override fun onLike(item: DisplayableItem) {
        if (item !is PostItem) return
        if (item.post.likedByMe) {
            viewModel.unlikeById(item.post.id)
        } else {
            viewModel.likeById(item.post.id)
        }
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

    override fun onAvatarClick(item: DisplayableItem) {
        if (item !is PostItem) return
        findNavController().navigate(
            R.id.action_global_userDetailsFragment,
            Bundle().apply { putLong("userId", item.post.authorId) })
    }

    override fun onPlayMedia(item: DisplayableItem) {
        adapter.playMedia(item)
    }
}
