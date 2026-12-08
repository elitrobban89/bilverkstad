package se.bilverkstad.model;
import jakarta.persistence.*;
import java.math.BigDecimal; //Behövs för priset. BigDecimal räknar exakt med pengar, till skillnad från double.

// En sorts service som verkstaden erbjuder, t.ex. "Basservice". Från verkstadens tidigare tabeller.
@Entity                      // Hibernate: den här klassen är en tabell i databasen
@Table(name = "servicetyp")  // ... och tabellen heter servicetyp
public class Servicetyp {
    @Id //Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) //DB räknar upp värdet själv
    @Column(name = "servicetyp_id") //Eftersom kolumnen heter servicetyp_id och inte id
    private Integer id;

    @Column(name = "namn", nullable = false, unique = true,length = 50) // Måste finnas och får inte förekomma två gånger
    private String namn;

    @Column(name="innehall", length=500) // Vad servicen innehåller. Får vara tom.
    private String innehall;

    @Column(name="pris", nullable = false, precision=10, scale=2) // Högst 10 siffror, varav 2 decimaler (DECIMAL(10,2))
    private BigDecimal pris;

    // Tom konstruktor för Hibernate. protected = bara Hibernate (och paketet) ska använda den.
    protected Servicetyp() {
    }

    // Konstruktor för en ny servicetyp. Inget id, det sätter databasen.
    public Servicetyp(String namn, String innehall, BigDecimal pris) {
        this.namn = namn;
        this.innehall = innehall;
        this.pris = pris;
    }

    // Getters och setters. Ingen setId, eftersom id bara ska sättas av databasen.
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

    // Hur en servicetyp ser ut när den skrivs ut
    @Override
    public String toString() {
        return "Servicetyp{" +
                "namn='" + namn + '\'' +
                ", pris=" + pris +
                '}';
    }
}
