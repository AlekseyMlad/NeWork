package ru.netology.nework.ui.fragment

import ru.netology.nework.viewmodel.SharedViewModel
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.databinding.FragmentUserDetailsBinding
import ru.netology.nework.util.AvatarGenerator
import ru.netology.nework.viewmodel.UserDetailsViewModel
import javax.inject.Inject

@AndroidEntryPoint
class UserDetailsFragment : Fragment() {

    private val titles = arrayOf("Wall", "Jobs")
    private val viewModel: UserDetailsViewModel by viewModels()
    private val sharedViewModel: SharedViewModel by viewModels(
        ownerProducer = { requireActivity() }
    )

    @Inject
    lateinit var appAuth: AppAuth

    private var _binding: FragmentUserDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserDetailsBinding.inflate(inflater, container, false)
        sharedViewModel.setDisplayedUserId(viewModel.userId)
        requireActivity().invalidateOptionsMenu()

        setupViews()
        setupObservers()

        return binding.root
    }

    private fun setupViews() {
        val isMyProfile = viewModel.isCurrentUser(viewModel.userId)
        sharedViewModel.setFabVisibility(isMyProfile)

        val pagerAdapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = titles.size

            override fun createFragment(position: Int): Fragment {
                return when (position) {
                    0 -> UserWallFragment().apply {
                        arguments = Bundle().apply {
                            putLong("userId", viewModel.userId)
                            putBoolean("isMyProfile", isMyProfile)
                        }
                    }
                    1 -> UserJobsFragment().apply {
                        arguments = Bundle().apply {
                            putLong("userId", viewModel.userId)
                            putBoolean("isMyProfile", isMyProfile)
                        }
                    }
                    else -> throw IllegalArgumentException("Invalid position: $position")
                }
            }
        }

        binding.viewPager.adapter = pagerAdapter

        TabLayoutMediator(binding.tabs, binding.viewPager) { tab, position ->
            tab.text = titles[position]
        }.attach()

        binding.tabs.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                val profileTab = when (tab?.position) {
                    0 -> ru.netology.nework.dto.ProfileTab.WALL
                    1 -> ru.netology.nework.dto.ProfileTab.JOBS
                    else -> ru.netology.nework.dto.ProfileTab.WALL
                }
                sharedViewModel.setProfileTab(profileTab)
            }

            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        sharedViewModel.setProfileTab(ru.netology.nework.dto.ProfileTab.WALL)
    }

    private fun setupObservers() {
        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                (activity as? AppCompatActivity)?.supportActionBar?.title = it.name
                val placeholder = AvatarGenerator.createAvatar(it.id, it.name)
                binding.avatar.load(it.avatar) {
                    placeholder(placeholder)
                    error(placeholder)
                }
            }
        }
    }
    


    override fun onDestroyView() {
        super.onDestroyView()
        sharedViewModel.setDisplayedUserId(null)
        sharedViewModel.setFabVisibility(false)
        _binding = null
    }
}