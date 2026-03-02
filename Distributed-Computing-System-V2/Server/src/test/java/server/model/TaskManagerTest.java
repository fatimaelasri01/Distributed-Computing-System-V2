package server.model;

import org.junit.jupiter.api.Test;

import server.view.ServerView;

import static org.junit.jupiter.api.Assertions.*;

public class TaskManagerTest {

    ServerView view = new ServerView();

    @Test
    public void testTaskManagerInitialization() {
        try {
            TaskManager.init(view);
            TaskManager instance = TaskManager.getInstance();
            assertNotNull(instance, "TaskManager instance doit être initialisé");
        } catch (Exception e) {
            fail("Initialization should not throw an exception: " + e.getMessage());
        }
        
    }

    @Test
    public void testSingletonBehavior() {
        try {
            TaskManager.init(view);
            TaskManager instance1 = TaskManager.getInstance();
            TaskManager instance2 = TaskManager.getInstance();
            assertSame(instance1, instance2, "Voir que les deux instances sont les mêmes (singleton)");
        } catch (Exception e) {
            fail("On doit avoir une seule instance (singleton): " + e.getMessage());
        }  
    }

    @Test
    public void testSubmitAndRetrieveTaskRequest() {
        try {
            TaskManager.init(view);
            TaskManager taskManager = TaskManager.getInstance();
            TaskRequest request = new TaskRequest("task1", null, null, 1);
            taskManager.submitTaskRequest(request);
            assertEquals(1, taskManager.countTasksToExecute(), "Il doit y avoir une tâche dans la file d'attente");
            
            TaskRequest retrievedRequest = taskManager.getNextTaskRequest();
            assertEquals(request, retrievedRequest, "La tâche récupérée doit être la même que celle soumise");
            assertEquals(0, taskManager.countTasksToExecute(), "Il ne doit plus y avoir de tâches dans la file d'attente");
        } catch (Exception e) {
            fail("Erreur lors de la soumission et de la récupération d'une tâche: " + e.getMessage());
        }
    }
}
