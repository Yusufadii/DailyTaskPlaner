package com.example.tugas1;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.TimePicker;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class TimePickerFragment extends DialogFragment implements TimePickerDialog.OnTimeSetListener {

    private static final String ARG_INITIAL_TIME = "initial_time";

    public interface OnTimePickedListener {
        void onTimePicked(String formattedTime);
    }

    public static TimePickerFragment newInstance(String initialTime) {
        TimePickerFragment fragment = new TimePickerFragment();
        Bundle args = new Bundle();
        args.putString(ARG_INITIAL_TIME, initialTime);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Calendar c = Calendar.getInstance();
        String initialTime = getArguments() != null ? getArguments().getString(ARG_INITIAL_TIME) : null;
        if (initialTime != null) {
            try {
                c.setTime(new SimpleDateFormat("HH:mm", Locale.US).parse(initialTime));
            } catch (ParseException e) {}
        }
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);
        return new TimePickerDialog(
                requireContext(),
                this,
                hour,
                minute,
                DateFormat.is24HourFormat(requireContext())
        );
    }

    @Override
    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
        String formatted = String.format("%02d:%02d", hourOfDay, minute);
        if (getActivity() instanceof OnTimePickedListener) {
            ((OnTimePickedListener) getActivity()).onTimePicked(formatted);
        }
    }
}
