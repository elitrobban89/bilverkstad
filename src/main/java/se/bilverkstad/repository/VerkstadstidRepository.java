package se.bilverkstad.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import se.bilverkstad.model.Verkstadstid;

import java.util.List;

public class VerkstadstidRepository {

    private final EntityManagerFactory emf;

    public VerkstadstidRepository(EntityManagerFactory emf) { //Konstruktor
        this.emf = emf;
    }

    public void create(Verkstadstid tid) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(tid);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Verkstadstid findById(Integer id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Verkstadstid.class, id);
        } finally {
            em.close();
        }
    }

    public List<Verkstadstid> findAll() { //Hitta alla verkstadstider
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT v FROM Verkstadstid v", Verkstadstid.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Verkstadstid update(Verkstadstid tid) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Verkstadstid uppdaterad = em.merge(tid); //Lagrar den uppdaterade tiden
            em.getTransaction().commit();
            return uppdaterad; //Returnerar den uppdaterade tiden
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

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
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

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
