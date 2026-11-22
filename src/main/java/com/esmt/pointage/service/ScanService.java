package com.esmt.pointage.service;

import com.esmt.pointage.dto.EtatScanReponse;
import com.esmt.pointage.entity.Etudiant;
import com.esmt.pointage.entity.QRCode;
import com.esmt.pointage.entity.Scan;
import com.esmt.pointage.repository.EtudiantRepository;
import com.esmt.pointage.repository.QRCodeRepository;
import com.esmt.pointage.repository.ScanRepository;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ScanService {
    private final ScanRepository scanRepository;
    private final QRCodeRepository qrCodeRepository;
    private final EtudiantRepository etudiantRepository;
    private static final List<String> STATUTS_PROFESSEUR = List.of("Présent", "Retard", "Fuyard");

    public ScanService(ScanRepository scanRepository, QRCodeRepository qrCodeRepository, EtudiantRepository etudiantRepository /*ConfigurationRepository configurationRepository*/) {
        this.scanRepository = scanRepository;
        this.qrCodeRepository = qrCodeRepository;
        this.etudiantRepository = etudiantRepository;
        /*this.configurationRepository = configurationRepository;*/
    }

    public Scan validerScan(Long etudiantID, String codeScanne){
    QRCode qrCodeActuel = qrCodeRepository.findFirstByOrderByIdAsc()
            .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Aucun QRCode dispo"));

    if(!codeScanne.equals(qrCodeActuel.getCode())){
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"QR code invalide");
    }

        Etudiant etudiant = etudiantRepository.findById(etudiantID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Etudiant non trouvé"));

        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime debutJournee = maintenant.toLocalDate().atStartOfDay();

        EtatScanReponse etat = etatDuJour(etudiantID);
        String nomEtat = etat.getEtat();

        if ("ABSENT".equals(nomEtat)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vous avez été marqué absent");
        }
        if ("TERMINE".equals(nomEtat)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Entrée et sortie déjà enregistrées");
        }
        if ("ATTENTE".equals(nomEtat)) {
            long s = etat.getTempsRestant();
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Revenez dans " + (s / 60) + " min " + (s % 60) + " s");
        }

        if ("ENTREE".equals(nomEtat)) {
            Scan nouveauScan = new Scan();
            nouveauScan.setEtudiant(etudiant);
            nouveauScan.setHeureEntree(maintenant);
            nouveauScan.setQrcode(qrCodeActuel);
            nouveauScan.setStatut("Présent");
            nouveauScan.setConfirme(false);
            return scanRepository.save(nouveauScan);
        }

        Scan scan = scanRepository
                .findFirstByEtudiantAndHeureEntreeBetween(etudiant, debutJournee, maintenant)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Scan introuvable"));
        scan.setHeureSortie(maintenant);
        return scanRepository.save(scan);
    }



    public Scan changerStatut(Long scanID, String nouveauStatut) {
        Scan scan = scanRepository.findById(scanID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Scan introuvable"));

        if (!STATUTS_PROFESSEUR.contains(nouveauStatut)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Statut autorisé : Présent, Retard ou Fuyard");
        }
        if ("Absent".equals(scan.getStatut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Le statut d'un étudiant absent ne peut pas être modifié");
        }

        scan.setStatut(nouveauStatut);
        scan.setConfirme(true);
        return scanRepository.save(scan);
    }

    public int validerAppel(Long classeId) {
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime debutJournee = maintenant.toLocalDate().atStartOfDay();

        List<Scan> aConfirmer = scanRepository
                .findByEtudiantClasseIdAndHeureEntreeBetweenAndStatutAndConfirmeFalse(
                        classeId, debutJournee, maintenant, "Présent");

        for (Scan scan : aConfirmer) {
            scan.setConfirme(true);
        }
        scanRepository.saveAll(aConfirmer);
        return aConfirmer.size();
    }

   @Scheduled(cron = "0 0 17 * * MON-FRI ")
    public void marquerAbsent() {
        LocalDateTime debutJournee = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime maintenant = LocalDateTime.now();

        for (Etudiant etudiant : etudiantRepository.findAll()) {
            if (!scanRepository.existsByEtudiantAndHeureEntreeBetween(etudiant, debutJournee, maintenant)) {
                String statut= "Absent";
                Scan scan = new Scan();
                scan.setEtudiant(etudiant);
                scan.setHeureEntree(LocalDateTime.now());
                scan.setStatut(statut);
                scanRepository.save(scan);

            }
        }
       List<Scan> nonConfirmes = scanRepository
               .findByHeureEntreeBetweenAndStatutAndConfirmeFalse(debutJournee, maintenant, "Présent");
       for (Scan scan : nonConfirmes) {
           scan.setStatut("Non confirmé");
       }
       scanRepository.saveAll(nonConfirmes);
    }
    private static final long delai_secondes = 600;
    public EtatScanReponse etatDuJour(Long etudiantID){
        Etudiant etudiant = etudiantRepository.findById(etudiantID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Etudiant non trouvé"));

        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime debutJournee = maintenant.toLocalDate().atStartOfDay();

        Optional<Scan> scanDuJour = scanRepository
                .findFirstByEtudiantAndHeureEntreeBetween(etudiant, debutJournee, maintenant);

        if(scanDuJour.isEmpty()){
            return new EtatScanReponse("ENTREE", 0);
        }

        Scan scan = scanDuJour.get();
        if("Absent".equals(scan.getStatut())){
            return new EtatScanReponse("ABSENT",0);
        }

        if(scan.getHeureSortie() != null) {
            return new EtatScanReponse("TERMINE",0);
        }

        long secondes = Duration.between(scan.getHeureEntree(), maintenant).toSeconds();
        
        if( secondes < delai_secondes){
            return new EtatScanReponse("ATTENTE",delai_secondes - secondes);
        }

        return new EtatScanReponse("SORTIE",0);
    }

}
