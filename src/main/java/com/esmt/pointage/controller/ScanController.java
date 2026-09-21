package com.esmt.pointage.controller;

import com.esmt.pointage.dto.ScanRequest;
import com.esmt.pointage.entity.Scan;
import com.esmt.pointage.repository.ScanRepository;
import com.esmt.pointage.service.ScanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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
        return scanRepository.findAll();
    }
    @PostMapping("/api/scan")
    public Scan scan(@RequestBody Scan scan){
        return scanRepository.save(scan);
    }

    @PostMapping("/api/scan/valider")
    Scan validerScan(@RequestBody ScanRequest request){
        return scanService.validerScan(request.getEtudiantId(), request.getCodeScanne());

    }

    @PostMapping("/api/scan/test-absents")
    void testerAbsents() {
        scanService.marquerAbsent();
    }
}
