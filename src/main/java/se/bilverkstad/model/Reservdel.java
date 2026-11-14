package se.bilverkstad.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "reservdel")
public class Reservdel {
    @Id
    @Column(name = "artikelnr", length = 20)
    private String artikelnr;

    @Column(name = "namn", nullable = false, length = 100)
    private String namn;

    @Column(name = "pris", nullable = false, precision = 10, scale = 2)
    private BigDecimal pris;

    @Column(name = "lagersaldo", nullable = false)
    private int lagersaldo;

    @Column(name = "bestallningsgrans", nullable = false)
    private int bestallningsgrans;

    @Column(name = "bestallningsantal", nullable = false)
    private int bestallningsantal;

    protected Reservdel() {
    }

    public Reservdel(String artikelnr, String namn, BigDecimal pris, int lagersaldo, int bestallningsgrans, int bestallningsantal) {
        this.artikelnr = artikelnr;
        this.namn = namn;
        this.pris = pris;
        this.lagersaldo = lagersaldo;
        this.bestallningsgrans = bestallningsgrans;
        this.bestallningsantal = bestallningsantal;
    }

    public String getNamn() {
        return namn;
    }

    public BigDecimal getPris() {
        return pris;
    }

    public int getLagersaldo() {
        return lagersaldo;
    }

    public int getBestallningsgrans() {
        return bestallningsgrans;
    }

    public int getBestallningsantal() {
        return bestallningsantal;
    }

    public void setNamn(String namn) {
        this.namn = namn;
    }

    public void setPris(BigDecimal pris) {
        this.pris = pris;
    }

    public void setLagersaldo(int lagersaldo) {
        this.lagersaldo = lagersaldo;
    }

    public void setBestallningsgrans(int bestallningsgrans) {
        this.bestallningsgrans = bestallningsgrans;
    }

    public void setBestallningsantal(int bestallningsantal) {
        this.bestallningsantal = bestallningsantal;
    }

    public String getArtikelnr() {
        return artikelnr;
    }

    public boolean behoverBestallas() {
        return lagersaldo <= bestallningsgrans;
    }

    @Override
    public String toString() {
        return "Reservdel{" +
                "artikelnr='" + artikelnr + '\'' +
                ", namn='" + namn + '\'' +
                ", pris=" + pris +
                ", lagersaldo=" + lagersaldo +
                '}';
    }
}
