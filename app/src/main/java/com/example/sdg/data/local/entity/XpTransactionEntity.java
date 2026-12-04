package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "xp_transactions")
public class XpTransactionEntity {

    @PrimaryKey
    @NonNull
    private String transactionId;
    private String userId;
    private int xpAmount;
    private String source;
    private long timestamp;

    public XpTransactionEntity(@NonNull String transactionId, String userId, int xpAmount, String source, long timestamp) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.xpAmount = xpAmount;
        this.source = source;
        this.timestamp = timestamp;
    }

    @NonNull
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(@NonNull String transactionId) { this.transactionId = transactionId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public int getXpAmount() { return xpAmount; }
    public void setXpAmount(int xpAmount) { this.xpAmount = xpAmount; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
