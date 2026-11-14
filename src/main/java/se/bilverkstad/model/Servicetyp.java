package se.bilverkstad.model;
import jakarta.persistence.*;
import java.math.BigDecimal; //Behövs för priset

@Entity
@Table(name = "servicetyp")
public class Servicetyp {
    @Id //Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) //DB räknar upp värdet själv
    @Column(name = "servicetyp_id") //Eftersom kolumnen heter servicetyp_id och inte id
    private Integer id;

    @Column(name = "namn", nullable = false, unique = true,length = 50)
    private String namn;

    @Column(name="innehall", length=500)
    private String innehall;

    @Column(name="pris", nullable = false, precision=10, scale=2)
    private BigDecimal pris;

    protected Servicetyp() {
    }

    public Servicetyp(String namn, String innehall, BigDecimal pris) {
        this.namn = namn;
        this.innehall = innehall;
        this.pris = pris;
    }

    public String getNamn() {
        return namn;
    }

    public String getInnehall() {
        return innehall;
    }

    public BigDecimal getPris() {
        return pris;
    }

    public void setNamn(String namn) {
        this.namn = namn;
    }

    public void setInnehall(String innehall) {
        this.innehall = innehall;
    }

    public void setPris(BigDecimal pris) {
        this.pris = pris;
    }

    public Integer getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Servicetyp{" +
                "namn='" + namn + '\'' +
                ", pris=" + pris +
                '}';
    }
}
