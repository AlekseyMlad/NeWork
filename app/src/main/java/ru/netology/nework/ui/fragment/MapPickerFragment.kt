package ru.netology.nework.ui.fragment

import ru.netology.nework.viewmodel.SharedViewModel
import android.graphics.PointF
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.layers.ObjectEvent
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.user_location.UserLocationLayer
import com.yandex.mapkit.user_location.UserLocationObjectListener
import com.yandex.mapkit.user_location.UserLocationView
import com.yandex.runtime.image.ImageProvider
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.R
import ru.netology.nework.databinding.FragmentMapPickerBinding

@AndroidEntryPoint
class MapPickerFragment : Fragment(), UserLocationObjectListener, InputListener {

    private var _binding: FragmentMapPickerBinding? = null
    private val binding get() = _binding!!

    private val sharedViewModel: SharedViewModel by activityViewModels()

    private lateinit var userLocationLayer: UserLocationLayer
    private var selectedPoint: Point? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapPickerBinding.inflate(inflater, container, false)

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: android.view.Menu, menuInflater: android.view.MenuInflater) {
                menu.clear()
                menuInflater.inflate(R.menu.save_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.save -> {
                        selectedPoint?.let {
                            sharedViewModel.setCoordinates(it.latitude, it.longitude)
                        }
                        findNavController().navigateUp()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner)

        val mapKit = MapKitFactory.getInstance()
        userLocationLayer = mapKit.createUserLocationLayer(binding.map.mapWindow)
        userLocationLayer.isVisible = true
        userLocationLayer.setHeadingModeActive(false)
        userLocationLayer.setObjectListener(this)

        binding.map.mapWindow.map.addInputListener(this)

        return binding.root
    }





    override fun onStart() {
        super.onStart()
        binding.map.onStart()
        MapKitFactory.getInstance().onStart()
    }

    override fun onStop() {
        binding.map.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onObjectAdded(userLocationView: UserLocationView) {
        userLocationLayer.setAnchor(
            PointF(0.5f, 0.5f),
            PointF(0.5f, 0.5f)
        )

        if (selectedPoint == null) {
            val userLocation = userLocationLayer.cameraPosition()?.target
            if (userLocation != null) {
                binding.map.mapWindow.map.move(
                    CameraPosition(userLocation, 15.0f, 0.0f, 0.0f)
                )
            }
        }
    }

    override fun onObjectRemoved(p0: UserLocationView) {}

    override fun onObjectUpdated(p0: UserLocationView, p1: ObjectEvent) {}


    override fun onMapTap(map: Map, point: Point) {
        selectedPoint = point
        map.mapObjects.clear()
                map.mapObjects.addPlacemark().apply {
            geometry = point
            setIcon(ImageProvider.fromResource(requireContext(), R.drawable.ic_location_on))
        }
    }

    override fun onMapLongTap(map: Map, point: Point) {}
}
