package com.esmt.pointage.controller;

import com.esmt.pointage.entity.Admin;
import com.esmt.pointage.repository.AdminRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class AdminController {
    private final AdminRepository adminRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public AdminController(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @GetMapping("/api/admin")
    List<Admin> getAdmin(){
        return adminRepository.findAll();
    }
    @PostMapping("/api/admin")
    public Admin addAdmin(@RequestBody Admin admin){
        if (adminRepository.existsByEmail(admin.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un compte existe déjà avec ce mail");
        }
        admin.setPassword(encoder.encode(admin.getPassword()));
        return adminRepository.save(admin);
    }
}
