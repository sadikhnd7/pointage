package com.esmt.pointage.controller;

import com.esmt.pointage.entity.Classe;
import com.esmt.pointage.repository.ClasseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ClasseController {
    private final ClasseRepository classeRepository;
    public ClasseController(ClasseRepository classeRepository) {
        this.classeRepository = classeRepository;
    }

    @GetMapping("/api/classes")
    List<Classe> getClasses(){
        return classeRepository.findAll();
    }
    @PostMapping("/api/classes")
    public Classe addClasse(@RequestBody Classe classe){
        return classeRepository.save(classe);
    }

    @DeleteMapping("/api/classes/{id}")
    void supprimerClasse(@PathVariable Long id) {
        classeRepository.deleteById(id);
    }
}
