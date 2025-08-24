package modele;

public class EmployeDTO {
    private int codeemp;
    private String nom;
    private String prenom;
    private String poste;

    public EmployeDTO(int codeemp, String nom, String prenom, String poste) {
        this.codeemp = codeemp;
        this.nom = nom;
        this.prenom = prenom;
        this.poste = poste;
    }

    public int getCodeemp() {
        return codeemp;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getPoste() {
        return poste;
    }
}
