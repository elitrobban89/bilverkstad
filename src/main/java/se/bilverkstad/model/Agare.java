package se.bilverkstad.model;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "agare")
public class Agare {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "agare_id")
    private Integer id;

    @Column(name = "namn",nullable = false)
    private String namn;

    @Column(name = "telefon")
    private String telefon;

    @Column(name = "mejl", unique = true)
    private String mejl;

    // En ägare kan boka många tider, och en tid kan ha många ägare.
    // Agare äger kopplingen, som sparas i kopplingstabellen bokning.
    @ManyToMany
    @JoinTable(
            name = "bokning",                                  // Kopplingstabellens namn
            joinColumns = @JoinColumn(name = "agare_id"),      // Kolumnen som pekar på den här klassen (Agare)
            inverseJoinColumns = @JoinColumn(name = "tid_id")  // Kolumnen som pekar på andra sidan (Verkstadstid)
    )
    private Set<Verkstadstid> tider = new HashSet<>(); //Inga dubletter. Bättre med JPA Buddy och Hibernate till skillnad från en lista.

    public Agare() {
    }

    public Agare(String namn, String telefon, String mejl) {
        this.namn = namn;
        this.telefon = telefon;
        this.mejl = mejl;
    }

    public Integer getId() {
        return id;
    }

    public String getNamn() {
        return namn;
    }

    public String getTelefon() {
        return telefon;
    }

    public String getMejl() {
        return mejl;
    }

    public Set<Verkstadstid> getTider() {
        return tider;
    }

    @Override
    public String toString() {
        return "Agare{" +
                "id=" + id +
                ", namn='" + namn + '\'' +
                ", telefon='" + telefon + '\'' +
                ", mejl='" + mejl + '\'' +
                '}';
    }
}
