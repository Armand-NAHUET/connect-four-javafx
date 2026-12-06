package reseau;

/*
 *
 * @author hueta
 */

import Jeu.Joueur;
import Jeu.Plateau;

/**
 * Interface que doit implémenter une application
 * pour que le réseau lui transfère des informations.
 *
 * @author olivier
 */
public interface IAppli {

    /**
     * Affectation du réseau.
     *
     * @param reseau le réseau
     */
    void setReseau(Reseau reseau);

    /**
     * Signalement d'une anomalie réseau.
     *
     * @param code code du signalement :
     * 1 = lancement serveur impossible
     * 2 = erreur sur demande de connexion
     * 3 = déconnexion
     */
    void signaler(int code);

    /**
     * Message transmis en cas de refus de connexion
     * (nombre maximal de clients atteint).
     *
     * @return le message de refus
     */
    Object getRefusConnexion();

    /**
     * Indique à l'application qu'un nouveau client a été accepté.
     */
    void connexionAcceptee();

    /**
     * Réception générique d'un objet réseau.
     *
     * @param obj objet reçu
     */
    void reception(Object obj);

    /**
     * Réception d'un joueur.
     *
     * @param joueur joueur reçu
     */
    void receptionJoueur(Joueur joueur);

    /**
     * Réception d'un plateau.
     *
     * @param plateau plateau reçu
     */
    void receptionPlateau(Plateau plateau);
}

