// HistoryItem.java
package com.example.autopetfeeder;

public class HistoryItem {
    public String message;
    public long timestamp;
    public String key; // 🔑 para sa Firebase reference

    public HistoryItem() {} // needed by Firebase

    public HistoryItem(String message, long timestamp) {
        this.message = message;
        this.timestamp = timestamp;
    }
}
