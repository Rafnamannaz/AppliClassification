package models;

import javafx.scene.paint.Color;

public class Category {
    private String nom;
    private Color couleur;

    public Category(String nom, Color couleur) {
        this.nom = nom;
        this.couleur = couleur;
    }

    /** 
     * @return String
     */
    public String getNom() {
        return nom;
    }

    /** 
     * @param nom
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /** 
     * @return Color
     */
    public Color getCouleur() {
        return couleur;
    }

    /** 
     * @param couleur
     */
    public void setCouleur(Color couleur) {
        this.couleur = couleur;
    }

    /** 
     * @param r
     * @param g
     * @param b
     */
    public void setCouleur(int r, int g, int b) {
        this.couleur = Color.rgb(r, g, b);
    }
}
