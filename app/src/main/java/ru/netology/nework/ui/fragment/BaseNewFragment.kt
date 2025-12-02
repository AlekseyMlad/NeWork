package ru.netology.nework.ui.fragment

import android.Manifest
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import ru.netology.nework.R
import ru.netology.nework.dto.AttachmentType
import ru.netology.nework.util.toFile
import ru.netology.nework.util.getFileSize
import ru.netology.nework.viewmodel.BaseNewViewModel
import ru.netology.nework.viewmodel.SharedViewModel
import java.io.File

abstract class BaseNewFragment<B : androidx.viewbinding.ViewBinding> : Fragment() {

    protected abstract val viewModel: BaseNewViewModel
    protected abstract val mapActionId: Int

    protected val sharedViewModel: SharedViewModel by viewModels(
        ownerProducer = { requireActivity() }
    )

    protected var _binding: B? = null
    protected val binding get() = _binding!!

    private var photoUri: Uri? = null
    private lateinit var takePhotoLauncher: ActivityResultLauncher<Uri>
    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>
    private lateinit var attachmentLauncher: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        takePhotoLauncher =
            registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
                if (success) {
                    photoUri?.let { uri ->
                        handleMedia(uri, AttachmentType.IMAGE)
                    }
                }
            }

        requestPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
                if (isGranted) {
                    photoUri = createTempFile()
                    photoUri?.let { takePhotoLauncher.launch(it) }
                }
            }

        attachmentLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                uri?.let {
                    val type = when (requireContext().contentResolver.getType(it)) {
                        in listOf("image/jpeg", "image/png") -> AttachmentType.IMAGE
                        in listOf("video/mp4") -> AttachmentType.VIDEO
                        in listOf("audio/mpeg") -> AttachmentType.AUDIO
                        else -> {
                            Snackbar.make(binding.root, R.string.unsupported_media_type, Snackbar.LENGTH_LONG).show()
                            null
                        }
                    }
                    type?.let { attachmentType ->
                        handleMedia(it, attachmentType)
                    }
                }
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = inflateBinding(inflater, container)
        setupSharedViewModelObservers() // Re-inserted call
        return binding.root
    }

    abstract fun inflateBinding(inflater: LayoutInflater, container: ViewGroup?): B

    private fun createTempFile(): Uri {
        val file = File.createTempFile("photo_", ".jpg", requireContext().cacheDir)
        return FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", file)
    }

    private fun handleMedia(uri: Uri, type: AttachmentType) {
        val fileSize = getFileSize(uri, requireContext())
        if (fileSize != null && fileSize > 15 * 1024 * 1024) { // 15 MB limit
            Snackbar.make(binding.root, R.string.media_size_limit_exceeded, Snackbar.LENGTH_LONG).show()
            return
        }
        viewModel.changeMedia(uri, uri.toFile(requireContext()), type)
    }

    protected fun launchTakePhoto() {
        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    protected fun launchAttachFile() {
        attachmentLauncher.launch("*/*")
    }

    // Re-inserted method
    protected open fun handleCustomAction(action: ru.netology.nework.dto.ActionEvent) {
        // Overridden by subclasses for specific actions
    }

    private fun setupSharedViewModelObservers() {
        sharedViewModel.actionEvent.observe(viewLifecycleOwner) {
            when (it) {
                ru.netology.nework.dto.ActionEvent.TAKE_PHOTO -> launchTakePhoto()
                ru.netology.nework.dto.ActionEvent.ATTACH_FILE -> launchAttachFile()
                ru.netology.nework.dto.ActionEvent.SAVE_POST, ru.netology.nework.dto.ActionEvent.SAVE_EVENT -> viewModel.save()
                ru.netology.nework.dto.ActionEvent.ADD_PEOPLE -> {
                    findNavController().navigate(R.id.usersFragment, Bundle().apply { putBoolean("isSelectionMode", true) })
                }
                ru.netology.nework.dto.ActionEvent.ADD_LOCATION -> {
                    findNavController().navigate(mapActionId)
                }
                else -> handleCustomAction(it)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
