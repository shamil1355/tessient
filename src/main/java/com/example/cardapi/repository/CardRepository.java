package com.example.cardapi.repository;

import com.example.cardapi.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {

    @Query("SELECT c FROM Card c WHERE " +
            "(:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:email IS NULL OR c.email = :email) AND " +
            "(:country IS NULL OR c.country = :country) AND " +
            "(:city IS NULL OR c.city = :city)")
    List<Card> findByCriteria(
            @Param("name") String name,
            @Param("email") String email,
            @Param("country") String country,
            @Param("city") String city
    );
}
