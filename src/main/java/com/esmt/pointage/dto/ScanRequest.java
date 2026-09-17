package com.esmt.pointage.dto;

public class ScanRequest {
    private Long etudiantId;
    private String codeScanne;

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public String getCodeScanne() {
        return codeScanne;
    }

    public void setCodeScanne(String codeScanne) {
        this.codeScanne = codeScanne;
    }
}
