package ru.netology.nework.activity

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavOptions
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.viewmodel.SharedViewModel
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var appAuth: AppAuth

    val sharedViewModel: SharedViewModel by viewModels()

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (!isGranted) {
                Toast.makeText(
                    this,
                    "Location permission is required for map functionality",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navView: BottomNavigationView = findViewById(R.id.bottom_nav)
        val fab: FloatingActionButton = findViewById(R.id.fab)
        val profileFab: FloatingActionButton = findViewById(R.id.profile_fab)
        val motionLayout: androidx.constraintlayout.motion.widget.MotionLayout = findViewById(R.id.bottom_bar_motion_layout)

        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
            }

            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                Toast.makeText(
                    this,
                    "The app needs location access to show maps.",
                    Toast.LENGTH_LONG
                ).show()
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }

            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        navView.setOnItemSelectedListener { item ->
            val currentDestination = navController.currentDestination?.id ?: 0
            if (item.itemId == currentDestination) {
                return@setOnItemSelectedListener false
            }

            val builder = NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setPopUpTo(navController.graph.startDestinationId, false)


            val options = builder.build()
            navController.navigate(item.itemId, null, options)
            true
        }

        navController.addOnDestinationChangedListener { _, destination, arguments ->
            supportActionBar?.title = when (destination.id) {
                R.id.postsFragment, R.id.eventsFragment -> getString(R.string.app_name)
                R.id.usersFragment -> getString(R.string.users)
                R.id.profile -> ""
                R.id.newPostFragment -> "New Post"
                R.id.newEventFragment -> "New Event"
                R.id.sign_In -> "Login"
                R.id.sign_Up -> "Registration"
                R.id.newJobFragment -> "New Job"
                R.id.mapPickerFragment -> "Map"
                R.id.postDetailsFragment -> "Post"
                R.id.eventDetailsFragment -> "Event"
                R.id.likersListFragment -> "Likers"
                R.id.speakersListFragment -> "Speakers"
                R.id.imagePreviewFragment -> "Image"
                else -> ""
            }

            // Hide profile fab by default on every navigation
            profileFab.isVisible = false

            val isPrimaryScreen = destination.id in setOf(
                R.id.postsFragment,
                R.id.eventsFragment,
                R.id.usersFragment
            )
            motionLayout.isVisible = isPrimaryScreen

            if (isPrimaryScreen) {
                when (destination.id) {
                    R.id.postsFragment, R.id.eventsFragment -> {
                        motionLayout.setState(R.id.state_unscrolled_fab_visible, -1, -1)
                    }
                    R.id.usersFragment -> {
                        motionLayout.setState(R.id.state_fab_hidden, -1, -1)
                    }
                }
            }

            if (destination.id == R.id.profile) {
                val userId = arguments?.getLong("userId", 0L) ?: 0L
                if (appAuth.authState.value.id == userId && userId != 0L) {
                    profileFab.isVisible = true
                }
            }

            val isTopLevelDestination = destination.id in setOf( // Used for ActionBar home button
                R.id.postsFragment,
                R.id.eventsFragment,
                R.id.usersFragment
            )
            supportActionBar?.setDisplayHomeAsUpEnabled(!isTopLevelDestination)
            supportActionBar?.setHomeButtonEnabled(!isTopLevelDestination)
        }

        fab.setOnClickListener {
            if (appAuth.authState.value.id == 0L) {
                navController.navigate(R.id.sign_In)
            } else {
                when (navController.currentDestination?.id) {
                    R.id.postsFragment -> navController.navigate(R.id.newPostFragment)
                    R.id.eventsFragment -> navController.navigate(R.id.newEventFragment)
                }
            }
        }

        profileFab.setOnClickListener {
            when (sharedViewModel.profileTab.value) {
                ru.netology.nework.dto.ProfileTab.WALL -> navController.navigate(R.id.newPostFragment)
                ru.netology.nework.dto.ProfileTab.JOBS -> navController.navigate(R.id.newJobFragment)
            }
        }

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.CREATED) {
                appAuth.authState.collect {
                    invalidateOptionsMenu()
                }
            }
        }

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                sharedViewModel.scrollDirection.collect {
                    val currentId = navController.currentDestination?.id
                    val transitionId = when (currentId) {
                        R.id.postsFragment, R.id.eventsFragment -> R.id.transition_posts_events
                        R.id.usersFragment -> R.id.transition_users
                        else -> -1
                    }
                    if (transitionId != -1) {
                        motionLayout.setTransition(transitionId)
                        when (it) {
                            ru.netology.nework.viewmodel.ScrollDirection.UP -> motionLayout.transitionToStart()
                            ru.netology.nework.viewmodel.ScrollDirection.DOWN -> motionLayout.transitionToEnd()
                        }
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val currentDestination = findNavController(R.id.nav_host_fragment).currentDestination

        when (currentDestination?.id) {
            R.id.postsFragment, R.id.eventsFragment, R.id.usersFragment -> {
                menu.clear()
                menuInflater.inflate(R.menu.main_menu, menu)
                val accountItem = menu.findItem(R.id.action_account)
                val submenu = accountItem.subMenu
                val isAuthenticated = appAuth.authState.value.token != null
                submenu?.findItem(R.id.sign_In)?.isVisible = !isAuthenticated
                submenu?.findItem(R.id.sign_Up)?.isVisible = !isAuthenticated
                submenu?.findItem(R.id.profile)?.isVisible = isAuthenticated
                submenu?.findItem(R.id.action_logout)?.isVisible = isAuthenticated
            }

            R.id.newPostFragment, R.id.newEventFragment, R.id.mapPickerFragment -> {
                menu.clear()
                menuInflater.inflate(R.menu.save_menu, menu)
            }

            R.id.postDetailsFragment, R.id.eventDetailsFragment -> {
                menu.clear()
                menuInflater.inflate(R.menu.share_menu, menu)
            }

            R.id.profile -> {
                val currentProfileId = sharedViewModel.displayedUserId.value
                val currentAuthUserId = appAuth.authState.value.id
                if (currentProfileId == currentAuthUserId) {
                    menuInflater.inflate(R.menu.profile_owner_menu, menu)
                } else {
                    menu.clear()
                    menuInflater.inflate(R.menu.share_menu, menu)
                }
            }

        }

        if (currentDestination?.id == R.id.usersFragment) {
            val isSelectionMode =
                currentDestination?.arguments?.get("isSelectionMode")?.defaultValue as? Boolean
                    ?: false
            if (isSelectionMode) {
                menu.clear()
                menuInflater.inflate(R.menu.save_menu, menu)
            }
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.sign_In -> {
                findNavController(R.id.nav_host_fragment).navigate(R.id.sign_In)
                true
            }

            R.id.sign_Up -> {
                findNavController(R.id.nav_host_fragment).navigate(R.id.sign_Up)
                true
            }

            R.id.profile -> {
                val userId = appAuth.authState.value.id
                findNavController(R.id.nav_host_fragment).navigate(
                    R.id.profile,
                    bundleOf("userId" to userId)
                )
                true
            }

            R.id.action_logout -> {
                appAuth.removeAuth()
                findNavController(R.id.nav_host_fragment).navigate(R.id.postsFragment)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
