package com.esmt.pointage.repository;

import com.esmt.pointage.entity.Etudiant;
import com.esmt.pointage.entity.Scan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ScanRepository extends JpaRepository<Scan, Long> {
    List<Scan> findAllByOrderByDateDesc();
    boolean existsByEtudiantAndDateBetween(Etudiant etudiant, LocalDateTime debut, LocalDateTime fin);
}
