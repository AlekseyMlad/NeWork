package ru.netology.nework.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import ru.netology.nework.adapter.FeedAdapter
import ru.netology.nework.databinding.FragmentFeedBinding
import ru.netology.nework.viewmodel.BaseViewModel
import ru.netology.nework.R
import ru.netology.nework.dto.FeedItem
import ru.netology.nework.repository.FeedRepository
import ru.netology.nework.viewmodel.ScrollDirection
import ru.netology.nework.viewmodel.SharedViewModel

abstract class FeedFragment<T : FeedItem> : Fragment() {

    protected abstract val viewModel: BaseViewModel<T, out FeedRepository<T>>
    private val sharedViewModel: SharedViewModel by activityViewModels()

    protected abstract val adapter: FeedAdapter

    private var _binding: FragmentFeedBinding? = null
    protected val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)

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

        viewModel.errorEvent.observe(viewLifecycleOwner) { error ->
            Snackbar.make(binding.root, error.message ?: getString(R.string.error_loading_failed), Snackbar.LENGTH_LONG).show()
        }

        viewModel.data.observe(viewLifecycleOwner) { state ->
            adapter.submitList(state.items)
            binding.progressBar.isVisible = state.loading
            binding.emptyText.isVisible = state.empty
        }


        binding.retryButton.setOnClickListener {
            viewModel.load()
        }

        binding.swiperefresh.setOnRefreshListener {
            viewModel.load()
            binding.swiperefresh.isRefreshing = false
        }


        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (viewModel.data.value?.items.isNullOrEmpty()) {
            viewModel.load()
        }
    }

    override fun onDestroyView() {
        adapter.releasePlayer()
        super.onDestroyView()
        _binding = null
    }
}

