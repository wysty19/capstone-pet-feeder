package com.example.autopetfeeder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.firebase.database.DatabaseReference;

import java.util.List;

public class ScheduleAdapter extends ArrayAdapter<ScheduleItem> {
    private DatabaseReference schedRef;

    public ScheduleAdapter(@NonNull Context context, @NonNull List<ScheduleItem> objects, DatabaseReference schedRef) {
        super(context, 0, objects);
        this.schedRef = schedRef;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ScheduleItem item = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_schedule, parent, false);
        }

        TextView scheduleText = convertView.findViewById(R.id.scheduleText);
        Button deleteButton = convertView.findViewById(R.id.deleteButton);

        if (item != null) {
            scheduleText.setText(item.getDisplayText());

            deleteButton.setOnClickListener(v -> {
                if (item.getKey() != null) {
                    schedRef.child(item.getKey()).removeValue();
                }
            });
        }

        return convertView;
    }
}
