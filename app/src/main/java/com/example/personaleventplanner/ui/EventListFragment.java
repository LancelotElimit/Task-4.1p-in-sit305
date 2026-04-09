package com.example.personaleventplanner.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.personaleventplanner.R;
import com.example.personaleventplanner.adapter.EventAdapter;
import com.example.personaleventplanner.data.AppDatabase;
import com.example.personaleventplanner.data.Event;
import com.example.personaleventplanner.databinding.FragmentEventListBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class EventListFragment extends Fragment implements EventAdapter.EventActionListener {

    private FragmentEventListBinding binding;
    private EventAdapter eventAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEventListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        eventAdapter = new EventAdapter(this);
        binding.recyclerEvents.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerEvents.setAdapter(eventAdapter);

        // Room + LiveData keeps the list updated without manual refresh calls.
        AppDatabase.getInstance(requireContext())
                .eventDao()
                .getAllEventsSortedByDate()
                .observe(getViewLifecycleOwner(), this::showEvents);
    }

    private void showEvents(List<Event> events) {
        List<Event> safeEvents = new ArrayList<>();
        long now = System.currentTimeMillis();

        if (events != null) {
            for (Event event : events) {
                if (event.getEventDateTime() >= now) {
                    safeEvents.add(event);
                }
            }
        }

        eventAdapter.submitList(safeEvents);

        boolean isEmpty = safeEvents.isEmpty();
        binding.recyclerEvents.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.textEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onEditClicked(Event event) {
        Bundle bundle = new Bundle();
        bundle.putLong("eventId", event.getId());
        NavHostFragment.findNavController(this).navigate(R.id.action_eventList_to_editEvent, bundle);
    }

    @Override
    public void onDeleteClicked(Event event) {
        AppDatabase database = AppDatabase.getInstance(requireContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            database.eventDao().delete(event);
            requireActivity().runOnUiThread(() -> {
                Snackbar.make(binding.getRoot(), R.string.message_event_deleted, Snackbar.LENGTH_SHORT).show();
                Toast.makeText(requireContext(), R.string.message_event_deleted, Toast.LENGTH_SHORT).show();
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
