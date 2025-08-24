package modele;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AffecterId implements Serializable {

    @Column(name = "codeemp")
    private int codeemp;

    @Column(name = "codelieu")
    private int codelieu;

    public AffecterId() {
    }

    public AffecterId(int codeemp, int codelieu) {
        this.codeemp = codeemp;
        this.codelieu = codelieu;
    }

    public int getCodeemp() {
        return codeemp;
    }

    public void setCodeemp(int codeemp) {
        this.codeemp = codeemp;
    }

    public int getCodelieu() {
        return codelieu;
    }

    public void setCodelieu(int codelieu) {
        this.codelieu = codelieu;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AffecterId that = (AffecterId) o;
        return codeemp == that.codeemp && codelieu == that.codelieu;
    }

    @Override
    public int hashCode() {
        return Objects.hash(codeemp, codelieu);
    }
}
