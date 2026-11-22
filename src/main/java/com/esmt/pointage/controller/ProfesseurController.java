package com.esmt.pointage.controller;

import com.esmt.pointage.entity.Professeur;
import com.esmt.pointage.repository.ProfesseurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class ProfesseurController {
    private final ProfesseurRepository professeurRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public ProfesseurController(ProfesseurRepository professeurRepository) {
        this.professeurRepository = professeurRepository;
    }

    @GetMapping("/api/professeur")
    public List<Professeur> getProf() {
        return professeurRepository.findAll();
    }
    @PostMapping("/api/professeur")
    public Professeur addProf(@RequestBody Professeur professeur){
        if (professeurRepository.existsByEmail(professeur.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un compte existe déjà avec ce mail");
        }
        professeur.setPassword(encoder.encode(professeur.getPassword()));
        return professeurRepository.save(professeur);
    }


}
