package com.esmt.pointage.controller;

import com.esmt.pointage.dto.EtatScanReponse;
import com.esmt.pointage.dto.ScanRequest;
import com.esmt.pointage.entity.Scan;
import com.esmt.pointage.repository.ScanRepository;
import com.esmt.pointage.service.ScanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class ScanController {
    private final ScanRepository scanRepository;
    private final ScanService scanService;
    public ScanController(ScanRepository scanRepository, ScanService scanService) {
        this.scanRepository = scanRepository;
        this.scanService = scanService;
    }

    @GetMapping("/api/scan")
    public List<Scan> scanList(){
        return scanRepository.findAllByOrderByHeureEntreeDesc();
    }
    @PostMapping("/api/scan")
    public Scan scan(@RequestBody Scan scan){
        return scanRepository.save(scan);
    }

    @PostMapping("/api/scan/valider")
    Scan validerScan(@RequestBody ScanRequest request){
        return scanService.validerScan(request.getEtudiantId(), request.getCodeScanne());

    }

    @PutMapping("/api/scan/{id}/statut")
    Scan modifierStatut(@PathVariable Long id, @RequestBody String nouveauStatut) {
        return scanService.changerStatut(id,nouveauStatut);
    }

   /* @PostMapping("/api/scan/test-absents")
    void testerAbsents() {
        scanService.marquerAbsent();
    }*/
    @GetMapping("api/scan/etat/{etudiantID}")
    EtatScanReponse etat(@PathVariable Long etudiantID){
        return scanService.etatDuJour(etudiantID);
    }
    @PostMapping("/api/scan/valider-appel/{classeId}")
    int validerAppel(@PathVariable Long classeId) {
        return scanService.validerAppel(classeId);
    }

}
