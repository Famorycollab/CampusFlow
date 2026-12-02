package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * ====================================================================================
 * ENTITÉ ROOM : ServiceReview (Table SQLite 'service_reviews')
 * RÔLE : Stocke les notes et avis des étudiants sur les services universitaires.
 * ====================================================================================
 */
@Entity(tableName = "service_reviews")
public class ServiceReview {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int serviceId;
    public int userId;
    public String userName;
    public float rating; // 1.0 à 5.0
    public String comment;
    public long createdAt;

    public ServiceReview(int serviceId, int userId, String userName, float rating, String comment, long createdAt) {
        this.serviceId = serviceId;
        this.userId = userId;
        this.userName = userName;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }
}
