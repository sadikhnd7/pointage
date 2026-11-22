package com.esmt.pointage.service;

import com.esmt.pointage.dto.LoginResponse;
import com.esmt.pointage.entity.Admin;
import com.esmt.pointage.entity.Etudiant;
import com.esmt.pointage.entity.Professeur;
import com.esmt.pointage.repository.AdminRepository;
import com.esmt.pointage.repository.EtudiantRepository;
import com.esmt.pointage.repository.ProfesseurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;

@Service
public class AuthService {
    private final EtudiantRepository etudiantRepository;
    private final AdminRepository adminRepository;
    private final ProfesseurRepository professeurRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(EtudiantRepository etudiantRepository, AdminRepository adminRepository, ProfesseurRepository professeurRepository) {
        this.etudiantRepository = etudiantRepository;
        this.adminRepository = adminRepository;
        this.professeurRepository = professeurRepository;
    }
    public LoginResponse login(String email, String password) {
        Optional<Etudiant> etudiant = etudiantRepository.findByEmail(email);
        if (etudiant.isPresent() && encoder.matches(password, etudiant.get().getPassword())) {
            Etudiant e = etudiant.get();
            return new LoginResponse("ETUDIANT", e.getId(), e.getPrenom() + " " + e.getNom());
        }

        Optional<Professeur> professeur = professeurRepository.findByEmail(email);
        if (professeur.isPresent() && encoder.matches(password, professeur.get().getPassword())) {
            Professeur p = professeur.get();
            return new LoginResponse("PROFESSEUR", p.getId(), p.getPrenom() + " " + p.getNom());
        }

        Optional<Admin> admin = adminRepository.findByEmail(email);
        if (admin.isPresent() && encoder.matches(password, admin.get().getPassword())) {
            Admin a = admin.get();
            return new LoginResponse("ADMIN", a.getId(), a.getNom());
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Mail ou mot de passe incorrect");
    }
}
