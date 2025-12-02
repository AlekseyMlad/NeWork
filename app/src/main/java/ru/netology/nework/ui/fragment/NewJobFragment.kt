package ru.netology.nework.ui.fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nework.databinding.FragmentNewJobBinding
import ru.netology.nework.viewmodel.NewJobViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@AndroidEntryPoint
class NewJobFragment : Fragment() {

    private val viewModel: NewJobViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentNewJobBinding.inflate(inflater, container, false)

        viewModel.edited.observe(viewLifecycleOwner) {
            binding.company.setText(it.name)
            binding.position.setText(it.position)

            val simpleDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }

            if (!it.start.isNullOrBlank()) {
                val date = isoFormat.parse(it.start)
                binding.start.setText(date?.let { d -> simpleDateFormat.format(d) } ?: "")
            }
            if (!it.finish.isNullOrBlank()) {
                val date = isoFormat.parse(it.finish)
                binding.end.setText(date?.let { d -> simpleDateFormat.format(d) } ?: "")
            }

            binding.link.setText(it.link)
        }

        binding.start.setOnClickListener {
            showDatePickerDialog { year, month, day ->
                viewModel.setStartDate(year, month, day)
                val calendar = Calendar.getInstance().apply { set(year, month, day) }
                val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(calendar.time)
                binding.start.setText(formattedDate)
            }
        }

        binding.end.setOnClickListener {
            showDatePickerDialog { year, month, day ->
                viewModel.setEndDate(year, month, day)
                val calendar = Calendar.getInstance().apply { set(year, month, day) }
                val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(calendar.time)
                binding.end.setText(formattedDate)
            }
        }

        binding.save.setOnClickListener {
            val company = binding.company.text.toString()
            val position = binding.position.text.toString()
            val link = binding.link.text.toString().takeIf { it.isNotBlank() }

            val startDate = viewModel.edited.value?.start ?: ""
            val endDate = viewModel.edited.value?.finish

            if (company.isNotBlank() && position.isNotBlank() && startDate.isNotBlank()) {
                viewModel.createAndSaveJob(company, position, link, startDate, endDate)
            } else {
                Snackbar.make(binding.root, "Company, Position, and Start Date cannot be empty", Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.jobCreated.observe(viewLifecycleOwner) {
            findNavController().navigateUp()
        }

        viewModel.jobCreationFailed.observe(viewLifecycleOwner) {
            Snackbar.make(binding.root, "Failed to create job", Snackbar.LENGTH_SHORT).show()
        }

        return binding.root
    }

    private fun showDatePickerDialog(onDateSelected: (Int, Int, Int) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                onDateSelected(selectedYear, selectedMonth, selectedDay)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }
}
