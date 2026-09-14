package com.esmt.pointage.controller;

import com.esmt.pointage.entity.Scan;
import com.esmt.pointage.repository.ScanRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ScanController {
    private final ScanRepository scanRepository;
    public ScanController(ScanRepository scanRepository) {
        this.scanRepository = scanRepository;
    }

    @GetMapping("/api/scan")
    public List<Scan> scanList(){
        return scanRepository.findAll();
    }
    @PostMapping("/api/scan")
    public Scan scan(@RequestBody Scan scan){
        return scanRepository.save(scan);
    }
}
