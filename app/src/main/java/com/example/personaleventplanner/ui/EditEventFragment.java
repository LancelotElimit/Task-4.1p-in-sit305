package com.example.personaleventplanner.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.personaleventplanner.R;
import com.example.personaleventplanner.data.AppDatabase;
import com.example.personaleventplanner.data.Event;
import com.example.personaleventplanner.databinding.FragmentEditEventBinding;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditEventFragment extends Fragment {

    private static final String ARG_EVENT_ID = "eventId";

    private FragmentEditEventBinding binding;
    private final Calendar selectedCalendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    private long eventId = -1L;
    private long selectedDateTimeInMillis = -1L;
    private Event currentEvent;
    private boolean hasSelectedDate = false;
    private boolean hasSelectedTime = false;

    private void navigateBackToList() {
        if (!NavHostFragment.findNavController(this).popBackStack(R.id.navigation_event_list, false)) {
            NavHostFragment.findNavController(this).navigate(R.id.navigation_event_list);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEditEventBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            eventId = getArguments().getLong(ARG_EVENT_ID, -1L);
        }

        binding.buttonPickDate.setOnClickListener(v -> showDatePicker());
        binding.buttonPickTime.setOnClickListener(v -> showTimePicker());
        binding.buttonUpdateEvent.setOnClickListener(v -> updateEvent());
        binding.buttonDeleteEvent.setOnClickListener(v -> deleteEvent());

        loadEvent();
    }

    private void loadEvent() {
        AppDatabase database = AppDatabase.getInstance(requireContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Event event = database.eventDao().getEventById(eventId);
            requireActivity().runOnUiThread(() -> {
                if (event == null) {
                    Toast.makeText(requireContext(), R.string.error_event_not_found, Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(this).navigateUp();
                    return;
                }

                currentEvent = event;
                selectedDateTimeInMillis = event.getEventDateTime();
                selectedCalendar.setTimeInMillis(selectedDateTimeInMillis);
                hasSelectedDate = true;
                hasSelectedTime = true;

                binding.editTitle.setText(event.getTitle());
                binding.editCategory.setText(event.getCategory());
                binding.editLocation.setText(event.getLocation());
                updateSelectedDateTimeText();
            });
        });
    }

    private void showDatePicker() {
        Calendar baseCalendar = selectedDateTimeInMillis > 0 ? selectedCalendar : Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (datePicker, year, month, dayOfMonth) -> {
                    selectedCalendar.set(Calendar.YEAR, year);
                    selectedCalendar.set(Calendar.MONTH, month);
                    selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    hasSelectedDate = true;
                    updateSelectedDateTimeText();
                },
                baseCalendar.get(Calendar.YEAR),
                baseCalendar.get(Calendar.MONTH),
                baseCalendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showTimePicker() {
        Calendar baseCalendar = selectedDateTimeInMillis > 0 ? selectedCalendar : Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                requireContext(),
                (timePicker, hourOfDay, minute) -> {
                    selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedCalendar.set(Calendar.MINUTE, minute);
                    selectedCalendar.set(Calendar.SECOND, 0);
                    selectedCalendar.set(Calendar.MILLISECOND, 0);
                    hasSelectedTime = true;
                    updateSelectedDateTimeText();
                },
                baseCalendar.get(Calendar.HOUR_OF_DAY),
                baseCalendar.get(Calendar.MINUTE),
                false);
        timePickerDialog.show();
    }

    private void updateSelectedDateTimeText() {
        if (hasSelectedDate) {
            binding.textSelectedDate.setText(getString(R.string.selected_date_value,
                    dateFormat.format(selectedCalendar.getTime())));
        }
        if (hasSelectedTime) {
            binding.textSelectedTime.setText(getString(R.string.selected_time_value,
                    timeFormat.format(selectedCalendar.getTime())));
        }
        if (hasSelectedDate && hasSelectedTime) {
            selectedDateTimeInMillis = selectedCalendar.getTimeInMillis();
        }
    }

    private void updateEvent() {
        if (currentEvent == null) {
            return;
        }

        String title = binding.editTitle.getText() != null
                ? binding.editTitle.getText().toString().trim() : "";
        String category = binding.editCategory.getText() != null
                ? binding.editCategory.getText().toString().trim() : "";
        String location = binding.editLocation.getText() != null
                ? binding.editLocation.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(requireContext(), R.string.error_title_required, Toast.LENGTH_SHORT).show();
            binding.inputTitle.setError(getString(R.string.error_title_required));
            return;
        } else {
            binding.inputTitle.setError(null);
        }

        if (!hasSelectedDate || !hasSelectedTime || selectedDateTimeInMillis <= 0) {
            Toast.makeText(requireContext(), R.string.error_date_required, Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDateTimeInMillis < System.currentTimeMillis()) {
            Toast.makeText(requireContext(), R.string.error_past_datetime, Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(category)) {
            category = getString(R.string.default_category);
        }

        if (TextUtils.isEmpty(location)) {
            location = getString(R.string.default_location);
        }

        currentEvent.setTitle(title);
        currentEvent.setCategory(category);
        currentEvent.setLocation(location);
        currentEvent.setEventDateTime(selectedDateTimeInMillis);

        AppDatabase database = AppDatabase.getInstance(requireContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            database.eventDao().update(currentEvent);
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), R.string.message_event_updated, Toast.LENGTH_SHORT).show();
                navigateBackToList();
            });
        });
    }

    private void deleteEvent() {
        if (currentEvent == null) {
            return;
        }

        AppDatabase database = AppDatabase.getInstance(requireContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            database.eventDao().delete(currentEvent);
            requireActivity().runOnUiThread(() -> {
                Snackbar.make(binding.getRoot(), R.string.message_event_deleted, Snackbar.LENGTH_SHORT).show();
                navigateBackToList();
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
