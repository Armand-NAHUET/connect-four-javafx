package Jeu;

/**
 * Joueur humain.
 * Le nom réservé aux ordinateurs est refusé.
 *
 * @author hueta
 */
public class Humain extends Joueur {

    public Humain(String nom, int couleur) {
        super(verifierNom(nom), couleur);
    }

    public Humain(String nom) {
        super(verifierNom(nom));
    }

    /** @throws IllegalArgumentException si le nom est vide ou réservé */
    private static String verifierNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du joueur ne peut pas être vide.");
        }
        if (NOM_ORDINATEUR.equalsIgnoreCase(nom)) {
            throw new IllegalArgumentException("Le nom \"" + nom + "\" est réservé à l'ordinateur.");
        }
        return nom;
    }
}
