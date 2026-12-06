package Jeu;

import InterfaceGraphique.Connexion;
import InterfaceGraphique.FenetreFinReseau;
import InterfaceGraphique.FenetreJeuReseau;
import InterfaceGraphique.MenuPrincipal;

import java.util.Random;
import javafx.application.Platform;

/**
 * Déroulement d'une partie en réseau.
 * Le serveur est autoritaire : il applique les coups, détecte la fin de partie et
 * diffuse le plateau. Le client se contente d'envoyer la colonne choisie.
 *
 * @author hueta
 */
public class PartieReseau {

    // Messages échangés avec l'adversaire
    private static final String ROLE_CLIENT = "CLIENT";
    private static final String ROLE_SERVEUR = "SERVEUR";
    private static final String MSG_FIN_GAGNE = "FIN_GAGNE:";
    private static final String MSG_FIN_NUL = "FIN_NUL";

    private Plateau plateau;

    private final Joueur jClient;
    private final Joueur jServeur;
    private Joueur joueurCourant;

    private FenetreJeuReseau fenetre;
    private FenetreFinReseau fenetreFin;

    private boolean partieTerminee;
    private final boolean estClient;

    private final Connexion connexion;

    // Évite les clics multiples pendant qu'un coup est en cours de traitement
    private boolean traitementEnCours = false;

    public PartieReseau(Joueur jClient, Joueur jServeur, boolean estClient, Connexion connexion) {
        this.jClient = jClient;
        this.jServeur = jServeur;
        this.estClient = estClient;
        this.connexion = connexion;

        this.plateau = new Plateau();
        this.partieTerminee = false;
    }

    /** Côté serveur : tire les couleurs au sort et informe le client. */
    public void initialiserPartie() {
        plateau = new Plateau();
        partieTerminee = false;
        traitementEnCours = false;

        if (estClient) {
            return; // le client attend les informations du serveur
        }

        if (new Random().nextBoolean()) {
            jServeur.setCouleur(1);
            jClient.setCouleur(2);
            joueurCourant = jServeur;
        } else {
            jServeur.setCouleur(2);
            jClient.setCouleur(1);
            joueurCourant = jClient;
        }

        connexion.emettre("COULEUR_CLIENT:" + jClient.getCouleur());
        connexion.emettre("COULEUR_SERVEUR:" + jServeur.getCouleur());
        connexion.envoyerPlateau(plateau);
        connexion.emettre("JOUEUR_COURANT:" + roleDe(joueurCourant));

        if (fenetre != null) {
            fenetre.dessinerPlateau();
        }
    }

    public void setFenetre(FenetreJeuReseau fen) {
        this.fenetre = fen;
    }

    public Plateau getPlateau() {
        return plateau;
    }

    public Joueur getJoueurCourant() {
        return joueurCourant;
    }

    public Joueur getJoueurLocal() {
        return estClient ? jClient : jServeur;
    }

    public boolean estClient() {
        return estClient;
    }

    public boolean estTerminee() {
        return partieTerminee;
    }

    public Joueur[] getJoueurs() {
        return new Joueur[]{jClient, jServeur};
    }

    public Connexion getConnexion() {
        return connexion;
    }

    public boolean estMonTour() {
        return joueurCourant != null && getJoueurLocal() == joueurCourant;
    }

    /** Appelé par l'interface lors d'un clic du joueur local. */
    public void jouerTour(int colonne) {
        if (partieTerminee || !estMonTour()) {
            return;
        }
        if (traitementEnCours) {
            System.out.println("Traitement en cours, clic ignoré");
            return;
        }

        if (estClient) {
            // Le serveur applique le coup ; on attend sa réponse (JOUEUR_COURANT)
            traitementEnCours = true;
            connexion.envoyerEntier(colonne);
        } else {
            appliquerCoup(colonne);
        }
    }

    /** Côté serveur : colonne reçue du client. */
    public void traiterEntierRecu() {
        if (estClient || partieTerminee) {
            return;
        }
        // Le serveur vérifie lui-même que c'est bien au tour du client
        if (joueurCourant == jClient) {
            appliquerCoup(connexion.getDernierEntier());
        }
    }

