package models;

import org.jetbrains.annotations.NotNull;

import java.awt.Shape;
import java.awt.Color;

public class Category {
    private String nom;
    private Color couleur;
    private Shape forme;

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    public Color getCouleur() {
        return couleur;
    }

    public void setCouleur(int r, int g, int b) {
        this.couleur = new Color(r, g, b);
    }

    public void setCouleur(Color couleur) {
        this.setCouleur(couleur.getRed(), couleur.getGreen(), couleur.getBlue());
    }
}
