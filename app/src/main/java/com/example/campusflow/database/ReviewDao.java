package com.example.campusflow.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.campusflow.model.ServiceReview;
import java.util.List;

/**
 * DATA ACCESS OBJECT (DAO) : ReviewDao
 * RÔLE : Requêtes SQL pour la gestion des avis et notes de services.
 */
@Dao
public interface ReviewDao {
    @Insert
    long insert(ServiceReview review);

    @Query("SELECT * FROM service_reviews WHERE serviceId = :serviceId ORDER BY id DESC")
    List<ServiceReview> getForService(int serviceId);

    @Query("SELECT COALESCE(AVG(rating), 0) FROM service_reviews WHERE serviceId = :serviceId")
    float averageRating(int serviceId);
}
