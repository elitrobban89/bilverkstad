package se.bilverkstad.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "mekaniker")
public class Mekaniker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="mekaniker_id")
    private Integer id;

    @Column(name="namn", nullable = false)
    private String namn;

    private String telefon;

    @OneToMany(mappedBy = "mekaniker")
    private List<Verkstadstid> tider = new ArrayList<>();

    //Tom konstruktor + Konstruktor

    public Mekaniker() {
    }

    public Mekaniker(String namn, String telefon) {
        this.namn = namn;
        this.telefon = telefon;
    }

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

    @Override
    public String toString() {
        return "Mekaniker{" +
                "id=" + id +
                ", namn='" + namn + '\'' +
                ", telefon='" + telefon + '\'' +
                '}';
    }
}
