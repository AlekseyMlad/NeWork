package ru.netology.nework.ui.fragment

import ru.netology.nework.dto.Event
import android.os.Bundle
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.viewmodel.EventViewModel
import ru.netology.nework.adapter.FeedAdapter
import ru.netology.nework.adapter.OnInteractionListener
import androidx.navigation.fragment.findNavController
import ru.netology.nework.R
import ru.netology.nework.dto.DisplayableItem
import ru.netology.nework.dto.EventItem
import ru.netology.nework.auth.AppAuth
import javax.inject.Inject
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import android.view.View
import kotlinx.coroutines.launch

@AndroidEntryPoint
class EventsFragment : FeedFragment<Event>(), OnInteractionListener {

    override val viewModel: EventViewModel by viewModels(
        ownerProducer = { requireActivity() }
    )
    override val adapter by lazy { FeedAdapter(this) }

    @Inject
    lateinit var appAuth: AppAuth


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                appAuth.authState.collect { authState ->
                    val wasProfileOwner = adapter.isProfileOwner
                    adapter.currentUserId = authState.id
                    if (wasProfileOwner != adapter.isProfileOwner) {
                        adapter.notifyItemRangeChanged(0, adapter.itemCount)
                    }
                }
            }
        }
    }
    
    override fun onEdit(item: DisplayableItem) {
        if (item !is EventItem) return
        findNavController().navigate(
            R.id.action_eventsFragment_to_newEventFragment,
            Bundle().apply { putLong("eventId", item.event.id) })
    }

    override fun onRemove(item: DisplayableItem) {
        if (item !is EventItem) return
        viewModel.removeById(item.event.id)
    }

    override fun onItemClick(item: DisplayableItem) {
        if (item !is EventItem) return
        findNavController().navigate(
            R.id.action_eventsFragment_to_eventDetailsFragment,
            Bundle().apply { putLong("eventId", item.event.id) })
    }

    override fun onLike(item: DisplayableItem) {
        if (item !is EventItem) return
        if (item.event.likedByMe) {
            viewModel.unlikeById(item.event.id)
        } else {
            viewModel.likeById(item.event.id)
        }
    }

    override fun onParticipate(item: DisplayableItem) {
        if (item !is EventItem) return
        if (item.event.participatedByMe) {
            viewModel.unparticipate(item.event.id)
        } else {
            viewModel.participate(item.event.id)
        }
    }

    override fun onAvatarClick(item: DisplayableItem) {
        if (item !is EventItem) return
        findNavController().navigate(
            R.id.action_global_userDetailsFragment,
            Bundle().apply { putLong("userId", item.event.authorId) })
    }
}
