package modele;

import javafx.beans.property.SimpleStringProperty;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "lieu")
public class Lieu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int codelieu;
    private String designation;
    private String province;

    public Lieu() {
    }

    public Lieu(String designation, String province) {
        this.designation = designation;
        this.province = province;
    }

    public int getCodelieu() {
        return codelieu;
    }

    public void setCodelieu(int codelieu) {
        this.codelieu = codelieu;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public SimpleStringProperty designationProperty() {
        return new SimpleStringProperty(designation);
    }

    @Override
    public String toString() {
        return designation; // Pour l'affichage dans la ComboBox
    }
}
