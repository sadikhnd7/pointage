package com.esmt.pointage.controller;


import com.esmt.pointage.entity.Configuration;
import com.esmt.pointage.repository.ConfigurationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConfigurationController {
    private final ConfigurationRepository configurationRepository;
    public ConfigurationController(ConfigurationRepository configurationRepository) {
        this.configurationRepository = configurationRepository;
    }

    @GetMapping("/api/configuration")
    Configuration getConfiguration(){
        return configurationRepository.findFirstByOrderByIdAsc().orElse(new Configuration());
    }

    @PostMapping("/api/configuration")
    Configuration modifierConfiguration(@RequestBody Configuration newConfig){
        Configuration configuration = configurationRepository.findFirstByOrderByIdAsc().orElse(new Configuration());
        configuration.setHeureLimite(newConfig.getHeureLimite());
        return configurationRepository.save(configuration);
    }

}
