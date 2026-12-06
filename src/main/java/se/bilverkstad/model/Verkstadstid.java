package se.bilverkstad.model;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "verkstadstid")
public class Verkstadstid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tid_id")
    private Integer id;

    @Column(nullable = false)
    private String namn;

    @Column(nullable = false)
    private String veckodag;

    @Column(nullable = false)
    private LocalTime starttid;

    @Column(name = "max_bilar", nullable = false)
    private Integer maxBilar;

    @ManyToOne(optional = false) //betyder att många verkstadstider kan höra till samma mekaniker.
    @JoinColumn(name="mekaniker_id") //är främmande nyckeln i tabellen verkstadstid.
    private Mekaniker mekaniker;

    public Verkstadstid() {
    }

    public Verkstadstid(String namn, String veckodag, LocalTime starttid, Integer maxBilar, Mekaniker mekaniker) {
        this.namn = namn;
        this.veckodag = veckodag;
        this.starttid = starttid;
        this.maxBilar = maxBilar;
        this.mekaniker = mekaniker;
    }

    public Integer getId() {
        return id;
    }

    public String getNamn() {
        return namn;
    }

    public String getVeckodag() {
        return veckodag;
    }

    public LocalTime getStarttid() {
        return starttid;
    }

    public Integer getMaxBilar() {
        return maxBilar;
    }

    public Mekaniker getMekaniker() {
        return mekaniker;
    }

    public void setNamn(String namn) {
        this.namn = namn;
    }

    public void setVeckodag(String veckodag) {
        this.veckodag = veckodag;
    }

    public void setStarttid(LocalTime starttid) {
        this.starttid = starttid;
    }

    public void setMaxBilar(Integer maxBilar) {
        this.maxBilar = maxBilar;
    }

    public void setMekaniker(Mekaniker mekaniker) {
        this.mekaniker = mekaniker;
    }

    @Override
    public String toString() {
        return "Verkstadstid{" +
                "id=" + id +
                ", namn='" + namn + '\'' +
                ", veckodag='" + veckodag + '\'' +
                ", starttid=" + starttid +
                ", maxBilar=" + maxBilar +
                '}';
    }
}