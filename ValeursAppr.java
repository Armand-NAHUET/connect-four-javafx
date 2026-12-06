package Jeu;

import java.util.prefs.Preferences;

/**
 * Coefficients de logique floue de l'heuristique Expert.
 * Les valeurs sont persistées entre les sessions avec java.util.prefs.
 *
 * @author hueta
 */
class ValeursAppr {

    private static final int MIN = 1;
    private static final int MAX = 20;

    private int valeur1; // coefficient de défense
    private int valeur2; // coefficient d'attaque

    private final Preferences prefs = Preferences.userNodeForPackage(ValeursAppr.class);

    /** Charge les valeurs sauvegardées, ou utilise 1 par défaut. */
    public ValeursAppr() {
        valeur1 = prefs.getInt("valeur1", 1);
        valeur2 = prefs.getInt("valeur2", 1);
    }

    protected int getValeur1() {
        return valeur1;
    }

    protected int getValeur2() {
        return valeur2;
    }

    /**
     * Met à jour les coefficients et les sauvegarde.
     * Les valeurs sont bornées entre 1 et 20 pour éviter les déséquilibres extrêmes.
     */
    protected void update(int delta1, int delta2) {
        valeur1 = Math.max(MIN, Math.min(valeur1 + delta1, MAX));
        valeur2 = Math.max(MIN, Math.min(valeur2 + delta2, MAX));

        prefs.putInt("valeur1", valeur1);
        prefs.putInt("valeur2", valeur2);
    }
}
