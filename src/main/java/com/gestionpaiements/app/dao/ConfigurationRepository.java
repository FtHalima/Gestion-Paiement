package com.gestionpaiements.app.dao;

import com.gestionpaiements.app.model.ConfigurationApp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfigurationRepository extends JpaRepository<ConfigurationApp, Long> {
    // Assuming only one row; we can fetch first
    Optional<ConfigurationApp> findFirstByOrderByIdAsc();
}