package reseau;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Gestionnaire d'une connexion avec un correspondant distant.
 * Classe issue de « JeuReseauSimple », adaptée aux besoins de notre jeu.
 *
 * @author hueta
 */
public class Client {

    private final Reseau reseau;
    private final Socket socket;

    // Flux d'émission d'objets
    private ObjectOutputStream sortie;

    public Client(Reseau reseau, Socket socket) {
        this.reseau = reseau;
        this.socket = socket;

        try {
            sortie = new ObjectOutputStream(socket.getOutputStream());
            sortie.flush();

            Thread threadReception = new Thread(new Recepteur(this, socket));
            threadReception.setDaemon(true);
            threadReception.start();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /** Envoi d'un objet au correspondant. */
    public synchronized void emettre(Object obj) {
        try {
            sortie.writeObject(obj);
            sortie.flush();
            // Reset pour éviter la mise en cache des objets déjà envoyés
            sortie.reset();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Réception d'un objet transmis par le correspondant. */
    public void reception(Object obj) {
        reseau.reception(obj);
    }

    public void terminer() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /** Signale la perte de connexion (ignorée si ce client n'est plus le correspondant actif). */
    public void deconnexion() {
        reseau.deconnexion(this);
    }
}
