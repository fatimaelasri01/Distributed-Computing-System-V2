package server.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import common.model.Slave;
import server.view.ServerView;

public class SlaveRegistrationTest {

    ServerView view = new ServerView();
    
    @Test
    public void testSlaveRegistrationInitialization() {
        try {
            SlaveRegistration.init(view);
            SlaveRegistration instance = SlaveRegistration.getInstance();
            assertNotNull(instance, "SlaveRegistration instance doit être initialisé");
        } catch (Exception e) {
            fail("Erreur lors de l'initialisation de SlaveRegistration: " + e.getMessage());
        }     
    }

    @Test
    public void testSingletonBehavior() {
        try {
            SlaveRegistration.init(view);
            SlaveRegistration instance1 = SlaveRegistration.getInstance();
            SlaveRegistration instance2 = SlaveRegistration.getInstance();
            assertSame(instance1, instance2, "Voir que les deux instances sont les mêmes (singleton)");
        } catch (Exception e) {
            fail("On doit avoir une seule instance (singleton): " + e.getMessage());
        }  
    }

    @Test
    public void testRegisterAndReleaseSlaves() {
        try {
            SlaveRegistration slaveRegistration = SlaveRegistration.getInstance();
            Slave slave1 = new Slave("slave1", "localhost", 1234);
            Slave slave2 = new Slave("slave2", "localhost", 5678);

            slaveRegistration.registerSlave(slave1);
            slaveRegistration.registerSlave(slave2);

            List<Slave> availableSlaves = slaveRegistration.getAvailableSlaves(2);

            assertEquals(2, availableSlaves.size(), "Il doit y avoir 2 esclaves disponibles");
            assertEquals(availableSlaves.get(0).isAvailable(), false, "Le premier esclave doit être marqué comme non disponible");
            assertEquals(availableSlaves.get(1).isAvailable(), false, "Le deuxième esclave doit être marqué comme non disponible");

            slaveRegistration.releaseSlaves(availableSlaves);

            assertEquals(slave1.isAvailable(), true, "Le premier esclave doit être marqué comme disponible après la libération");
            assertEquals(slave2.isAvailable(), true, "Le deuxième esclave doit être marqué comme disponible après la libération");
        } catch (Exception e) {
            fail("Erreur lors de l'enregistrement ou de la libération des esclaves: " + e.getMessage());
        }
    }

    @Test
    public void testGetAvailableSlavesWithInsufficientSlaves() {
        try {
            SlaveRegistration slaveRegistration = SlaveRegistration.getInstance();
            Slave slave1 = new Slave("slave1", "localhost", 1234);
            slaveRegistration.registerSlave(slave1);         
            List<Slave> availableSlaves = slaveRegistration.getAvailableSlaves(2);
            assertNull(availableSlaves, "Il ne doit pas y avoir d'esclaves disponibles");
            slave1.setAvailable(true); 
        } catch (Exception e) {
            fail("Erreur lors de la récupération des esclaves disponibles: " + e.getMessage());
        }
    }
}
