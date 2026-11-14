package se.bilverkstad.model;

import jakarta.persistence.*; //Används för Jakarta Persistence = JPA (Java Persistence API)

@Entity //talar om för Hibernate att klassen motsvarar en tabell i databasen
//Tabellnamn i databasen
@Table(name = "bilmodell", uniqueConstraints = @UniqueConstraint(columnNames = {"marke", "modell", "motorbeteckning"}))
public class Bilmodell {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //Databasen genererar ett unikt ID för varje ny rad
    @Column(name = "modell_id") //fältet heter id men kolumnen heter modell_id
    private Integer id;

    @Column(name = "marke", nullable = false, length = 50)
    private String marke;
    @Column(name = "modell", nullable = false, length = 50)
    private String modell;

    @Column(name = "motorbeteckning", nullable = false, length = 30)
    private String motorbeteckning;

    @Column(name = "drivmedel", nullable = false, length = 12)
    private String drivmedel;


    protected Bilmodell() {
    }

    public Bilmodell(String marke, String modell, String motorbeteckning, String drivmedel) {
        this.marke = marke;
        this.modell = modell;
        this.motorbeteckning = motorbeteckning;
        this.drivmedel = drivmedel;
    }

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

    @Override
    public String toString() {
        return marke + " " + modell + " " + motorbeteckning + " " + drivmedel;
    }
}
