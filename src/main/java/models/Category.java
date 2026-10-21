package models;

import javafx.scene.paint.Color;

public class Category {
    private String nom;
    private Color couleur;

    public Category(String nom, Color couleur) {
        this.nom = nom;
        this.couleur = couleur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Color getCouleur() {
        return couleur;
    }

    public void setCouleur(Color couleur) {
        this.couleur = couleur;
    }

    public void setCouleur(int r, int g, int b) {
        this.couleur = Color.rgb(r, g, b);
    }
}
