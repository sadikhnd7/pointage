package com.esmt.pointage.dto;

public class EtatScanReponse {
    private String etat;
    private long tempsRestant;
    public EtatScanReponse(String etat, long tempsRestant) {
        this.etat = etat;
        this.tempsRestant = tempsRestant;
    }
    public  String getEtat() {
        return  etat;
    }
    public long getTempsRestant() {
        return tempsRestant;
    }
}
