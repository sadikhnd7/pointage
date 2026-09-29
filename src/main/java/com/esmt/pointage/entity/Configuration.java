package com.esmt.pointage.entity;
import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
public class Configuration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalTime heureLimite;
    public Configuration() {

    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {

        this.id = id;
    }

    public LocalTime getHeureLimite() {

        return heureLimite;
    }

    public void setHeureLimite(LocalTime heureLimite) {

        this.heureLimite = heureLimite;
    }
}
