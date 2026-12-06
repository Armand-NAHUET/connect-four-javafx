package Jeu;

import java.io.Serializable;

/**
 * Plateau de jeu du Puissance 4 (7 colonnes x 6 lignes).
 * Sérialisable pour pouvoir être transmis en réseau.
 *
 * Convention : grille[colonne][ligne], la ligne 0 étant le haut du plateau.
 * Une case vaut 0 (vide), 1 (rouge) ou 2 (jaune).
 *
 * @author hueta
 */
public class Plateau implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int NB_COLONNES = 7;
    public static final int NB_LIGNES = 6;
    private static final int LONGUEUR_VICTOIRE = 4;

    private final int[][] grille = new int[NB_COLONNES][NB_LIGNES];

    /**
     * Joue un pion dans une colonne (il tombe sur la première case libre).
     *
     * @return true si le coup a été joué, false si la colonne est invalide ou pleine
     */
    public boolean jouer(int colonne, int couleur) {
        if (colonne < 0 || colonne >= NB_COLONNES) {
            return false;
        }
        for (int ligne = NB_LIGNES - 1; ligne >= 0; ligne--) {
            if (grille[colonne][ligne] == 0) {
                grille[colonne][ligne] = couleur;
                return true;
            }
        }
        return false;
    }

    public int getCase(int col, int lig) {
        return grille[col][lig];
    }

    /** Vérifie si un joueur a aligné quatre pions. */
    public boolean estGagnant(int couleur) {
        // Horizontal
        for (int col = 0; col <= NB_COLONNES - LONGUEUR_VICTOIRE; col++) {
            for (int lig = 0; lig < NB_LIGNES; lig++) {
                if (verifierAlignement(col, lig, 1, 0, couleur)) {
                    return true;
                }
            }
        }
        // Vertical
        for (int col = 0; col < NB_COLONNES; col++) {
            for (int lig = 0; lig <= NB_LIGNES - LONGUEUR_VICTOIRE; lig++) {
                if (verifierAlignement(col, lig, 0, 1, couleur)) {
                    return true;
                }
            }
        }
        // Diagonale descendante
        for (int col = 0; col <= NB_COLONNES - LONGUEUR_VICTOIRE; col++) {
            for (int lig = 0; lig <= NB_LIGNES - LONGUEUR_VICTOIRE; lig++) {
                if (verifierAlignement(col, lig, 1, 1, couleur)) {
                    return true;
                }
            }
        }
        // Diagonale montante
        for (int col = 0; col <= NB_COLONNES - LONGUEUR_VICTOIRE; col++) {
            for (int lig = LONGUEUR_VICTOIRE - 1; lig < NB_LIGNES; lig++) {
                if (verifierAlignement(col, lig, 1, -1, couleur)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Vérifie un alignement de 4 pions dans une direction donnée. */
    private boolean verifierAlignement(int colDepart, int ligDepart, int deltaCol, int deltaLig, int couleur) {
        for (int i = 0; i < LONGUEUR_VICTOIRE; i++) {
            if (grille[colDepart + i * deltaCol][ligDepart + i * deltaLig] != couleur) {
                return false;
            }
        }
        return true;
    }

    /** Une colonne est pleine si sa case du haut est occupée. */
    public boolean colonnePleine(int colonne) {
        return grille[colonne][0] != 0;
    }

    public boolean plateauPlein() {
        for (int col = 0; col < NB_COLONNES; col++) {
            if (!colonnePleine(col)) {
                return false;
            }
        }
        return true;
    }

    /** Copie profonde du plateau (utilisée par Minimax). */
    protected Plateau copier() {
        Plateau copie = new Plateau();
        for (int col = 0; col < NB_COLONNES; col++) {
            System.arraycopy(grille[col], 0, copie.grille[col], 0, NB_LIGNES);
        }
        return copie;
    }

    public int[][] getPlateau() {
        return grille;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int lig = 0; lig < NB_LIGNES; lig++) {
            for (int col = 0; col < NB_COLONNES; col++) {
                sb.append(grille[col][lig]).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
