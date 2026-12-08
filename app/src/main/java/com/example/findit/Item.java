/*
 * Projet : FindIt
 * Fichier : Item.java
 * Description: Modèle de données représentant un objet perdu ou trouvé avec ses informations et son statut de restitution
 * Responsable: Wissal Ennassiri
 */
package com.example.findit;

public class Item {
    private int id;
    private String title;
    private String status;   // "Perdu" ou "Trouvé"
    private String date;
    private boolean returned; // true = Retrouvé / Restitué

    public Item(int id, String title, String status, String date, boolean returned) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.date = date;
        this.returned = returned;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
    public boolean isReturned() { return returned; }
    public void setReturned(boolean returned) { this.returned = returned; }
}
