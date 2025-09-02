package com.example.autopetfeeder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.ListView;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class FeedingActivity extends AppCompatActivity {

    private static final String TAG = "FeedingAct";
    private static final String CHANNEL_ID = "FEEDING_CHANNEL";
    private DatabaseReference databaseRef;
    private DatabaseReference schedRef;
    private DatabaseReference historyRef;
    private Handler handler = new Handler();
    private ScheduleAdapter adapter;
    private ArrayList<ScheduleItem> schedList = new ArrayList<>();

    // 🔔 Unique ID generator para notifications
    private static final AtomicInteger notificationId = new AtomicInteger(0);

    // ✅ Prevent duplicate schedule execution per minute
    private Set<String> executedScheduleTimestamps = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.feeding_schedule_page);

        createNotificationChannel();

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://autopetfeeder-cc6d7-default-rtdb.asia-southeast1.firebasedatabase.app"
        );
        databaseRef = database.getReference("petFeeder");
        schedRef = databaseRef.child("DRsched");
        historyRef = databaseRef.child("history");

        FloatingActionButton fab = findViewById(R.id.floatingActionButton);
        fab.setOnClickListener(v -> startActivity(new Intent(
                FeedingActivity.this, AddSchedActivity.class)));

        ToggleButton feedToggleButton = findViewById(R.id.feedToggleButton);
        databaseRef.child("manualFeed").get().addOnSuccessListener(dataSnapshot -> {
            Boolean value = dataSnapshot.getValue(Boolean.class);
            if (value != null) feedToggleButton.setChecked(value);
        });

        // ✅ Manual Feed Toggle
        feedToggleButton.setOnCheckedChangeListener((buttonView, isChecked) -> {
            databaseRef.child("manualFeed").setValue(isChecked);

            if (isChecked) {
                handleManualFeed();
            }
        });

        ListView listView = findViewById(R.id.scheduleListView);
        adapter = new ScheduleAdapter(this, schedList, schedRef);
        listView.setAdapter(adapter);

        // ✅ Listen for schedule updates
        schedRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                schedList.clear();
                for (DataSnapshot schedSnap : snapshot.getChildren()) {
                    String key = schedSnap.getKey();
                    Long hourL = schedSnap.child("hour").getValue(Long.class);
                    Long minuteL = schedSnap.child("minute").getValue(Long.class);
                    int hour = (hourL != null) ? hourL.intValue() : 0;
                    int minute = (minuteL != null) ? minuteL.intValue() : 0;

                    List<String> days = new ArrayList<>();
                    DataSnapshot daysSnap = schedSnap.child("days");
                    if (daysSnap.exists()) {
                        for (DataSnapshot d : daysSnap.getChildren()) {
                            String day = d.getValue(String.class);
                            if (day != null) days.add(day);
                        }
                    }

                    schedList.add(new ScheduleItem(key, hour, minute, days));
                }
                adapter.notifyDataSetChanged();
                Log.d(TAG, "Schedules updated: " + schedList.size());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to read schedules", error.toException());
            }
        });

        startScheduleChecker();
    }

    // 🔥 Method para mag-log ng history sa Firebase
    private void addHistoryLog(String message) {
        Map<String, Object> log = new HashMap<>();
        log.put("message", message);
        log.put("timestamp", System.currentTimeMillis());

        historyRef.push().setValue(log)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "History log added: " + message))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to add history log", e));
    }

    // 🔔 Show notification sa phone (Gamitin lang sa schedule)
    private void showNotification(String title, String message) {
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        NotificationManagerCompat notificationManager =
                NotificationManagerCompat.from(this);

        int id = notificationId.incrementAndGet();
        notificationManager.notify(id, builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "FeedingChannel";
            String description = "Pet Feeder Notifications";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel =
                    new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager =
                    getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    // ✅ Dedicated method para sa manual feed
    private void handleManualFeed() {
        addHistoryLog("Manual feeding started");

        handler.postDelayed(() -> {
            ToggleButton feedToggleButton = findViewById(R.id.feedToggleButton);
            feedToggleButton.setChecked(false);
            databaseRef.child("manualFeed").setValue(false);
        }, 2000);
    }

    // ✅ Check schedules every minute
    private void startScheduleChecker() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                checkSchedules();
                handler.postDelayed(this, 60000); // check every 1 minute
            }
        }, 1000);
    }

    private void checkSchedules() {
        Calendar calendar = Calendar.getInstance();
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int currentMinute = calendar.get(Calendar.MINUTE);
        String today = new SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.getTime());

        for (ScheduleItem sched : schedList) {
            int hour = sched.getHour();
            int minute = sched.getMinute();
            List<String> days = sched.getDays();

            if (hour == currentHour && minute == currentMinute) {
                if (days == null || days.isEmpty() || days.contains(today)) {

                    // ✅ Unique key per schedule per minute
                    String scheduleTimestampKey = sched.getKey() + "_" + currentHour + "_" + currentMinute;

                    if (!executedScheduleTimestamps.contains(scheduleTimestampKey)) {
                        String logMsg = "Scheduled feeding executed at " +
                                String.format("%02d:%02d", currentHour, currentMinute);

                        addHistoryLog(logMsg);
                        showNotification("Pet Feeder", logMsg + " 🐾");

                        executedScheduleTimestamps.add(scheduleTimestampKey);
                    }
                }
            }
        }
    }
}
