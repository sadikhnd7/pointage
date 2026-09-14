package com.esmt.pointage.controller;

import com.esmt.pointage.entity.Admin;
import com.esmt.pointage.repository.AdminRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AdminController {
    private final AdminRepository adminRepository;
    public AdminController(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @GetMapping("/api/admin")
    List<Admin> getAdmin(){
        return adminRepository.findAll();
    }
    @PostMapping("/api/admin")
    public Admin addAdmin(@RequestBody Admin admin){
        return adminRepository.save(admin);
    }
}
