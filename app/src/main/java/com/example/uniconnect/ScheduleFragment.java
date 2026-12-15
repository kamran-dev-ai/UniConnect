package com.example.uniconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

public class ScheduleFragment extends Fragment {

    private Spinner spDayFilter;
    private ListView lvSchedule;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_schedule, container, false);
        spDayFilter = v.findViewById(R.id.spDayFilter);
        lvSchedule = v.findViewById(R.id.lvSchedule);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.schedule_days, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDayFilter.setAdapter(spinnerAdapter);

        spDayFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadForDay(parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        loadForDay("All days");
        return v;
    }

    private void loadForDay(String day) {
        List<ScheduleItem> items = ScheduleRepository.load(requireContext(), day);
        ArrayAdapter<ScheduleItem> listAdapter = new ArrayAdapter<ScheduleItem>(
                requireContext(), R.layout.item_schedule, items) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View row = convertView != null ? convertView
                        : LayoutInflater.from(getContext()).inflate(R.layout.item_schedule, parent, false);
                ScheduleItem item = getItem(position);
                if (item != null) {
                    ((TextView) row.findViewById(R.id.tvSchedDayTime)).setText(item.day + " • " + item.time);
                    ((TextView) row.findViewById(R.id.tvSchedCourse)).setText(item.course);
                    ((TextView) row.findViewById(R.id.tvSchedRoomType)).setText(item.room + " • " + item.type);
                }
                return row;
            }
        };
        lvSchedule.setAdapter(listAdapter);
    }
}