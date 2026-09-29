package com.esmt.pointage.service;

import com.esmt.pointage.entity.Etudiant;
import com.esmt.pointage.repository.EtudiantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final EtudiantRepository etudiantRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }
    public Etudiant login(String email, String password){
        Etudiant etudiant = etudiantRepository.findByEmail(email)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Mail ou mot de passe incorrect"));
        if(!encoder.matches(password,etudiant.getPassword())){
            throw  new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Mail ou mot de passe incorrect");

        }
        return etudiant;
    }
}
