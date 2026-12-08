/*
 * Projet : FindIt
 * Fichier : ObjetModel.java
 * Description:Représente un objet avec ses différentes informations : titre, description, catégorie, statut, lieu et date.
 * Responsable(s): Houda labladi
 */
package com.example.findit;

public class ObjetModel {
    private String id;
    private String titre;
    private String description;
    private String categorie;
    private String statut;
    private String lieu;
    private String date;

    public ObjetModel() {
    }

    public ObjetModel(String id, String titre, String description, String categorie, String statut, String lieu, String date) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.categorie = categorie;
        this.statut = statut;
        this.lieu = lieu;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
