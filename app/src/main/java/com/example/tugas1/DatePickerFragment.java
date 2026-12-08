package com.example.tugas1;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.widget.DatePicker;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {

    private static final String ARG_INITIAL_DATE = "initial_date";

    public interface OnDatePickedListener {
        void onDatePicked(String formattedDate);
    }

    public static DatePickerFragment newInstance(String initialDate) {
        DatePickerFragment fragment = new DatePickerFragment();
        Bundle args = new Bundle();
        args.putString(ARG_INITIAL_DATE, initialDate);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Calendar c = Calendar.getInstance();
        String initialDate = getArguments() != null ? getArguments().getString(ARG_INITIAL_DATE) : null;
        if (initialDate != null) {
            try {
                c.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(initialDate));
            } catch (ParseException e) {}
        }
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);
        return new DatePickerDialog(requireContext(), this, year, month, day);
    }

    @Override
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
        String formatted = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
        if (getActivity() instanceof OnDatePickedListener) {
            ((OnDatePickedListener) getActivity()).onDatePicked(formatted);
        }
    }
}
