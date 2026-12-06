package reseau;

import java.io.IOException;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import javafx.application.Platform;

import Jeu.Joueur;
import Jeu.Plateau;

/**
 * Gestion des communications réseau (mode serveur ou mode client).
 * Classe issue de « JeuReseauSimple », adaptée aux besoins de notre jeu.
 */
public class Reseau {

    /** Délai maximal d'attente lors d'une connexion à un serveur (ms). */
    private static final int DELAI_CONNEXION_MS = 5000;

    private IAppli appli;
    private InetAddress iploc;
    private final int port;

    private ServerSocket socketServeur;
    private Object refus;
    private volatile Client client;

    public Reseau(int port) {
        this.port = port;
        try {
            iploc = InetAddress.getLocalHost();
            for (InetAddress adr : InetAddress.getAllByName(iploc.getHostName())) {
                if (adr.isSiteLocalAddress()) {
                    iploc = adr;
                }
            }
        } catch (UnknownHostException ex) {
            ex.printStackTrace();
            if (iploc == null) {
                iploc = InetAddress.getLoopbackAddress();
            }
        }
    }

    public void setAppli(IAppli appli) {
        this.appli = appli;
        refus = appli.getRefusConnexion();
    }

    public String getIP() {
        return iploc.getHostAddress();
    }

    /** Démarre l'écoute des connexions entrantes. */
    public boolean startServeur() {
        try {
            socketServeur = new ServerSocket(port, 50, iploc);
            Thread threadServeur = new Thread(new Serveur(this, socketServeur));
            threadServeur.setDaemon(true); // ne doit pas empêcher la fermeture de l'application
            threadServeur.start();
            return true;
        } catch (BindException ex) {
            signaler(1);
        } catch (IOException ex) {
            ex.printStackTrace();
            signaler(1);
        }
        return false;
    }

    /** Appelé par le Serveur à chaque nouvelle connexion. Un seul correspondant est accepté. */
    public void accepteClient(Client nouveau) {
        if (client != null) {
            nouveau.emettre(refus);
            nouveau.terminer();
        } else {
            client = nouveau;
            Platform.runLater(() -> appli.connexionAcceptee());
        }
    }

    /**
     * Connexion à un serveur distant.
     *
     * @return true si la connexion est établie
     */
    public boolean connexion(String ip) {
        try {
            Socket socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), DELAI_CONNEXION_MS);
            client = new Client(this, socket);
            return true;
        } catch (IOException ex) {
            ex.printStackTrace();
            signaler(2);
            return false;
        }
    }

    public void emettre(Object obj) {
        if (client != null) {
            client.emettre(obj);
        }
    }

    public void emettrePlateau(Plateau p) {
        emettre(p);
    }

    public void emettreJoueur(Joueur j) {
        emettre(j);
    }

    public void emettreEntier(int i) {
        emettre(i);
    }

    /** Réception d'un objet : traitée sur le thread JavaFX. */
    public void reception(Object obj) {
        Platform.runLater(() -> {
            if (obj instanceof Joueur j) {
                appli.receptionJoueur(j);
            } else if (obj instanceof Plateau p) {
                appli.receptionPlateau(p);
            } else {
                appli.reception(obj);
            }
        });
    }

    /** Ferme la connexion avec le correspondant et l'écoute du serveur. */
    public void terminer() {
        Client ancien = client;
        client = null;
        if (ancien != null) {
            ancien.terminer();
        }

        if (socketServeur != null) {
            try {
                socketServeur.close();
            } catch (IOException ex) {
                System.err.println("Erreur fermeture ServerSocket: " + ex.getMessage());
            }
            socketServeur = null;
        }
    }

    /** Perte de connexion avec un correspondant (sans effet s'il n'est pas le correspondant actif, ex. client refusé). */
    public void deconnexion(Client concerne) {
        if (concerne == client) {
            signaler(3);
        }
    }

    public void signaler(int code) {
        Platform.runLater(() -> appli.signaler(code));
    }
}
