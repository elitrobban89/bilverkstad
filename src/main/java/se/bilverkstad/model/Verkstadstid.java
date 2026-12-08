package se.bilverkstad.model;

import jakarta.persistence.*; // JPA-annoteringarna (@Entity, @Id, @Column ...)
import java.time.LocalTime;    // Klockslag utan datum, passar kolumnen starttid (TIME)

// En bokningsbar tid på verkstaden, t.ex. "Däckbyte, måndag 13:00". Motsvarar WorkoutClass i gymuppgiften.
@Entity                         // Hibernate: den här klassen är en tabell i databasen
@Table(name = "verkstadstid")   // ... och tabellen heter verkstadstid
public class Verkstadstid {

    @Id                                                 // Primärnyckel
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Databasen räknar upp id själv (AUTO_INCREMENT)
    @Column(name = "tid_id")                            // Fältet heter id, men kolumnen heter tid_id
    private Integer id;

    @Column(nullable = false)       // Namnet på tjänsten, t.ex. "Däckbyte". Måste finnas.
    private String namn;

    @Column(nullable = false)       // Veckodag med versaler utan åäö, t.ex. "MANDAG"
    private String veckodag;

    @Column(nullable = false)       // När tiden börjar, t.ex. 13:00
    private LocalTime starttid;

    @Column(name = "max_bilar", nullable = false) // Hur många bilar som får plats. Databasen kräver > 0 (CHECK).
    private Integer maxBilar;

    @ManyToOne(optional = false) //betyder att många verkstadstider kan höra till samma mekaniker.
    @JoinColumn(name="mekaniker_id") //är främmande nyckeln i tabellen verkstadstid.
    private Mekaniker mekaniker;

    // Tom konstruktor: krävs av Hibernate, som skapar objektet först och fyller i fälten sedan
    public Verkstadstid() {
    }

    // Konstruktor för en ny tid. Inget id, det får den av databasen när den sparas.
    public Verkstadstid(String namn, String veckodag, LocalTime starttid, Integer maxBilar, Mekaniker mekaniker) {
        this.namn = namn;
        this.veckodag = veckodag;
        this.starttid = starttid;
        this.maxBilar = maxBilar;
        this.mekaniker = mekaniker;
    }

    // Getters: läser fälten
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

    // Setters: ändrar fälten. Ingen setId, eftersom id bara ska sättas av databasen.
    // En ändring sparas inte förrän objektet skickas till repositoryts update.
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

    // Hur en tid ser ut när den skrivs ut, t.ex. i Main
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
