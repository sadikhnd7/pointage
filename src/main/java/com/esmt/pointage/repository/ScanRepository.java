package com.esmt.pointage.repository;

import com.esmt.pointage.entity.Etudiant;
import com.esmt.pointage.entity.Scan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface ScanRepository extends JpaRepository<Scan, Long> {
    boolean existsByEtudiantAndDateBetween(Etudiant etudiant, LocalDateTime debut, LocalDateTime fin);
}
