package Jeu;

/**
 * Contrat commun à toutes les heuristiques d'évaluation de plateau.
 * Une heuristique permet à l'IA d'estimer la qualité d'une position.
 *
 * @author hueta
 */
public abstract class Heuristique {

    // Scores des états terminaux
    protected static final double WIN_SCORE = Double.POSITIVE_INFINITY;
    protected static final double LOSS_SCORE = Double.NEGATIVE_INFINITY;

    /** Évalue la qualité d'un plateau pour un joueur donné. */
    public abstract double evaluer(Plateau plateau, int couleur);

    /** Permet à l'heuristique d'apprendre de la partie (utilisé uniquement par Expert). */
    protected abstract void apprendre(Plateau plateau, int couleur);

    /** Retourne la couleur adverse. */
    protected int autreCouleur(int couleur) {
        return (couleur == 1) ? 2 : 1;
    }
}
