package com.wisely.library.repository;

import com.wisely.library.entity.LibrarySettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LibrarySettingsRepository extends JpaRepository<LibrarySettings, UUID> {

    @Query("SELECT ls FROM LibrarySettings ls ORDER BY ls.updatedAt DESC")
    Optional<LibrarySettings> findCurrentSettings();
}
