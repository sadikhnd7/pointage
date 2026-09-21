package com.esmt.pointage.repository;

import com.esmt.pointage.entity.Professeur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfesseurRepository  extends JpaRepository<Professeur,Long> {
}
