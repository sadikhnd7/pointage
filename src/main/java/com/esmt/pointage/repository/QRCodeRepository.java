package com.esmt.pointage.repository;

import com.esmt.pointage.entity.QRCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QRCodeRepository extends JpaRepository<QRCode, Long> {
    Optional<QRCode> findFirstByOrderByIdAsc();
}
