package Jeu;

/**
 * Heuristique de niveau confirmé.
 * Stratégie : matrice de poids positionnels (nombre de Puissance 4 possibles
 * depuis chaque case) pour évaluer l'importance de chaque pion.
 *
 * @author hueta
 */
public class Confirme extends Heuristique {

    // Poids indexés par [colonne][ligne]
    private static final int[][] POIDS_POSITIONS = {
        {3, 4, 5, 5, 4, 3},
        {4, 6, 8, 8, 6, 4},
        {5, 8, 11, 11, 8, 5},
        {7, 10, 14, 14, 10, 7},
        {5, 8, 11, 11, 8, 5},
        {4, 6, 8, 8, 6, 4},
        {3, 4, 5, 5, 4, 3}
    };

    @Override
    public double evaluer(Plateau plateau, int couleur) {

        int adversaire = autreCouleur(couleur);

        // États terminaux
        if (plateau.estGagnant(couleur)) {
            return WIN_SCORE;
        }
        if (plateau.estGagnant(adversaire)) {
            return LOSS_SCORE;
        }

        int scoreJoueur = 0;
        int scoreAdversaire = 0;

        for (int col = 0; col < Plateau.NB_COLONNES; col++) {
            for (int lig = 0; lig < Plateau.NB_LIGNES; lig++) {
                int caseActuelle = plateau.getCase(col, lig);
                int poids = POIDS_POSITIONS[col][lig];

                if (caseActuelle == couleur) {
                    scoreJoueur += poids;
                } else if (caseActuelle == adversaire) {
                    scoreAdversaire += poids;
                }
            }
        }

        // Différence entre nos positions et celles de l'adversaire
        return scoreJoueur - scoreAdversaire;
    }

    @Override
    protected void apprendre(Plateau plateau, int couleur) {
        // Cette heuristique n'apprend pas
    }
}
