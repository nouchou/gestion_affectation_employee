package modele;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "affecter")
public class Affecter {

    @EmbeddedId
    private AffecterId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codeemp", insertable = false, updatable = false)
    private Employe employe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codelieu", insertable = false, updatable = false)
    private Lieu lieu;

    private Date date;

    public Affecter() {
    }

    public Affecter(Employe employe, Lieu lieu, Date date) {
        this.employe = employe;
        this.lieu = lieu;
        this.date = date;
        this.id = new AffecterId(employe.getCodeemp(), lieu.getCodelieu());
    }

    public AffecterId getId() {
        return id;
    }

    public void setId(AffecterId id) {
        this.id = id;
    }

    public Employe getEmploye() {
        return employe;
    }

    public void setEmploye(Employe employe) {
        this.employe = employe;
    }

    public Lieu getLieu() {
        return lieu;
    }

    public void setLieu(Lieu lieu) {
        this.lieu = lieu;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public ObjectProperty<Date> dateProperty() {
        return new SimpleObjectProperty<>(date);
    }


    public String getEmployeNom() {
        return employe.getNom() + " " + employe.getPrenom();
    }

    public String getLieuDesignation() {
        return lieu.getDesignation();
    }
}
