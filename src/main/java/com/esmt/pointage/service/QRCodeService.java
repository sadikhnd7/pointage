package com.esmt.pointage.service;

import com.esmt.pointage.entity.QRCode;
import com.esmt.pointage.repository.QRCodeRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class QRCodeService {
    private final QRCodeRepository qrCodeRepository;

    public QRCodeService(QRCodeRepository qrCodeRepository) {
        this.qrCodeRepository = qrCodeRepository;
    }

     public QRCode regenererQRCode() {
         QRCode qrCode = qrCodeRepository.findFirstByOrderByIdAsc().orElse(new QRCode());
         qrCode.setCode(UUID.randomUUID().toString());
        return qrCodeRepository.save(qrCode);
    }
    @Scheduled(fixedRate = 3000000)
    public void rafraichirQrCode() {
        regenererQRCode();
    }


}
