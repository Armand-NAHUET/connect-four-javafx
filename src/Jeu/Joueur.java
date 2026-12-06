package Jeu;

import java.io.Serializable;
import java.util.Objects;

/**
 * Joueur (humain ou ordinateur).
 * Sérialisable pour pouvoir être transmis en réseau.
 *
 * @author hueta
 */
public class Joueur implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nom réservé aux ordinateurs : interdit aux joueurs humains. */
    public static final String NOM_ORDINATEUR = "ordi";

    private final String nom;
    protected int couleur; // 1 = rouge, 2 = jaune, 0 = pas encore attribuée

    public Joueur(String nom, int couleur) {
        this.nom = nom;
        this.couleur = couleur;
    }

    public Joueur(String nom) {
        this.nom = nom;
    }

    /** Redéfini par Ordinateur. */
    protected boolean estOrdinateur() {
        return false;
    }

    public void setCouleur(int couleur) {
        this.couleur = couleur;
    }

    public int getCouleur() {
        return couleur;
    }

    public String getNom() {
        return nom;
    }

    protected int couleurAdv() {
        return (couleur == 1) ? 2 : 1;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Joueur autre)) {
            return false;
        }
        return couleur == autre.couleur && Objects.equals(nom, autre.nom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, couleur);
    }
}
