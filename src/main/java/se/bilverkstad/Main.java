package se.bilverkstad;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import se.bilverkstad.model.Agare;
import se.bilverkstad.model.Mekaniker;
import se.bilverkstad.model.Verkstadstid;
import se.bilverkstad.repository.AgareRepository;
import se.bilverkstad.repository.VerkstadstidRepository;

import java.time.LocalTime;

// Startar programmet och visar alla CRUD-operationer i VerkstadstidRepository med utskrifter.
// Main skapar en egen testtid, ändrar den och tar bort den igen, så databasen ser likadan ut efter varje körning.
public class Main {
    static void main() { // Kortare main utan String[] args, fungerar sedan Java 25
        // Fabriken läser persistence.xml (persistence-unit "bilverkstad") och startar HikariCP-poolen.
        // Den skapas en gång för hela programmet.
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("bilverkstad");
        try {
            VerkstadstidRepository repo = new VerkstadstidRepository(emf);
            IO.println("Startar");

            // READ: Skriv ut alla tider
            IO.println("\n--- Alla verkstadstider (findAll) ---");
            for (Verkstadstid tid : repo.findAll()) {
                IO.println(tid);
            }

            // READ: Skriv ut en tid via id
            IO.println("\n--- Verkstadstid med id 1 (findById) ---");
            IO.println(repo.findById(1));

            // CREATE: Skapa en ny tid. Mekanikern lånas från tid 1, eftersom mekaniker_id är NOT NULL
            IO.println("\n--- Skapa ny verkstadstid (create) ---");
            Mekaniker mek = repo.findById(1).getMekaniker();
            Verkstadstid ny = new Verkstadstid("Vinterkontroll", "FREDAG", LocalTime.of(14, 0), 3, mek);
            repo.create(ny);
            IO.println(ny); // Har nu fått sitt id från databasen

            // UPDATE: Ändra maxbilar och spara
            IO.println("\n--- Uppdatera verkstadstiden(update) ---");
            ny.setMaxBilar(5);           // Ändrar bara Java-objektet ...
            IO.println(repo.update(ny)); // ... update sparar ändringen i databasen

            // READ: Alla tider på fredag (JPQL med namngiven parameter)
            IO.println("\n--- Tider på FREDAG (findByVeckodag) ---");
            for (Verkstadstid tid : repo.findByVeckodag("FREDAG")) {
                IO.println(tid);
            }

            // DELETE: Ta bort testtiden, så att Main lämnar databasen som den var
            IO.println("\n--- Ta bort verkstadstiden (delete) ---");
            repo.delete(ny.getId());
            IO.println("Efter delete, findById(" + ny.getId() + "): " + repo.findById(ny.getId())); // null = borta


            AgareRepository agareRepo = new AgareRepository(emf);
            // READ (VG): Skriver ut alla ägare och deras bokade tider
            IO.println("\n--- Skriv ut alla ägare och deras bokningar");
            for (Agare agare : agareRepo.findAll()) {
                IO.println(agare);
                for (Verkstadstid tid : agareRepo.findTiderForAgare(agare.getId())) {
                    IO.println("  " + tid);
                }
            }
            // BOKA (VG): Erik bokar Besiktningskontroll
            IO.println("\n--- BOKA (VG): Erik bokar Besiktningskontroll");
            agareRepo.boka(2, 14);
            IO.println("\n--- BOKA (VG): Erik bokar Besiktningskontroll (koll)");
            for (Verkstadstid tid : agareRepo.findTiderForAgare(2)) {
                IO.println("  " + tid);
            }
        } finally {
            emf.close(); // Stänger fabriken och HikariCP-poolen, även om något gick fel
        }
    }
}
