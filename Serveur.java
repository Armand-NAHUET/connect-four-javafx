package reseau;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Écoute des connexions entrantes.
 *
 * @author olivier
 */
public class Serveur implements Runnable {

    // Gestionnaire des communications
    private final Reseau reseau;
    // Socket de réception des connexions distantes
    private final ServerSocket socketServeur;

    /**
     * @param reseau le gestionnaire du réseau
     * @param socketServeur le ServerSocket sur lequel écouter
     */
    public Serveur(Reseau reseau, ServerSocket socketServeur) {
        this.reseau = reseau;
        this.socketServeur = socketServeur;
    }

    @Override
    public void run() {
        try {
            while (!socketServeur.isClosed()) {
                // Attente de la connexion d'un client
                Socket socket = socketServeur.accept();
                reseau.accepteClient(new Client(reseau, socket));
            }
        } catch (IOException e) {
            // Une fermeture volontaire du ServerSocket (Reseau.terminer) est normale
            if (!socketServeur.isClosed()) {
                e.printStackTrace();
            }
        }
    }
}
