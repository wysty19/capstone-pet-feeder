package com.example.autopetfeeder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class AddSchedActivity extends AppCompatActivity {
    private static final String TAG = "AddSched";
    private TimePicker timePicker;
    private ChipGroup dayChipGroup;
    private Button saveButton;
    private DatabaseReference DRsched;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_schedule_page);

        timePicker = findViewById(R.id.timePicker);
        dayChipGroup = findViewById(R.id.dayChipGroup);
        saveButton = findViewById(R.id.saveButton);

        // Use SAME exact DB URL everywhere (no trailing slash)
        FirebaseDatabase db = FirebaseDatabase.getInstance(
                "https://autopetfeeder-cc6d7-default-rtdb.asia-southeast1.firebasedatabase.app"
        );
        DRsched = db.getReference("petFeeder").child("DRsched");

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v){
                int hour = timePicker.getHour();
                int minute = timePicker.getMinute();

                List<String> days = new ArrayList<>();
                for (int id : dayChipGroup.getCheckedChipIds()) {
                    Chip chip = dayChipGroup.findViewById(id);
                    if (chip != null) days.add(chip.getText().toString());
                }

                if (days.isEmpty()) {
                    Toast.makeText(AddSchedActivity.this, "Please select at least one day", Toast.LENGTH_SHORT).show();
                    return;
                }

                HashMap<String, Object> sched = new HashMap<>();
                sched.put("hour", hour);
                sched.put("minute", minute);
                sched.put("days", days);

                // create a new ref so we can log its key
                DatabaseReference newRef = DRsched.push();
                newRef.setValue(sched)
                        .addOnSuccessListener(aVoid -> {
                            Log.d(TAG, "Saved schedule. key=" + newRef.getKey() + " value=" + sched.toString());
                            Toast.makeText(AddSchedActivity.this, "Schedule saved successfully!", Toast.LENGTH_SHORT).show();
                            // return to FeedingActivity
                            Intent intent = new Intent(AddSchedActivity.this, FeedingActivity.class);
                            // optional: clear activity stack so FeedingActivity refreshes
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(intent);
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Failed to save schedule", e);
                            Toast.makeText(AddSchedActivity.this, "Failed to save schedule: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
            }
        });
    }
}
