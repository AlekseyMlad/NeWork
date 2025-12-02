package ru.netology.nework.ui

import ru.netology.nework.R
import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.databinding.FragmentSignUpBinding
import ru.netology.nework.viewmodel.SignUpViewModel
import ru.netology.nework.util.toFile

@AndroidEntryPoint
class SignUpFragment : Fragment() {

    private val viewModel: SignUpViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentSignUpBinding.inflate(inflater, container, false)

        val imagePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            when (it.resultCode) {
                ImagePicker.RESULT_ERROR -> {
                    Snackbar.make(binding.root, ImagePicker.getError(it.data), Snackbar.LENGTH_LONG).show()
                }
                Activity.RESULT_OK -> {
                    val uri: Uri? = it.data?.data
                    viewModel.setAvatar(uri!!, uri.toFile(requireContext()))
                }
            }
        }

        binding.avatar.setOnClickListener {
            ImagePicker.with(this)
                .crop()
                .compress(2048)
                .createIntent(imagePicker::launch)
        }

        binding.signUpButton.setOnClickListener {
            val login = binding.login.text.toString()
            val pass = binding.password.text.toString()
            val name = binding.name.text.toString()
            val confirmPass = binding.confirmPassword.text.toString()

            var hasError = false

            if (name.isBlank()) {
                binding.nameLayout.error = getString(R.string.error_field_must_not_be_empty)
                hasError = true
            } else {
                binding.nameLayout.error = null
            }

            if (login.isBlank()) {
                binding.loginLayout.error = getString(R.string.error_field_must_not_be_empty)
                hasError = true
            } else {
                binding.loginLayout.error = null
            }

            if (pass.isBlank()) {
                binding.passwordLayout.error = getString(R.string.error_field_must_not_be_empty)
                hasError = true
            } else {
                binding.passwordLayout.error = null
            }

            if (confirmPass.isBlank()) {
                binding.confirmPasswordLayout.error = getString(R.string.error_field_must_not_be_empty)
                hasError = true
            } else {
                binding.confirmPasswordLayout.error = null
            }

            if (pass != confirmPass) {
                binding.confirmPasswordLayout.error = getString(R.string.error_passwords_do_not_match)
                hasError = true
            }

            if (hasError) {
                return@setOnClickListener
            }

            viewModel.register(login, pass, name)
        }

        binding.name.doOnTextChanged { text, start, before, count ->
            if (text?.isNotBlank() == true) {
                binding.nameLayout.error = null
            }
        }

        binding.login.doOnTextChanged { text, start, before, count ->
            if (text?.isNotBlank() == true) {
                binding.loginLayout.error = null
            }
        }

        binding.password.doOnTextChanged { text, start, before, count ->
            if (text?.isNotBlank() == true) {
                binding.passwordLayout.error = null
            }
        }

        binding.confirmPassword.doOnTextChanged { text, start, before, count ->
            if (text?.isNotBlank() == true) {
                binding.confirmPasswordLayout.error = null
            }
        }

        viewModel.data.observe(viewLifecycleOwner) { state ->
            binding.progressBar.isVisible = state.loading
            binding.signUpButton.isEnabled = !state.loading

            if (state.error) {
                android.widget.Toast.makeText(requireContext(), R.string.user_already_registered, android.widget.Toast.LENGTH_LONG).show()
            }

            if (state.success) {
                findNavController().navigateUp()
            }
        }

        viewModel.avatar.observe(viewLifecycleOwner) { avatar ->
            binding.avatar.setImageURI(avatar.uri)
        }

        viewModel.toastEvent.observe(viewLifecycleOwner) { message ->
            android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_LONG).show()
        }

        return binding.root
    }
}
