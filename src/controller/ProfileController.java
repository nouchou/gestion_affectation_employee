package controller;

import dao.UtilisateurDao;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import modele.Utilisateur;
import util.SessionUtil;

public class ProfileController {

    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private Button btnUpdate;

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private Utilisateur utilisateurConnecte;

    @FXML
    public void initialize() {
        // Récupérer l'utilisateur connecté à partir de la session
        utilisateurConnecte = SessionUtil.getUtilisateurConnecte();

        if (utilisateurConnecte != null) {
            // Initialiser les champs avec les informations de l'utilisateur
            txtUsername.setText(utilisateurConnecte.getUsername());
            txtEmail.setText(utilisateurConnecte.getEmail());
            txtNom.setText(utilisateurConnecte.getNom());
            txtPrenom.setText(utilisateurConnecte.getPrenom());
        } else {
            // Gérer le cas où aucun utilisateur n'est connecté
            showAlert("Aucun utilisateur n'est connecté.");
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        // Récupérer les valeurs des champs
        String email = txtEmail.getText().trim();
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();

        // Mettre à jour les informations de l'utilisateur
        utilisateurConnecte.setEmail(email);
        utilisateurConnecte.setNom(nom);
        utilisateurConnecte.setPrenom(prenom);

        try {
            // Mettre à jour l'utilisateur dans la base de données
            utilisateurDao.modifier(utilisateurConnecte);

            // Afficher un message de succès
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Profil mis à jour");
            alert.setHeaderText(null);
            alert.setContentText("Votre profil a été mis à jour avec succès.");
            alert.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur lors de la mise à jour du profil. Veuillez réessayer.");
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
