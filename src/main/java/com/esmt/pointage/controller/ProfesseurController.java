package com.esmt.pointage.controller;

import com.esmt.pointage.entity.Professeur;
import com.esmt.pointage.repository.ProfesseurRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProfesseurController {
    private final ProfesseurRepository professeurRepository;

    public ProfesseurController(ProfesseurRepository professeurRepository) {
        this.professeurRepository = professeurRepository;
    }

    @GetMapping("/api/professeur")
    public List<Professeur> getProf() {

        return professeurRepository.findAll();
    }

    @PostMapping("/api/professeur")
    public Professeur addProf(@RequestBody Professeur professeur){
        return professeurRepository.save(professeur);
    }


}
