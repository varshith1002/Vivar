package com.realestate.repository;

import com.realestate.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByBrokerIdAndIsActiveTrue(Long brokerId);
    List<Property> findByIsActiveTrueOrderByCreatedAtDesc();

    @Query("SELECT p FROM Property p WHERE p.isActive = true AND " +
           "(LOWER(p.location) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Property> searchByKeyword(String keyword);

    @Query("SELECT p FROM Property p WHERE p.isActive = true AND " +
           "p.propertyType = :type")
    List<Property> filterByType(String type);

    @Query("SELECT p FROM Property p WHERE p.isActive = true AND " +
           "p.listingType = :listingType")
    List<Property> filterByListingType(String listingType);

    long countByBrokerIdAndIsActiveTrue(Long brokerId);

    @Query("SELECT COALESCE(SUM(1), 0) FROM PropertyView pv WHERE pv.property.broker.id = :brokerId")
    long countViewsByBrokerId(Long brokerId);

    @Query("SELECT COALESCE(SUM(1), 0) FROM Like l WHERE l.property.broker.id = :brokerId")
    long countLikesByBrokerId(Long brokerId);
}
