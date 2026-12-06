package InterfaceGraphique;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import Jeu.Joueur;

/**
 * Fenêtre de connexion pour le jeu en réseau.
 *
 * @author hueta
 */
public class FenetreConnexion {

    private final Stage stage;
    private final Connexion connexion;
    private final Joueur jlocal;

    private GridPane gpcnx;
    private TextField tfnom;
    private Button bserv;
    private Label iploc;
    private Button bcnx;
    private TextField tfipdist;
    private Label lnom;
    private Label lmess;

    public FenetreConnexion(Connexion connexion, Joueur jLocal) {
        this.connexion = connexion;
        this.jlocal = jLocal;
        this.connexion.setFenetre(this);

        stage = new Stage();
        creerFenetre();
    }

    public static void ouvrir(Connexion connexion, Joueur j) {
        FenetreConnexion fen = new FenetreConnexion(connexion, j);
        fen.setPseudo(j.getNom());
    }

    private void creerFenetre() {

        stage.setTitle("Fenêtre de connexion");
        // Fermeture de la fenêtre : on libère le réseau et on revient au menu
        stage.setOnCloseRequest(e -> {
            connexion.fermerConnexion();
            MenuPrincipal.ouvrir(jlocal);
        });

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        stage.setScene(new Scene(root));

        gpcnx = new GridPane();
        gpcnx.setVgap(10);
        gpcnx.setHgap(20);
        gpcnx.setPadding(new Insets(10));

        // Pseudo
        gpcnx.add(new Label("Pseudo"), 0, 0);
        tfnom = new TextField();
        tfnom.setPrefWidth(130);
        tfnom.setEditable(false);
        gpcnx.add(tfnom, 1, 0);

        // Mode serveur
        bserv = new Button("Mode serveur");
        bserv.setPrefWidth(120);
        bserv.setOnAction(e -> lancerServeur());
        gpcnx.add(bserv, 2, 0);

        gpcnx.add(new Label("IP locale"), 3, 0);
        iploc = new Label("-");
        gpcnx.add(iploc, 4, 0);

        // Mode client
        bcnx = new Button("Connexion");
        bcnx.setPrefWidth(120);
        bcnx.setOnAction(e -> lancerClient());
        gpcnx.add(bcnx, 2, 1);

        gpcnx.add(new Label("IP serveur distant"), 3, 1);
        tfipdist = new TextField();
        tfipdist.setPrefWidth(120);
        gpcnx.add(tfipdist, 4, 1);

        // Adversaire (renseigné à la connexion)
        gpcnx.add(new Label("Adversaire"), 0, 2);
        lnom = new Label("-");
        gpcnx.add(lnom, 1, 2);

        // Messages
        lmess = new Label();
        lmess.setPrefWidth(600);
        lmess.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        root.getChildren().addAll(gpcnx, lmess);

        stage.show();
    }

    // Actions
    private void lancerServeur() {
        lmess.setText("");
        String ps = tfnom.getText();

        if (ps == null || ps.isBlank()) {
            setMess("Définissez votre pseudo");
            return;
        }
        if (interdit(ps)) {
            setMess("Caractères autorisés : A-Z a-z 0-9 _");
            return;
        }

        verrouillerUI();
        connexion.setPseudo(ps);
        connexion.lancerServeur();
    }

    private void lancerClient() {
        lmess.setText("");

        String ps = tfnom.getText();
        String ip = tfipdist.getText();

        if (ps == null || ps.isBlank()) {
            setMess("Définissez votre pseudo");
            return;
        }
        if (ip == null || ip.isBlank()) {
            setMess("Indiquez l'adresse IP du serveur");
            return;
        }

        verrouillerUI();
        connexion.connexion(ip.trim(), ps);
    }

    private void verrouillerUI() {
        bserv.setDisable(true);
        bcnx.setDisable(true);
        tfipdist.setDisable(true);
    }

    /** Permet une nouvelle tentative après une erreur de connexion. */
    protected void deverrouillerUI() {
        Platform.runLater(() -> {
            bserv.setDisable(false);
            bcnx.setDisable(false);
            tfipdist.setDisable(false);
        });
    }

    // Appels de Connexion

    protected void setIP(String ip) {
        Platform.runLater(() -> iploc.setText(ip));
    }

    protected void setMess(String mess) {
        Platform.runLater(() -> lmess.setText(mess));
    }

    protected void setNom(String pseudo) {
        Platform.runLater(() -> lnom.setText(pseudo));
    }

    protected void setPseudo(String pseudo) {
        Platform.runLater(() -> tfnom.setText(pseudo));
    }

    public void fermer() {
        Platform.runLater(stage::close);
    }

    // Vérification du pseudo (redondante avec la fenêtre de lancement)
    private boolean interdit(String txt) {
        for (char c : txt.toCharArray()) {
            boolean autorise = (c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9')
                    || c == '_';
            if (!autorise) {
                return true;
            }
        }
        return false;
    }
}
