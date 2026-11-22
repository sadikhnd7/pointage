package com.esmt.pointage.controller;

import com.esmt.pointage.entity.Etudiant;
import com.esmt.pointage.repository.EtudiantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
@RestController
public class EtudiantController {
    private final EtudiantRepository etudiantRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public EtudiantController(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }

    @GetMapping("/api/etudiants")
    List<Etudiant> getEtudiants() {
        return etudiantRepository.findAll();
    }
    @PostMapping("/api/etudiants")
    public Etudiant addEtudiant(@RequestBody Etudiant etudiant) {
        if (etudiantRepository.existsByEmail(etudiant.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un compte existe déjà avec ce mail");
        }
        etudiant.setPassword(encoder.encode(etudiant.getPassword()));
        return etudiantRepository.save(etudiant);
    }

    @DeleteMapping("/api/etudiants/{id}")
    void supprimerEtudiant(@PathVariable Long id) {

        etudiantRepository.deleteById(id);
    }

}
