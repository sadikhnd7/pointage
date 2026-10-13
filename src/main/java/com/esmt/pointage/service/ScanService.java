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
import java.util.Optional;

@Service
public class ScanService {
    private final ScanRepository scanRepository;
    private final QRCodeRepository qrCodeRepository;
    private final EtudiantRepository etudiantRepository;
    /*private final ConfigurationRepository configurationRepository;*/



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

    /*Configuration configuration = configurationRepository.findFirstByOrderByIdAsc()
            .orElse(new Configuration());

        if (configuration.getHeureLimite() == null){
            configuration.setHeureLimite(LocalTime.of(8,15));
        }

    String statut;
    if(LocalTime.now().isAfter(configuration.getHeureLimite())){
    statut ="En retard";
    }else{
        statut ="À l'heure";
    }*/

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
            return scanRepository.save(nouveauScan);
        }

        Scan scan = scanRepository
                .findFirstByEtudiantAndHeureEntreeBetween(etudiant, debutJournee, maintenant)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Scan introuvable"));
        scan.setHeureSortie(maintenant);
        return scanRepository.save(scan);
    }



    public Scan changerStatut(Long scanID, String nouveauStatut){
    Scan scan = scanRepository.findById(scanID)
             .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Erreur 404"));

        if (nouveauStatut.equals("Fuyard")
                && !scan.getStatut().equals("Présent")){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Erreur");
        }else {
            scan.setStatut(nouveauStatut);
        }
        return scanRepository.save(scan);
    }

   @Scheduled(cron = "0 0 10 * * * ")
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