    /** Côté serveur : applique un coup, diffuse le plateau et gère fin de partie / changement de tour. */
    private void appliquerCoup(int colonne) {
        if (colonne < 0 || colonne >= Plateau.NB_COLONNES || plateau.colonnePleine(colonne)) {
            return;
        }

        traitementEnCours = true;
        plateau.jouer(colonne, joueurCourant.getCouleur());
        connexion.envoyerPlateau(plateau);

        if (fenetre != null) {
            fenetre.dessinerPlateau();
        }

        if (plateau.estGagnant(joueurCourant.getCouleur())) {
            terminerPartie(MSG_FIN_GAGNE + roleDe(joueurCourant));
        } else if (plateau.plateauPlein()) {
            terminerPartie(MSG_FIN_NUL);
        } else {
            changerTour();
            connexion.emettre("JOUEUR_COURANT:" + roleDe(joueurCourant));
            traitementEnCours = false;
        }
    }

    private void terminerPartie(String message) {
        partieTerminee = true;
        traitementEnCours = false;
        connexion.emettre(message);
        afficherFin(message);
    }

    /** Côté client : plateau reçu du serveur. */
    public void traiterPlateauRecu() {
        Plateau nouveauPlateau = connexion.getDernierPlateau();
        if (nouveauPlateau != null) {
            plateau = nouveauPlateau;
            if (fenetre != null) {
                Platform.runLater(fenetre::dessinerPlateau);
            }
        }
    }

    private void changerTour() {
        joueurCourant = (joueurCourant == jClient) ? jServeur : jClient;
    }

    private String roleDe(Joueur joueur) {
        return (joueur == jClient) ? ROLE_CLIENT : ROLE_SERVEUR;
    }

    private Joueur joueurDuRole(String role) {
        if (ROLE_CLIENT.equals(role)) {
            return jClient;
        }
        if (ROLE_SERVEUR.equals(role)) {
            return jServeur;
        }
        return null;
    }

    public void setJoueurCourant(Joueur j) {
        this.joueurCourant = j;
        if (fenetre != null) {
            fenetre.dessinerPlateau();
        }
    }

    public void setJoueurCourantParRole(String role) {
        Joueur joueur = joueurDuRole(role);
        if (joueur != null) {
            this.joueurCourant = joueur;
        }

        // Le coup précédent est traité : on peut de nouveau jouer
        traitementEnCours = false;

        if (fenetre != null) {
            fenetre.dessinerPlateau();
        }
    }

    public void setCouleurs(int couleurClient, int couleurServeur) {
        jClient.setCouleur(couleurClient);
        jServeur.setCouleur(couleurServeur);
    }

    /** Affiche la fenêtre de fin. Le gagnant est désigné par son rôle (et non son pseudo, qui peut être identique). */
    public void afficherFin(String msg) {
        partieTerminee = true;

        Joueur gagnant = null;
        if (msg.startsWith(MSG_FIN_GAGNE)) {
            gagnant = joueurDuRole(msg.substring(MSG_FIN_GAGNE.length()));
        }

        fenetreFin = new FenetreFinReseau(fenetre.getStage(), this, gagnant, connexion);
        fenetreFin.ouvrir();
    }

    public void adversaireVeutRejouer() {
        if (fenetreFin != null) {
            fenetreFin.afficherAdversaireVeutRejouer();
        }
    }

    /** L'adversaire a quitté ou s'est déconnecté. */
    public void adversaireQuitte() {
        if (fenetreFin != null) {
            fenetreFin.afficherAdversaireQuitte();
            return;
        }

        // Déconnexion en pleine partie : retour au menu
        partieTerminee = true;
        if (fenetre != null) {
            fenetre.getStage().close();
        }
        Joueur local = getJoueurLocal();
        connexion.fermerConnexion();
        MenuPrincipal.ouvrir(local);
    }
}
