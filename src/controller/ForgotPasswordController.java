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
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modele.Utilisateur;
import util.SecurityUtil;

import java.io.IOException;
import java.util.Date;

public class ForgotPasswordController {

    @FXML private VBox vboxEmail;
    @FXML private VBox vboxReset;
    @FXML private TextField txtEmail;
    @FXML private TextField txtResetCode;
    @FXML private PasswordField txtNewPassword;
    @FXML private PasswordField txtConfirmPassword;
    @FXML private Button btnSendCode;
    @FXML private Button btnResetPassword;
    @FXML private Button btnBackToLogin;

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private String userEmail;

    @FXML
    public void initialize() {
        // Afficher uniquement le formulaire de saisie d'email
        vboxEmail.setVisible(true);
        vboxReset.setVisible(false);
    }

    @FXML
    private void handleSendCode(ActionEvent event) {
        userEmail = txtEmail.getText().trim();

        if (userEmail.isEmpty()) {
            showAlert("Veuillez entrer votre adresse email.");
            return;
        }

        // Vérifier si l'email existe
        Utilisateur utilisateur = utilisateurDao.trouverParEmail(userEmail);
        if (utilisateur == null) {
            showAlert("Aucun compte n'est associé à cette adresse email.");
            return;
        }

        // Générer un code de réinitialisation
        String resetCode = SecurityUtil.generateResetCode();
        Date expireDate = SecurityUtil.generateExpirationDate();

        // Enregistrer le code dans la base de données
        utilisateur.setResetCode(resetCode);
        utilisateur.setResetCodeExpire(expireDate);
        utilisateurDao.modifier(utilisateur);

        // Dans une application réelle, un email serait envoyé ici
        // Pour ce projet, on affiche simplement le code (simulation)
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Code de réinitialisation");
        alert.setHeaderText(null);
        alert.setContentText("Votre code de réinitialisation est: " + resetCode +
                "\n(Dans une application réelle, ce code serait envoyé par email)");
        alert.showAndWait();

        // Afficher le formulaire de réinitialisation
        vboxEmail.setVisible(false);
        vboxReset.setVisible(true);
    }

    @FXML
    private void handleResetPassword(ActionEvent event) {
        String resetCode = txtResetCode.getText().trim();
        String newPassword = txtNewPassword.getText();
        String confirmPassword = txtConfirmPassword.getText();

        if (resetCode.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showAlert("Veuillez remplir tous les champs.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showAlert("Les mots de passe ne correspondent pas.");
            return;
        }

        if (!SecurityUtil.isValidPassword(newPassword)) {
            showAlert("Le mot de passe doit contenir au moins 8 caractères, "
                    + "incluant lettres, chiffres et caractères spéciaux.");
            return;
        }

        // Vérifier le code de réinitialisation
        Utilisateur utilisateur = utilisateurDao.trouverParResetCode(resetCode);
        if (utilisateur == null) {
            showAlert("Code de réinitialisation invalide ou expiré.");
            return;
        }

        // Mettre à jour le mot de passe
        String hashedPassword = SecurityUtil.hashPassword(newPassword);
        utilisateur.setPassword(hashedPassword);
        utilisateur.setResetCode(null);
        utilisateur.setResetCodeExpire(null);
        utilisateurDao.modifier(utilisateur);

        // Afficher un message de succès
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Mot de passe réinitialisé");
        alert.setHeaderText(null);
        alert.setContentText("Votre mot de passe a été réinitialisé avec succès. Vous pouvez maintenant vous connecter.");
        alert.showAndWait();

        // Rediriger vers la page de connexion
        handleBackToLogin(event);
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) {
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