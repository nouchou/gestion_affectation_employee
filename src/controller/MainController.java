package controller;

import dao.AffecterDao;
import dao.EmployeDao;
import dao.LieuDao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import modele.Affecter;
import modele.Employe;
import modele.EmployeDTO;
import modele.Lieu;

import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class MainController {

    @FXML private TextField txtCodeEmp;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtPoste;
    @FXML private TextField txtRecherche;
    @FXML private TableView<EmployeDTO> tableEmploye;
    @FXML private TableColumn<EmployeDTO, Integer> colCodeEmp;
    @FXML private TableColumn<EmployeDTO, String> colNom;
    @FXML private TableColumn<EmployeDTO, String> colPrenom;
    @FXML private TableColumn<EmployeDTO, String> colPoste;

    @FXML private TextField txtCodeLieu;
    @FXML private TextField txtDesignation;
    @FXML private TextField txtProvince;
    @FXML private TableView<Lieu> tableLieu;
    @FXML private TableColumn<Lieu, Integer> colCodeLieu;
    @FXML private TableColumn<Lieu, String> colDesignation;
    @FXML private TableColumn<Lieu, String> colProvince;

    @FXML private ComboBox<Employe> cboEmploye;
    @FXML private ComboBox<Lieu> cboLieu;
    @FXML private DatePicker dpDate;
    @FXML private TableView<Affecter> tableAffectation;
    @FXML private TableColumn<Affecter, String> colAffEmploye;
    @FXML private TableColumn<Affecter, String> colAffLieu;
    @FXML private TableColumn<Affecter, Date> colAffDate;

    private final EmployeDao employeDao = new EmployeDao();
    private final LieuDao lieuDao = new LieuDao();
    private final AffecterDao affecterDao = new AffecterDao();
    private ObservableList<EmployeDTO> employeList = FXCollections.observableArrayList();
    private ObservableList<Lieu> lieuList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configuration des colonnes de la TableView pour les employés
        colCodeEmp.setCellValueFactory(new PropertyValueFactory<>("codeemp"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colPoste.setCellValueFactory(new PropertyValueFactory<>("poste"));

        // Configuration des colonnes de la TableView pour les lieux
        colCodeLieu.setCellValueFactory(new PropertyValueFactory<>("codelieu"));
        colDesignation.setCellValueFactory(new PropertyValueFactory<>("designation"));
        colProvince.setCellValueFactory(new PropertyValueFactory<>("province"));

        // Configuration des colonnes de la TableView pour les affectations
        colAffEmploye.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmploye().getNom() + " " + cellData.getValue().getEmploye().getPrenom()));
        colAffLieu.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLieu().getDesignation()));
        colAffDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        // Charger les employés et lieux dans les ComboBox
        List<Employe> employes = employeDao.listerTousEmployes();
        cboEmploye.setItems(FXCollections.observableArrayList(employes));
        cboLieu.setItems(FXCollections.observableArrayList(lieuDao.listerTous()));

        // Personnaliser l'affichage des ComboBox
        cboEmploye.setCellFactory(param -> new ListCell<Employe>() {
            @Override
            protected void updateItem(Employe item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom() + " " + item.getPrenom());
            }
        });

        cboEmploye.setButtonCell(new ListCell<Employe>() {
            @Override
            protected void updateItem(Employe item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom() + " " + item.getPrenom());
            }
        });

        cboLieu.setCellFactory(param -> new ListCell<Lieu>() {
            @Override
            protected void updateItem(Lieu item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getDesignation());
            }
        });

        cboLieu.setButtonCell(new ListCell<Lieu>() {
            @Override
            protected void updateItem(Lieu item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getDesignation());
            }
        });
        // Ajout d'écouteurs pour les sélections dans les tableaux
        tableEmploye.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                // Remplir les champs avec les informations de l'employé sélectionné
                txtCodeEmp.setText(String.valueOf(newSelection.getCodeemp()));
                txtNom.setText(newSelection.getNom());
                txtPrenom.setText(newSelection.getPrenom());
                txtPoste.setText(newSelection.getPoste());
            }
        });

        tableLieu.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                // Remplir les champs avec les informations du lieu sélectionné
                txtCodeLieu.setText(String.valueOf(newSelection.getCodelieu()));
                txtDesignation.setText(newSelection.getDesignation());
                txtProvince.setText(newSelection.getProvince());
            }
        });

        // Charger initialement les affectations
        loadAffectations();
        loadEmployes();
        loadLieux();
    }

    // Méthodes de gestion des affectation
    private void loadAffectations() {
        List<Affecter> affectations = affecterDao.listerTous();
        tableAffectation.setItems(FXCollections.observableArrayList(affectations));
    }

    @FXML
    private void handleSaveAffectation() {
        Employe employe = cboEmploye.getSelectionModel().getSelectedItem();
        Lieu lieu = cboLieu.getSelectionModel().getSelectedItem();

        if (dpDate.getValue() == null) {
            showAlert("Veuillez sélectionner une date.");
            return;
        }

        Date date = Date.from(dpDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());

        if (employe != null && lieu != null) {
            Affecter affectation = new Affecter(employe, lieu, date);
            affecterDao.creer(affectation);
            loadAffectations();
            // Effacer les sélections après sauvegarde
            cboEmploye.getSelectionModel().clearSelection();
            cboLieu.getSelectionModel().clearSelection();
            dpDate.setValue(null);
        } else {
            showAlert("Veuillez sélectionner un employé et un lieu.");
        }
    }

    @FXML
    private void handleDeleteAffectation() {
        Affecter selectedAffectation = tableAffectation.getSelectionModel().getSelectedItem();
        if (selectedAffectation != null) {
            // Confirmation avant suppression
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Confirmation de suppression");
            confirmAlert.setHeaderText(null);
            confirmAlert.setContentText("Êtes-vous sûr de vouloir supprimer cette affectation ?");

            if (confirmAlert.showAndWait().get() == ButtonType.OK) {
                affecterDao.supprimer(selectedAffectation);
                loadAffectations();
            }
        } else {
            showAlert("Veuillez sélectionner une affectation à supprimer.");
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Methods for tab Employés
    @FXML
    private void handleSaveEmploye() {
        if (txtNom.getText().trim().isEmpty() || txtPrenom.getText().trim().isEmpty() || txtPoste.getText().trim().isEmpty()) {
            showAlert("Tous les champs sont requis pour créer un employé.");
            return;
        }

        Employe employe = new Employe(txtNom.getText(), txtPrenom.getText(), txtPoste.getText());
        employeDao.creer(employe);
        loadEmployes();
        clearEmployeFields();
    }

    @FXML
    private void handleUpdateEmploye() {
        // Vérifier si le champ de code est vide
        if (txtCodeEmp.getText().trim().isEmpty()) {
            showAlert("Veuillez sélectionner un employé avant de le modifier.");
            return;
        }

        if (txtNom.getText().trim().isEmpty() || txtPrenom.getText().trim().isEmpty() || txtPoste.getText().trim().isEmpty()) {
            showAlert("Tous les champs sont requis pour modifier un employé.");
            return;
        }

        // Essayer de convertir le code en entier
        try {
            int code = Integer.parseInt(txtCodeEmp.getText().trim());
            Employe employe = employeDao.lire(code);
            if (employe != null) {
                employe.setNom(txtNom.getText());
                employe.setPrenom(txtPrenom.getText());
                employe.setPoste(txtPoste.getText());
                employeDao.modifier(employe);
                loadEmployes();
                clearEmployeFields();
            } else {
                showAlert("Employé non trouvé.");
            }
        } catch (NumberFormatException e) {
            showAlert("Le code employé doit être un nombre valide.");
        }
    }

    @FXML
    private void handleDeleteEmploye() {
        // Vérifier si le champ de code est vide
        if (txtCodeEmp.getText().trim().isEmpty()) {
            showAlert("Veuillez sélectionner un employé avant de le supprimer.");
            return;
        }

        // Demander confirmation avant suppression
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation de suppression");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Êtes-vous sûr de vouloir supprimer cet employé ?");

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            // Essayer de convertir le code en entier
            try {
                int code = Integer.parseInt(txtCodeEmp.getText().trim());
                Employe employe = employeDao.lire(code);
                if (employe != null) {
                    try {
                        employeDao.supprimer(employe);
                        loadEmployes();
                        clearEmployeFields();
                        showAlert("Employé supprimé avec succès.");
                    } catch (Exception e) {
                        // Si erreur lors de la suppression
                        showAlert("Impossible de supprimer cet employé : il est peut-être utilisé dans des affectations.");
                        e.printStackTrace();
                    }
                } else {
                    showAlert("Employé non trouvé.");
                }
            } catch (NumberFormatException e) {
                showAlert("Le code employé doit être un nombre valide.");
            }
        }
    }

    @FXML
    private void handleSearchEmploye() {
        String recherche = txtRecherche.getText().trim();
        if (recherche.isEmpty()) {
            loadEmployes(); // Charger tous les employés si recherche vide
            return;
        }

        List<EmployeDTO> employes = employeDao.rechercherParCodeOuNom(recherche);
        employeList.clear();
        employeList.addAll(employes);
        tableEmploye.setItems(employeList);
    }

    @FXML
    private void handleSelectEmploye() {
        EmployeDTO selectedEmploye = tableEmploye.getSelectionModel().getSelectedItem();
        if (selectedEmploye != null) {
            txtCodeEmp.setText(String.valueOf(selectedEmploye.getCodeemp()));
            txtNom.setText(selectedEmploye.getNom());
            txtPrenom.setText(selectedEmploye.getPrenom());
            txtPoste.setText(selectedEmploye.getPoste());
        }
    }

    private void loadEmployes() {
        List<EmployeDTO> employes = employeDao.listerTous();
        employeList.clear();
        employeList.addAll(employes);
        tableEmploye.setItems(employeList);

        // Mettre à jour aussi le combobox des employés
        List<Employe> employesComplets = employeDao.listerTousEmployes();
        cboEmploye.setItems(FXCollections.observableArrayList(employesComplets));
    }

    private void clearEmployeFields() {
        txtCodeEmp.clear();
        txtNom.clear();
        txtPrenom.clear();
        txtPoste.clear();
    }

    // Methods for tab Lieu
    @FXML
    private void handleSaveLieu() {
        if (txtDesignation.getText().trim().isEmpty() || txtProvince.getText().trim().isEmpty()) {
            showAlert("La désignation et la province sont requises pour créer un lieu.");
            return;
        }

        Lieu lieu = new Lieu(txtDesignation.getText(), txtProvince.getText());
        lieuDao.creer(lieu);
        loadLieux();
        clearLieuFields();
    }

    @FXML
    private void handleUpdateLieu() {
        if (txtCodeLieu.getText().trim().isEmpty()) {
            showAlert("Veuillez sélectionner un lieu avant de le modifier.");
            return;
        }

        if (txtDesignation.getText().trim().isEmpty() || txtProvince.getText().trim().isEmpty()) {
            showAlert("La désignation et la province sont requises pour modifier un lieu.");
            return;
        }

        try {
            int code = Integer.parseInt(txtCodeLieu.getText().trim());
            Lieu lieu = lieuDao.lire(code);
            if (lieu != null) {
                lieu.setDesignation(txtDesignation.getText());
                lieu.setProvince(txtProvince.getText());
                lieuDao.modifier(lieu);
                loadLieux();
                clearLieuFields();
            } else {
                showAlert("Lieu non trouvé.");
            }
        } catch (NumberFormatException e) {
            showAlert("Le code lieu doit être un nombre valide.");
        }
    }

    @FXML
    private void handleDeleteLieu() {
        if (txtCodeLieu.getText().trim().isEmpty()) {
            showAlert("Veuillez sélectionner un lieu avant de le supprimer.");
            return;
        }

        // Demander confirmation avant suppression
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation de suppression");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Êtes-vous sûr de vouloir supprimer ce lieu ?");

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            try {
                int code = Integer.parseInt(txtCodeLieu.getText().trim());
                Lieu lieu = lieuDao.lire(code);
                if (lieu != null) {
                    try {
                        lieuDao.supprimer(lieu);
                        loadLieux();
                        clearLieuFields();
                    } catch (Exception e) {
                        showAlert("Impossible de supprimer ce lieu : il est peut-être utilisé dans des affectations.");
                        e.printStackTrace();
                    }
                } else {
                    showAlert("Lieu non trouvé.");
                }
            } catch (NumberFormatException e) {
                showAlert("Le code lieu doit être un nombre valide.");
            }
        }
    }

    @FXML
    private void handleSelectLieu() {
        Lieu selectedLieu = tableLieu.getSelectionModel().getSelectedItem();
        if (selectedLieu != null) {
            txtCodeLieu.setText(String.valueOf(selectedLieu.getCodelieu()));
            txtDesignation.setText(selectedLieu.getDesignation());
            txtProvince.setText(selectedLieu.getProvince());
        }
    }

    private void loadLieux() {
        List<Lieu> lieux = lieuDao.listerTous();
        lieuList.clear();
        lieuList.addAll(lieux);
        tableLieu.setItems(lieuList);

        // Mettre à jour aussi le combobox des lieux
        cboLieu.setItems(FXCollections.observableArrayList(lieux));
    }

    private void clearLieuFields() {
        txtCodeLieu.clear();
        txtDesignation.clear();
        txtProvince.clear();
    }

}