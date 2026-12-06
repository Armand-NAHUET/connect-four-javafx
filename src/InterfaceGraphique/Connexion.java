package InterfaceGraphique;

import Jeu.Joueur;
import Jeu.PartieReseau;
import Jeu.Plateau;
import reseau.IAppli;
import reseau.Reseau;

/**
 * Partage d'informations entre les deux joueurs en réseau.
 * Issue de « JeuReseauSimple », adaptée à notre contexte.
 *
 * @author hueta
 */
public class Connexion implements IAppli {

    private FenetreConnexion fenetre;
    private Reseau reseau;

    private boolean estClient;

    private Joueur joueurLocal;
    private Joueur joueurDistant;

    // Accédé depuis le thread d'envoi et le thread JavaFX
    private volatile boolean ackRecu;

    private PartieReseau partieReseau;

    private Plateau dernierPlateau;
    private int dernierEntier;

    public Plateau getDernierPlateau() {
        return dernierPlateau;
    }

    public int getDernierEntier() {
        return dernierEntier;
    }

    public void setFenetre(FenetreConnexion fenetre) {
        this.fenetre = fenetre;
    }

    @Override
    public void setReseau(Reseau reseau) {
        this.reseau = reseau;
        reseau.setAppli(this);
    }

    protected void setPseudo(String pseudo) {
        this.joueurLocal = new Joueur(pseudo);
        if (fenetre != null) {
            fenetre.setPseudo(pseudo);
        }
    }

    protected void lancerServeur() {
        estClient = false;
        ackRecu = false;

        if (fenetre != null) {
            fenetre.setMess("Serveur lancé. Attente de connexion...");
        }

        if (reseau.startServeur() && fenetre != null) {
            fenetre.setIP(reseau.getIP());
        }
    }

    protected void connexion(String ip, String pseudo) {
        estClient = true;
        ackRecu = false;

        setPseudo(pseudo);

        if (fenetre != null) {
            fenetre.setMess("Connexion au serveur...");
        }

        // On n'envoie le joueur que si la connexion a réussi (sinon la boucle d'envoi ne s'arrêterait jamais)
        if (reseau.connexion(ip)) {
            envoyerJoueurEnBoucle();
        }
    }

    /** Envoie le joueur local toutes les 500 ms jusqu'à acquittement par l'adversaire. */
    private void envoyerJoueurEnBoucle() {
        Thread thread = new Thread(() -> {
            while (!ackRecu) {
                reseau.emettreJoueur(joueurLocal);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    public void envoyerPlateau(Plateau plateau) {
        reseau.emettrePlateau(plateau);
    }

    /** Envoi d'un entier, utilisé pour transmettre la colonne jouée. */
    public void envoyerEntier(int i) {
        reseau.emettreEntier(i);
    }

    /** Envoi d'une chaîne de caractères. */
    public void emettre(String msg) {
        reseau.emettre(msg);
    }

    @Override
    public void reception(Object obj) {

        // Colonne jouée par le client
        if (obj instanceof Integer i) {
            dernierEntier = i;
            if (partieReseau != null) {
                partieReseau.traiterEntierRecu();
            }
            return;
        }

        if (!(obj instanceof String msg)) {
            return;
        }

        if (msg.startsWith("COULEUR_CLIENT:")) {
            int couleurClient = Integer.parseInt(msg.substring("COULEUR_CLIENT:".length()));
            if (partieReseau != null) {
                partieReseau.getJoueurs()[0].setCouleur(couleurClient);
            }
        } else if (msg.startsWith("COULEUR_SERVEUR:")) {
            int couleurServeur = Integer.parseInt(msg.substring("COULEUR_SERVEUR:".length()));
            if (partieReseau != null) {
                partieReseau.getJoueurs()[1].setCouleur(couleurServeur);
            }
        } else if (msg.startsWith("JOUEUR_COURANT:")) {
            if (partieReseau != null) {
                partieReseau.setJoueurCourantParRole(msg.substring("JOUEUR_COURANT:".length()));
            }
        } else if (msg.startsWith("FIN")) {
            if (partieReseau != null) {
                partieReseau.afficherFin(msg);
            }
        } else {
            switch (msg) {
                case "ACK_JOUEUR" -> ackRecu = true;
                case "REJOUER" -> {
                    if (partieReseau != null) {
                        partieReseau.adversaireVeutRejouer();
                    }
                }
                case "QUITTER" -> {
                    if (partieReseau != null) {
                        partieReseau.adversaireQuitte();
                    }
                }
                default -> { /* message inconnu ou refus de connexion : ignoré */ }
            }
        }
    }

    @Override
    public void receptionJoueur(Joueur joueur) {
        // Les envois répétés du même joueur ne doivent pas remplacer celui d'une partie déjà lancée
        if (partieReseau == null) {
            joueurDistant = joueur;
            if (fenetre != null) {
                fenetre.setNom(joueur.getNom());
            }
        }

        reseau.emettre("ACK_JOUEUR");
        ackRecu = true;

        verifierLancementPartie();
    }

    @Override
    public void receptionPlateau(Plateau plateau) {
        dernierPlateau = plateau;
        if (partieReseau != null) {
            partieReseau.traiterPlateauRecu();
        }
    }

    /** Lance la partie dès que les deux joueurs se connaissent. */
    private void verifierLancementPartie() {
        if (joueurLocal == null || joueurDistant == null || partieReseau != null) {
            return;
        }

        // jClient = toujours le client physique, jServeur = toujours le serveur physique
        if (estClient) {
            partieReseau = new PartieReseau(joueurLocal, joueurDistant, true, this);
        } else {
            partieReseau = new PartieReseau(joueurDistant, joueurLocal, false, this);
        }

        partieReseau.initialiserPartie();

        if (fenetre != null) {
            fenetre.fermer();
        }

        FenetreJeuReseau.ouvrir(partieReseau);
    }

    @Override
    public void signaler(int code) {
        switch (code) {
            case 1 -> erreurConnexion("Impossible de lancer le serveur (port déjà utilisé ?)");
            case 2 -> erreurConnexion("Connexion impossible : vérifiez l'adresse IP du serveur");
            case 3 -> {
                if (partieReseau != null) {
                    partieReseau.adversaireQuitte();
                }
            }
            default -> { }
        }
    }

    /** Affiche l'erreur dans la fenêtre de connexion et la déverrouille pour une nouvelle tentative. */
    private void erreurConnexion(String message) {
        System.out.println(message);
        if (fenetre != null) {
            fenetre.setMess(message);
            fenetre.deverrouillerUI();
        }
    }

    @Override
    public Object getRefusConnexion() {
        return "Connexion refusée : serveur occupé";
    }

    @Override
    public void connexionAcceptee() {
        envoyerJoueurEnBoucle();
    }

    public void setPartieReseau(PartieReseau partie) {
        this.partieReseau = partie;
    }

    /** Ferme la connexion réseau et réinitialise l'état. */
    public void fermerConnexion() {
        if (reseau != null) {
            reseau.terminer();
        }

        joueurLocal = null;
        joueurDistant = null;
        partieReseau = null;
        ackRecu = true; // arrête la boucle d'envoi du joueur
        estClient = false;
    }
}
