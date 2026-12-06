package reseau;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.net.SocketException;

/**
 * Récepteur d'un client : gère la réception des objets entrants.
 * Classe issue de « JeuReseauSimple », adaptée aux besoins de notre jeu.
 *
 * @author hueta
 */
public class Recepteur implements Runnable {

    private final Client client;
    private final Socket socket;

    public Recepteur(Client client, Socket socket) {
        this.client = client;
        this.socket = socket;
    }

    /**
     * Transmet les objets entrants au client jusqu'à la rupture de la connexion.
     */
    @Override
    public void run() {
        try {
            // ObjectInputStream créé après l'ObjectOutputStream de l'émetteur
            ObjectInputStream entree = new ObjectInputStream(socket.getInputStream());

            while (true) {
                Object obj = entree.readObject();
                if (obj != null) {
                    client.reception(obj);
                }
            }

        } catch (EOFException | SocketException ex) {
            // Déconnexion normale (fermeture par l'un des deux côtés)
        } catch (IOException | ClassNotFoundException ex) {
            ex.printStackTrace();
        }
        client.deconnexion();
    }
}
