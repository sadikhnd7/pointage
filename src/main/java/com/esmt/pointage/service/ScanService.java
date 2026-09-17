package com.esmt.pointage.service;

import com.esmt.pointage.entity.Etudiant;
import com.esmt.pointage.entity.QRCode;
import com.esmt.pointage.entity.Scan;
import com.esmt.pointage.repository.EtudiantRepository;
import com.esmt.pointage.repository.QRCodeRepository;
import com.esmt.pointage.repository.ScanRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class ScanService {
    private final ScanRepository scanRepository;
    private final QRCodeRepository qrCodeRepository;
    private final EtudiantRepository etudiantRepository;

    public ScanService(ScanRepository scanRepository, QRCodeRepository qrCodeRepository, EtudiantRepository etudiantRepository) {
        this.scanRepository = scanRepository;
        this.qrCodeRepository = qrCodeRepository;
        this.etudiantRepository = etudiantRepository;
    }

    public Scan validerScan(Long etudiantID, String codeScanne){
    QRCode qrCodeActuel = qrCodeRepository.findFirstByOrderByIdAsc()
            .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Aucun QRCode dispo"));
    if(!codeScanne.equals(qrCodeActuel.getCode())){
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"QR code invalide");
    }
        Etudiant etudiant = etudiantRepository.findById(etudiantID)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Etudiant non trouvé"));

        Scan scan = new Scan();
            scan.setEtudiant(etudiant);
            scan.setDate(LocalDateTime.now());
            scan.setQrcode(qrCodeActuel);
            scan.setStatut("à l'heure");
    return scanRepository.save(scan);

    }
}
