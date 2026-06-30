package com.miguell.shorty.repositories;

import com.miguell.shorty.entities.Link;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LinkRepository extends JpaRepository<Link, Long> {
    Optional<Link> findByShortCode(String shortCode);

    // Atomic increment so concurrent redirects don't lose counts (no read-modify-write).
    @Modifying
    @Query("update Link l set l.accessCount = l.accessCount + 1 where l.shortCode = :shortCode")
    int incrementAccessCount(@Param("shortCode") String shortCode);
}
