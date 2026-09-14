package com.esmt.pointage.controller;

import com.esmt.pointage.entity.QRCode;
import com.esmt.pointage.repository.QRCodeRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class QRCodeController {
    private final QRCodeRepository qrCodeRepository;
    public QRCodeController(QRCodeRepository qrCodeRepository) {
        this.qrCodeRepository = qrCodeRepository;
    }
    @GetMapping("/api/qrcode")
    List<QRCode> getQRCode(){
        return qrCodeRepository.findAll();
    }
    @PostMapping("/api/qrcode")
    public QRCode addQRCode(@RequestBody QRCode qrCode){
        return qrCodeRepository.save(qrCode);
    }

    @DeleteMapping("/api/qrcode/{id}")
    void supprimerQrCode(@PathVariable Long id) {
        qrCodeRepository.deleteById(id);
    }
}
