package com.esmt.pointage.service;

import com.esmt.pointage.entity.Configuration;
import com.esmt.pointage.entity.Etudiant;
import com.esmt.pointage.entity.QRCode;
import com.esmt.pointage.entity.Scan;
import com.esmt.pointage.repository.ConfigurationRepository;
import com.esmt.pointage.repository.EtudiantRepository;
import com.esmt.pointage.repository.QRCodeRepository;
import com.esmt.pointage.repository.ScanRepository;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class ScanService {
    private final ScanRepository scanRepository;
    private final QRCodeRepository qrCodeRepository;
    private final EtudiantRepository etudiantRepository;
    private final ConfigurationRepository configurationRepository;

    public ScanService(ScanRepository scanRepository, QRCodeRepository qrCodeRepository, EtudiantRepository etudiantRepository, ConfigurationRepository configurationRepository) {
        this.scanRepository = scanRepository;
        this.qrCodeRepository = qrCodeRepository;
        this.etudiantRepository = etudiantRepository;
        this.configurationRepository = configurationRepository;
    }

    public Scan validerScan(Long etudiantID, String codeScanne){
    QRCode qrCodeActuel = qrCodeRepository.findFirstByOrderByIdAsc()
            .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Aucun QRCode dispo"));

    if(!codeScanne.equals(qrCodeActuel.getCode())){
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"QR code invalide");
    }

    Configuration configuration = configurationRepository.findFirstByOrderByIdAsc()
            .orElse(new Configuration());

        if (configuration.getHeureLimite() == null){
            configuration.setHeureLimite(LocalTime.of(8,15));
        }

    String statut;
    if(LocalTime.now().isAfter(configuration.getHeureLimite())){
    statut ="En retard";
    }else{
        statut ="À l'heure";
    }

        Etudiant etudiant = etudiantRepository.findById(etudiantID)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Etudiant non trouvé"));

        LocalDateTime debutJournee = LocalDateTime.now().toLocalDate().atStartOfDay();
        if (scanRepository.existsByEtudiantAndDateBetween(etudiant, debutJournee, LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vous avez déjà scanné aujourd'hui");
        }

        Scan scan = new Scan();
            scan.setEtudiant(etudiant);
            scan.setDate(LocalDateTime.now());
            scan.setQrcode(qrCodeActuel);
            scan.setStatut(statut);
    return scanRepository.save(scan);

    }

    public Scan changerStatut(Long scanID, String nouveauStatut){
    Scan scan = scanRepository.findById(scanID)
             .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Erreur 404"));

        if (nouveauStatut.equals("Fuyard")
                && !scan.getStatut().equals("À l'heure")
                && !scan.getStatut().equals("En retard")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Erreur");
        }else {
            scan.setStatut(nouveauStatut);
        }
        return scanRepository.save(scan);
    }

   /* @Scheduled(cron = "0 0 10 * * * ")
    public void marquerAbsent() {
        LocalDateTime debutJournee = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime maintenant = LocalDateTime.now();

        for (Etudiant etudiant : etudiantRepository.findAll()) {
            if (!scanRepository.existsByEtudiantAndDateBetween(etudiant, debutJournee, maintenant)) {
                String statut= "Absent";
                Scan scan = new Scan();
                scan.setEtudiant(etudiant);
                scan.setDate(LocalDateTime.now());
                scan.setStatut(statut);
                 scanRepository.save(scan);

            }
        }

    }*/

}
