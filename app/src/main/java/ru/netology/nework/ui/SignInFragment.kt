package ru.netology.nework.ui

import ru.netology.nework.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.databinding.FragmentSignInBinding
import ru.netology.nework.viewmodel.SignInViewModel

@AndroidEntryPoint
class SignInFragment : Fragment() {

    private val viewModel: SignInViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentSignInBinding.inflate(inflater, container, false)

        binding.signInButton.setOnClickListener {
            val login = binding.login.text.toString()
            val pass = binding.password.text.toString()

            var hasError = false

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

            if (hasError) {
                return@setOnClickListener
            }

            viewModel.login(login, pass)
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

        viewModel.data.observe(viewLifecycleOwner) { state ->
            binding.progressBar.isVisible = state.loading
            binding.signInButton.isEnabled = !state.loading

            if (state.error) {
                android.widget.Toast.makeText(requireContext(), R.string.incorrect_login_or_password, android.widget.Toast.LENGTH_LONG).show()
            }

            if (state.success) {
                val postLoginDestination = arguments?.getInt("postLoginDestination", 0) ?: 0
                if (postLoginDestination != 0) {
                    findNavController().navigate(postLoginDestination)
                } else {
                    findNavController().navigateUp()
                }
            }
        }

        viewModel.toastEvent.observe(viewLifecycleOwner) { message ->
            android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_LONG).show()
        }

        return binding.root
    }
}
