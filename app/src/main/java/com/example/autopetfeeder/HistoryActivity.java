// HistoryActivity.java
package com.example.autopetfeeder;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseReference historyRef;
    private final List<HistoryItem> items = new ArrayList<>();
    private final List<String> keys = new ArrayList<>();
    private HistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        RecyclerView rv = findViewById(R.id.recyclerHistory);
        rv.setLayoutManager(new LinearLayoutManager(this));

        FirebaseDatabase db = FirebaseDatabase.getInstance(
                "https://autopetfeeder-cc6d7-default-rtdb.asia-southeast1.firebasedatabase.app"
        );
        historyRef = db.getReference("petFeeder").child("history");

        adapter = new HistoryAdapter(items, keys, historyRef);
        rv.setAdapter(adapter);

        // Listen for updates (newest first)
        historyRef.orderByChild("timestamp").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snap) {
                items.clear();
                keys.clear();
                for (DataSnapshot child : snap.getChildren()) {
                    HistoryItem hi = child.getValue(HistoryItem.class);
                    if (hi != null) {
                        items.add(hi);
                        keys.add(child.getKey()); // store Firebase key
                    }
                }
                Collections.reverse(items);
                Collections.reverse(keys);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("HISTORY", "load cancelled", error.toException());
            }
        });
    }
}
