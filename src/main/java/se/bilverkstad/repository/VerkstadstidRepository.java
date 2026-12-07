package se.bilverkstad.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import se.bilverkstad.model.Verkstadstid;

public class VerkstadstidRepository {

    private final EntityManagerFactory emf;

    public VerkstadstidRepository(EntityManagerFactory emf) { //Konstruktor
        this.emf = emf;
    }
    public void create(Verkstadstid tid)
    {
        EntityManager em = emf.createEntityManager();
        try
        {
            em.getTransaction().begin();
            em.persist(tid);
            em.getTransaction().commit();
        } catch (RuntimeException e)
        {
            if (em.getTransaction().isActive())
            {
                em.getTransaction().rollback();
            }
            throw e;
        }
        finally
        {
            em.close();
        }
    }
}
