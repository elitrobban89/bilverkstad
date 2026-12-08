package se.bilverkstad.model;

import jakarta.persistence.*; // JPA-annoteringarna (@Entity, @Id, @Column ...)
import java.util.List;
import java.util.ArrayList;

// En mekaniker på verkstaden. Motsvarar Instructor i gymuppgiften.
@Entity                       // Hibernate: den här klassen är en tabell i databasen
@Table(name = "mekaniker")    // ... och tabellen heter mekaniker
public class Mekaniker {

    @Id                                                 // Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Databasen räknar upp id själv (AUTO_INCREMENT)
    @Column(name = "mekaniker_id")                      // Fältet heter id, men kolumnen heter mekaniker_id
    private Integer id;

    @Column(name = "namn", nullable = false)            // Namnet måste finnas (NOT NULL)
    private String namn;

    private String telefon;                             // Ingen @Column behövs: kolumnen heter också telefon

    // En mekaniker har många verkstadstider.
    // mappedBy = "mekaniker" betyder: kopplingen ägs av fältet "mekaniker" i Verkstadstid,
    // alltså kolumnen mekaniker_id i tabellen verkstadstid. Den här listan är bara den andra änden.
    @OneToMany(mappedBy = "mekaniker")
    private List<Verkstadstid> tider = new ArrayList<>();

    // Tom konstruktor: krävs av Hibernate, som skapar objektet först och fyller i fälten sedan
    public Mekaniker() {
    }

    // Konstruktor för en ny mekaniker. Inget id, det får den av databasen när den sparas.
    public Mekaniker(String namn, String telefon) {
        this.namn = namn;
        this.telefon = telefon;
    }

    // Getters. Ingen setId, eftersom id bara ska sättas av databasen.
    public Integer getId() {
        return id;
    }

    public List<Verkstadstid> getTider() {
        return tider;
    }

    public String getNamn() {
        return namn;
    }

    public String getTelefon() {
        return telefon;
    }

    // Hur en mekaniker ser ut när den skrivs ut. tider är inte med, då skulle utskriften bli lång.
    @Override
    public String toString() {
        return "Mekaniker{" +
                "id=" + id +
                ", namn='" + namn + '\'' +
                ", telefon='" + telefon + '\'' +
                '}';
    }
}
