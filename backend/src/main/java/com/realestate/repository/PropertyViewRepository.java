package com.realestate.repository;

import com.realestate.model.PropertyView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface PropertyViewRepository extends JpaRepository<PropertyView, Long> {
    long countByPropertyId(Long propertyId);

    @Query("SELECT pv FROM PropertyView pv JOIN FETCH pv.user WHERE pv.property.id = :propertyId ORDER BY pv.viewedAt DESC")
    List<PropertyView> findByPropertyIdWithUser(Long propertyId);
}
