package Jeu;

import InterfaceGraphique.FenetreFin;
import InterfaceGraphique.FenetreJeu;

/**
 * Déroulement d'une partie locale (humain contre humain ou humain contre IA).
 *
 * @author hueta
 */
public class Partie {

    /** Profondeur de recherche de Minimax pour l'ordinateur. */
    private static final int PROFONDEUR_IA = 5;

    private final Plateau plateau;
    private final Joueur joueur1;
    private final Joueur joueur2;

    private Joueur joueurCourant;
    private FenetreJeu fenetre;

    private boolean partieTerminee = false;

    public Partie(Joueur joueur1, Joueur joueur2) {
        this.joueur1 = joueur1;
        this.joueur2 = joueur2;
        this.plateau = new Plateau();

        // Le joueur rouge (couleur 1) commence toujours
        this.joueurCourant = (joueur1.getCouleur() == 1) ? joueur1 : joueur2;
    }

    public void setFenetre(FenetreJeu fenetre) {
        this.fenetre = fenetre;
    }

    public Plateau getPlateau() {
        return plateau;
    }

    public Joueur getJoueurCourant() {
        return joueurCourant;
    }

    /** Démarre la partie (fait jouer l'IA si elle commence). */
    public void demarrer() {
        fenetre.actualiserTopBar();
        boucleJeu();
    }

    /** Appelé par l'interface graphique lors d'un clic humain. */
    public void jouerColonne(int colonne) {
        // Coup ignoré : partie finie, tour de l'ordinateur ou colonne pleine/invalide
        // (un coup refusé ne doit pas faire perdre son tour au joueur)
        if (partieTerminee || joueurCourant.estOrdinateur()
                || colonne < 0 || colonne >= Plateau.NB_COLONNES
                || plateau.colonnePleine(colonne)) {
            return;
        }
        jouer(colonne);
        boucleJeu();
    }

    /** Fait jouer l'IA tant que c'est son tour. */
    private void boucleJeu() {
        while (!partieTerminee && joueurCourant.estOrdinateur()) {
            Ordinateur ordi = (Ordinateur) joueurCourant;
            jouer(ordi.jouer(plateau, PROFONDEUR_IA, true));
        }
    }

    /** Joue effectivement un coup (humain ou IA). */
    private void jouer(int colonne) {
        plateau.jouer(colonne, joueurCourant.getCouleur());
        fenetre.dessinerPlateau();

        if (verifierFinPartie()) {
            return;
        }

        changerTour();
        fenetre.actualiserTopBar();
    }

    /** Vérifie si la partie est terminée (victoire ou égalité). */
    private boolean verifierFinPartie() {
        // On vérifie le joueur qui vient de jouer
        if (plateau.estGagnant(joueurCourant.getCouleur())) {
            terminer(joueurCourant, "🎉 " + joueurCourant.getNom() + " gagne !");
            return true;
        }
        if (plateau.plateauPlein()) {
            terminer(null, "Match nul !");
            return true;
        }
        return false;
    }

    private void terminer(Joueur gagnant, String message) {
        partieTerminee = true;
        faireApprendreOrdinateurs();
        fenetre.afficherMessage(message);
        new FenetreFin(fenetre.getStage(), this, gagnant).ouvrir();
    }

    /** Permet à l'heuristique des ordinateurs (Expert) d'apprendre du résultat. */
    private void faireApprendreOrdinateurs() {
        for (Joueur joueur : getJoueurs()) {
            if (joueur instanceof Ordinateur ordi) {
                ordi.apprendre(plateau);
            }
        }
    }

    private void changerTour() {
        joueurCourant = (joueurCourant == joueur1) ? joueur2 : joueur1;
    }

    public boolean estTerminee() {
        return partieTerminee;
    }

    /** Renvoie le gagnant, ou null en cas d'égalité ou de partie en cours. */
    public Joueur getGagnant() {
        if (!partieTerminee) {
            return null;
        }
        if (plateau.estGagnant(joueur1.getCouleur())) {
            return joueur1;
        }
        if (plateau.estGagnant(joueur2.getCouleur())) {
            return joueur2;
        }
        return null;
    }

    public Joueur[] getJoueurs() {
        return new Joueur[]{joueur1, joueur2};
    }
}
