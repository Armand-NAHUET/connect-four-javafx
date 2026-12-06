package Jeu;

/**
 * Heuristique de niveau expert, avec apprentissage.
 * Stratégie : alterne entre un mode défensif (Confirme) et un mode offensif
 * (Debutant) selon des coefficients ajustés après chaque partie.
 *
 * @author hueta
 */
public class Expert extends Heuristique {

    private static final Heuristique DEFENSE = new Confirme();
    private static final Heuristique ATTAQUE = new Debutant();

    // Coefficients (persistés entre les parties)
    private final ValeursAppr coefficients = new ValeursAppr();

    // Compteurs de la partie en cours
    private int coupsAttaque = 0;
    private int coupsDefense = 0;

    @Override
    public double evaluer(Plateau plateau, int couleur) {

        double scoreDefense = DEFENSE.evaluer(plateau, couleur);
        double scoreAttaque = ATTAQUE.evaluer(plateau, couleur);

        double evalDefense = coefficients.getValeur1() * scoreDefense;
        double evalAttaque = coefficients.getValeur2() * scoreAttaque;

        // Sélection du meilleur mode et comptabilisation
        if (evalAttaque > evalDefense) {
            coupsAttaque++;
            return scoreAttaque;
        }
        coupsDefense++;
        return scoreDefense;
    }

    /**
     * Ajuste les coefficients selon le résultat de la partie : la stratégie
     * dominante est renforcée en cas de victoire, affaiblie en cas de défaite.
     * Une égalité ne modifie rien.
     */
    @Override
    protected void apprendre(Plateau plateau, int couleur) {
        boolean victoire = plateau.estGagnant(couleur);
        boolean defaite = plateau.estGagnant(autreCouleur(couleur));

        if (victoire || defaite) {
            boolean attaqueDominante = coupsAttaque > coupsDefense;
            // Victoire : on renforce le mode dominant ; défaite : on l'affaiblit
            boolean renforcerAttaque = (victoire == attaqueDominante);
            if (renforcerAttaque) {
                coefficients.update(-1, +1);
            } else {
                coefficients.update(+1, -1);
            }
        }

        coupsAttaque = 0;
        coupsDefense = 0;
    }
}
