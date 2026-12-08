package se.bilverkstad.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import se.bilverkstad.model.Agare;
import se.bilverkstad.model.Verkstadstid;

import java.util.List;

// Ägare och deras bokningar (VG). Motsvarar Member i gymuppgiften.
// Samma mönster som VerkstadstidRepository: egen EntityManager per metod, transaktion bara när något ändras,
// och em stängs alltid i finally.
public class AgareRepository {

    // Fabriken som skapar EntityManagers. Skapas en gång i Main och delas här.
    private final EntityManagerFactory emf;

    public AgareRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // READ: hämtar alla ägare
    public List<Agare> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT a FROM Agare a", Agare.class).getResultList();
        } finally {
            em.close();
        }
    }

    // Bokar en ägare på en verkstadstid (en ny rad i tabellen bokning)
    // Båda hämtas i samma em, så Hibernate bevakar dem. Vid commit ser Hibernate att ägarens tider
    // har ändrats och skriver själv INSERT INTO bokning (agare_id, tid_id). Ingen persist eller SQL behövs.
    public void boka(Integer agareId, Integer tidId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Agare agare = em.find(Agare.class, agareId);
            Verkstadstid tid = em.find(Verkstadstid.class, tidId);
            agare.getTider().add(tid); // Kopplingen läggs till. Set gör att samma tid inte kan bokas två gånger.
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

    // READ: hämtar alla tider som en ägare har bokat.
    // JOIN a.tider går via @ManyToMany, så Hibernate använder tabellen bokning själv.
    // En JPQL-fråga i stället för agare.getTider(): tiderna hämtas lat (LAZY) och skulle laddas först
    // efter att em stängts, vilket ger LazyInitializationException.
    public List<Verkstadstid> findTiderForAgare(Integer agareId) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT v FROM Agare a JOIN a.tider v WHERE a.id = :agareId", Verkstadstid.class)
                    .setParameter("agareId", agareId)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
