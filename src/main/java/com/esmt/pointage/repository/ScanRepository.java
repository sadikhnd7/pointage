package com.esmt.pointage.repository;

import com.esmt.pointage.entity.Etudiant;
import com.esmt.pointage.entity.Scan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ScanRepository extends JpaRepository<Scan, Long> {
    List<Scan> findAllByOrderByHeureEntreeDesc();
    boolean existsByEtudiantAndHeureEntreeBetween(Etudiant etudiant, LocalDateTime debut, LocalDateTime fin);
    Optional<Scan> findFirstByEtudiantAndHeureEntreeBetween(Etudiant etudiant, LocalDateTime debut, LocalDateTime fin);
    List<Scan> findByEtudiantClasseIdAndHeureEntreeBetweenAndStatutAndConfirmeFalse(Long classeId, LocalDateTime debut, LocalDateTime fin, String statut);
    List<Scan> findByHeureEntreeBetweenAndStatutAndConfirmeFalse(LocalDateTime debut, LocalDateTime fin, String statut);
}
