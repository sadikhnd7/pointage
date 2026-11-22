package com.esmt.pointage.repository;

import com.esmt.pointage.entity.Professeur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProfesseurRepository  extends JpaRepository<Professeur,Long> {
    Optional<Professeur> findByEmail(String email);
    boolean existsByEmail(String email);
}
