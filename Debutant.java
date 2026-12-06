package Jeu;

/**
 * Heuristique de niveau débutant.
 * Stratégie : récompense les alignements de pions de sa couleur (2, 3 ou 4 cases).
 *
 * @author hueta
 */
public class Debutant extends Heuristique {

    // Récompense selon la taille de l'alignement : 2 pions -> +1, 3 pions -> +10, 4 pions -> +50
    private static final int[] RECOMPENSES = {1, 10, 50};

    @Override
    public double evaluer(Plateau plateau, int couleur) {

        // États terminaux
        if (plateau.estGagnant(couleur)) {
            return WIN_SCORE;
        }
        if (plateau.estGagnant(autreCouleur(couleur))) {
            return LOSS_SCORE;
        }

        double evaluation = 0;
        for (int taille = 1; taille <= 3; taille++) {
            evaluation += evaluerAlignements(plateau, couleur, taille);
        }
        return evaluation;
    }

    /** Évalue tous les alignements possibles d'une taille donnée. */
    private double evaluerAlignements(Plateau plateau, int couleur, int taille) {
        double score = 0;
        int longueur = taille + 1; // nombre de cases à vérifier
        int recompense = RECOMPENSES[taille - 1];

        // Horizontal
        for (int col = 0; col <= Plateau.NB_COLONNES - longueur; col++) {
            for (int lig = 0; lig < Plateau.NB_LIGNES; lig++) {
                if (estAlignement(plateau, col, lig, 1, 0, longueur, couleur)) {
                    score += recompense;
                }
            }
        }

        // Vertical
        for (int col = 0; col < Plateau.NB_COLONNES; col++) {
            for (int lig = 0; lig <= Plateau.NB_LIGNES - longueur; lig++) {
                if (estAlignement(plateau, col, lig, 0, 1, longueur, couleur)) {
                    score += recompense;
                }
            }
        }

        // Diagonales
        for (int col = 0; col <= Plateau.NB_COLONNES - longueur; col++) {
            for (int lig = 0; lig < Plateau.NB_LIGNES; lig++) {
                // Diagonale descendante
                if (lig <= Plateau.NB_LIGNES - longueur
                        && estAlignement(plateau, col, lig, 1, 1, longueur, couleur)) {
                    score += recompense;
                }
                // Diagonale montante
                if (lig >= longueur - 1
                        && estAlignement(plateau, col, lig, 1, -1, longueur, couleur)) {
                    score += recompense;
                }
            }
        }

        return score;
    }

    /**
     * Vérifie que toutes les cases de l'alignement appartiennent au joueur.
     * (L'ancienne version comparait une somme de valeurs, ce qui comptait à tort
     * certains alignements mixtes pour la couleur 1, ex. 2 + 0 = 1 + 1.)
     */
    private boolean estAlignement(Plateau plateau, int colDepart, int ligDepart,
                                  int deltaCol, int deltaLig, int longueur, int couleur) {
        for (int i = 0; i < longueur; i++) {
            if (plateau.getCase(colDepart + i * deltaCol, ligDepart + i * deltaLig) != couleur) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void apprendre(Plateau plateau, int couleur) {
        // Cette heuristique n'apprend pas
    }
}
