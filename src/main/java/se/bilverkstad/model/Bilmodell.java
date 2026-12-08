package se.bilverkstad.model;

import jakarta.persistence.*; //Används för Jakarta Persistence = JPA (Java Persistence API)

// En bilmodell, t.ex. "Volvo XC60 T8 LADDHYBRID". Från verkstadens tidigare tabeller.
@Entity //talar om för Hibernate att klassen motsvarar en tabell i databasen
//Tabellnamn i databasen. Samma märke + modell + motor får bara finnas en gång (UNIQUE).
@Table(name = "bilmodell", uniqueConstraints = @UniqueConstraint(columnNames = {"marke", "modell", "motorbeteckning"}))
public class Bilmodell {

    @Id // Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) //Databasen genererar ett unikt ID för varje ny rad
    @Column(name = "modell_id") //fältet heter id men kolumnen heter modell_id
    private Integer id;

    @Column(name = "marke", nullable = false, length = 50)  // T.ex. "Volvo". Högst 50 tecken.
    private String marke;
    @Column(name = "modell", nullable = false, length = 50) // T.ex. "XC60"
    private String modell;

    @Column(name = "motorbeteckning", nullable = false, length = 30) // T.ex. "T8"
    private String motorbeteckning;

    @Column(name = "drivmedel", nullable = false, length = 12) // BENSIN, DIESEL, HYBRID, LADDHYBRID eller EL
    private String drivmedel;


    // Tom konstruktor för Hibernate. protected = bara Hibernate (och paketet) ska använda den.
    protected Bilmodell() {
    }

    // Konstruktor för en ny bilmodell. Inget id, det sätter databasen.
    public Bilmodell(String marke, String modell, String motorbeteckning, String drivmedel) {
        this.marke = marke;
        this.modell = modell;
        this.motorbeteckning = motorbeteckning;
        this.drivmedel = drivmedel;
    }

    // Getters och setters. Ingen setId, eftersom id bara ska sättas av databasen.
    public String getMarke() {
        return marke;
    }

    public String getModell() {
        return modell;
    }

    public void setMarke(String marke) {
        this.marke = marke;
    }

    public void setModell(String modell) {
        this.modell = modell;
    }

    public Integer getId() {
        return id;
    }

    public String getMotorbeteckning() {
        return motorbeteckning;
    }

    public String getDrivmedel() {
        return drivmedel;
    }

    public void setMotorbeteckning(String motorbeteckning) {
        this.motorbeteckning = motorbeteckning;
    }

    public void setDrivmedel(String drivmedel) {
        this.drivmedel = drivmedel;
    }

    // Utskrift som en rad text, t.ex. "Volvo XC60 T8 LADDHYBRID"
    @Override
    public String toString() {
        return marke + " " + modell + " " + motorbeteckning + " " + drivmedel;
    }
}
