package com.folkbridge.artform.repository;

import com.folkbridge.artform.entity.ArtForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public interface ArtFormRepository extends JpaRepository<ArtForm, Long> {

    Optional<ArtForm> findByName(String name);

    boolean existsByName(String name);
}
