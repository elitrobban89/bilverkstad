package se.bilverkstad.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import se.bilverkstad.model.Verkstadstid;

import java.util.List;

// All kontakt med tabellen verkstadstid går genom den här klassen (CRUD = Create, Read, Update, Delete).
// Motsvarar WorkoutClassRepository i gymuppgiften.
//
// Mönstret i varje metod:
//  - Öppna en egen EntityManager (em). Det är "samtalet" med databasen.
//  - Läsande metoder behöver ingen transaktion.
//  - Skrivande metoder körs i en transaktion: begin -> ändra -> commit.
//    Går något fel görs rollback, så att inget halvfärdigt sparas.
//  - em stängs alltid i finally, även om något gick fel.
public class VerkstadstidRepository {

    // Fabriken som skapar EntityManagers. Skapas en gång i Main och delas här.
    private final EntityManagerFactory emf;

    public VerkstadstidRepository(EntityManagerFactory emf) { //Konstruktor
        this.emf = emf;
    }

    // CREATE: sparar en ny tid (INSERT). Efteråt har objektet fått sitt id från databasen.
    public void create(Verkstadstid tid) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();   // Starta transaktionen
            em.persist(tid);               // Lägg till den nya tiden
            em.getTransaction().commit();  // Spara på riktigt
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Något gick fel: ångra allt i transaktionen
            }
            throw e;                       // Skicka felet vidare, så att den som anropade ser det
        } finally {
            em.close();                    // Stängs alltid, oavsett hur det gick
        }
    }

    // READ: hämtar en tid via id (primärnyckeln). Ger null om den inte finns.
    public Verkstadstid findById(Integer id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Verkstadstid.class, id);
        } finally {
            em.close(); // Körs även efter return
        }
    }

    // READ: hämtar alla tider.
    // JPQL ser ut som SQL men frågar mot klassen Verkstadstid, inte tabellen. v är ett alias.
    public List<Verkstadstid> findAll() { //Hitta alla verkstadstider
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT v FROM Verkstadstid v", Verkstadstid.class).getResultList();
        } finally {
            em.close();
        }
    }

    // UPDATE: sparar ändringar i en tid som redan finns (UPDATE).
    // merge kopierar värdena till ett objekt som Hibernate hanterar och returnerar den kopian.
    public Verkstadstid update(Verkstadstid tid) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Verkstadstid uppdaterad = em.merge(tid); //Lagrar den uppdaterade tiden
            em.getTransaction().commit();
            return uppdaterad; //Returnerar den uppdaterade tiden
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Något gick fel: ångra allt i transaktionen
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // DELETE: tar bort en tid via id (DELETE).
    public void delete(Integer id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Verkstadstid tid = em.find(Verkstadstid.class, id); //Hämtas i samma em, annars går den inte att ta bort
            if (tid != null) { //Finns inget med det id:t händer ingenting
                em.remove(tid);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Något gick fel: ångra allt i transaktionen
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // READ: hämtar alla tider en viss veckodag, t.ex. "MANDAG".
    // :veckodag är en namngiven parameter (platshållare). setParameter fyller i värdet.
    // Värdet klistras aldrig in i strängen, så ingen kan smyga in egen SQL (SQL-injektion).
    public List<Verkstadstid> findByVeckodag(String veckodag) { //Här har vi en lista att lagra tider då man kan ha flera tider på samma veckodag
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT v FROM Verkstadstid v WHERE v.veckodag = :veckodag", Verkstadstid.class)
                    .setParameter("veckodag", veckodag)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
