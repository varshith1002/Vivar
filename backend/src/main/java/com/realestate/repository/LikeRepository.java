package com.realestate.repository;

import com.realestate.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByUserIdAndPropertyId(Long userId, Long propertyId);
    boolean existsByUserIdAndPropertyId(Long userId, Long propertyId);
    List<Like> findByPropertyId(Long propertyId);
    long countByPropertyId(Long propertyId);

    @Query("SELECT l FROM Like l JOIN FETCH l.user WHERE l.property.id = :propertyId")
    List<Like> findByPropertyIdWithUser(Long propertyId);
}
