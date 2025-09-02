// HistoryAdapter.java
package com.example.autopetfeeder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {

    private final List<HistoryItem> data;
    private final List<String> keys;
    private final DatabaseReference historyRef;

    public HistoryAdapter(List<HistoryItem> data, List<String> keys, DatabaseReference historyRef) {
        this.data = data;
        this.keys = keys;
        this.historyRef = historyRef;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtMessage, txtTime;
        ImageButton btnDelete;
        VH(@NonNull View itemView) {
            super(itemView);
            txtMessage = itemView.findViewById(R.id.txtMessage);
            txtTime = itemView.findViewById(R.id.txtTime);
            btnDelete = itemView.findViewById(R.id.btnDeleteHistory);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        HistoryItem item = data.get(position);
        holder.txtMessage.setText(item.message != null ? item.message : "");

        String formatted = formatTime(item.timestamp);
        holder.txtTime.setText(formatted);

        // Delete button functionality
        holder.btnDelete.setOnClickListener(v -> {
            String key = keys.get(holder.getAdapterPosition());
            if (key != null) {
                historyRef.child(key).removeValue();
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private String formatTime(long ts) {
        if (ts <= 0) return "";
        Date d = new Date(ts);
        return new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault()).format(d);
    }
}
