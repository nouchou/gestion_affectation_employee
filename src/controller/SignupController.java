package controller;

import dao.UtilisateurDao;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modele.Utilisateur;
import util.SecurityUtil;

import java.io.IOException;

public class SignupController {

    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtConfirmPassword;
    @FXML private Button btnSignup;
    @FXML private Button btnLogin;

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    @FXML
    public void initialize() {
        // Code d'initialisation si nécessaire
    }

    @FXML
    private void handleSignup(ActionEvent event) {
        // Récupérer les valeurs des champs
        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String password = txtPassword.getText();
        String confirmPassword = txtConfirmPassword.getText();

        // Vérifier que tous les champs sont remplis
        if (username.isEmpty() || email.isEmpty() || nom.isEmpty()
                || prenom.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showAlert("Veuillez remplir tous les champs.");
            return;
        }

        // Vérifier que le mot de passe et la confirmation correspondent
        if (!password.equals(confirmPassword)) {
            showAlert("Les mots de passe ne correspondent pas.");
            return;
        }

        // Vérifier la validité de l'email
        if (!SecurityUtil.isValidEmail(email)) {
            showAlert("Veuillez entrer une adresse email valide.");
            return;
        }

        // Vérifier la complexité du mot de passe
        if (!SecurityUtil.isValidPassword(password)) {
            showAlert("Le mot de passe doit contenir au moins 8 caractères, "
                    + "incluant lettres, chiffres et caractères spéciaux.");
            return;
        }

        // Vérifier si le nom d'utilisateur existe déjà
        if (utilisateurDao.trouverParUsername(username) != null) {
            showAlert("Ce nom d'utilisateur est déjà utilisé.");
            return;
        }

        // Vérifier si l'email existe déjà
        if (utilisateurDao.trouverParEmail(email) != null) {
            showAlert("Cette adresse email est déjà utilisée.");
            return;
        }

        // Créer un nouvel utilisateur
        String hashedPassword = SecurityUtil.hashPassword(password);
        Utilisateur utilisateur = new Utilisateur(username, hashedPassword, email, nom, prenom);

        try {
            // Enregistrer l'utilisateur
            utilisateurDao.creer(utilisateur);

            // Montrer une alerte de succès
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Inscription réussie");
            alert.setHeaderText(null);
            alert.setContentText("Votre compte a été créé avec succès. Vous pouvez maintenant vous connecter.");
            alert.showAndWait();

            // Rediriger vers la page de connexion
            handleLogin(event);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur lors de la création du compte. Veuillez réessayer.");
        }
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/LoginView.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Connexion");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur lors du chargement de la page de connexion.");
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}