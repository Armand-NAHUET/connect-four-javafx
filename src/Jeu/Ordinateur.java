package Jeu;

/**
 * Joueur ordinateur utilisant l'algorithme Minimax.
 * Le niveau de difficulté est déterminé par l'heuristique fournie.
 *
 * @author hueta
 */
public class Ordinateur extends Joueur {

    private final Heuristique heuristique;

    public Ordinateur(int couleur, Heuristique heuristique) {
        super(NOM_ORDINATEUR, couleur);
        this.heuristique = heuristique;
    }

    @Override
    protected boolean estOrdinateur() {
        return true;
    }

    /** Calcule le meilleur coup selon Minimax et renvoie la colonne choisie. */
    public int jouer(Plateau plateau, int profondeur, boolean tourMax) {
        double[] resultat = minimax(plateau, profondeur, tourMax);
        int colonne = (int) resultat[1];
        System.out.println("L'ordinateur joue la colonne " + colonne);
        return colonne;
    }

    /** Minimax récursif. Renvoie {score, colonne}. */
    private double[] minimax(Plateau plateau, int profondeur, boolean tourMax) {

        int couleur = getCouleur();
        int couleurAdv = couleurAdv();

        // Cas terminaux : victoire ou défaite
        if (plateau.estGagnant(couleur)) {
            return new double[]{Double.POSITIVE_INFINITY, -1};
        }
        if (plateau.estGagnant(couleurAdv)) {
            return new double[]{Double.NEGATIVE_INFINITY, -1};
        }

        // Plateau plein (égalité) ou profondeur atteinte : évaluation heuristique
        if (profondeur == 0 || plateau.plateauPlein()) {
            return new double[]{heuristique.evaluer(plateau, couleur), -1};
        }

        double meilleurScore = tourMax ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
        int meilleureColonne = -1;

        for (int col = 0; col < Plateau.NB_COLONNES; col++) {
            if (plateau.colonnePleine(col)) {
                continue;
            }

            // Simulation du coup sur une copie
            Plateau copie = plateau.copier();
            copie.jouer(col, tourMax ? couleur : couleurAdv);

            double score = minimax(copie, profondeur - 1, !tourMax)[0];

            boolean meilleur = tourMax ? score > meilleurScore : score < meilleurScore;
            if (meilleur) {
                meilleurScore = score;
                meilleureColonne = col;
            }
        }

        // Tous les coups sont perdants (scores infinis égaux) : on joue le premier coup légal
        if (meilleureColonne == -1) {
            for (int col = 0; col < Plateau.NB_COLONNES; col++) {
                if (!plateau.colonnePleine(col)) {
                    meilleureColonne = col;
                    break;
                }
            }
        }

        return new double[]{meilleurScore, meilleureColonne};
    }

    /** Permet à l'heuristique d'apprendre (utilisé uniquement par Expert). */
    protected void apprendre(Plateau plateau) {
        heuristique.apprendre(plateau, couleur);
    }
}
