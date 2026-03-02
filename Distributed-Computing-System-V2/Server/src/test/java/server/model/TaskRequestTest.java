package server.model;

import org.junit.jupiter.api.Test;

import common.protocol.NetworkMessage;

import static org.junit.jupiter.api.Assertions.*;

import java.net.Socket;

public class TaskRequestTest {
    
    @Test
    public void testCompareTo() {
        TaskRequest task1 = new TaskRequest("task1", new NetworkMessage(NetworkMessage.MessageType.TASK),new Socket(), 1);
        TaskRequest task2 = new TaskRequest("task2", new NetworkMessage(NetworkMessage.MessageType.TASK), new Socket(), 2);
        TaskRequest task3 = new TaskRequest("task3", new NetworkMessage(NetworkMessage.MessageType.TASK), new Socket(), 1);

        assertTrue(task1.compareTo(task2) > 0, "Task 1 est prioritaire par rapport à Task 2");
        assertTrue(task2.compareTo(task1) < 0, "Task 2 est moins prioritaire par rapport à Task 1");
        assertEquals(0, task1.compareTo(task3), "Task 1 et Task 3 ont la même priorité");
    }

    @Test
    public void testSetResultAndNotify() {
        TaskRequest task = new TaskRequest("task1", new NetworkMessage(NetworkMessage.MessageType.TASK), new Socket(), 1);
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Object result = task.waitForResult();
                    assertEquals("result", result, "Le résultat doit être 'result'");
                } catch (Exception e) {
                    fail("Thread interrompu");
                }
            }
        });

        thread.start();
        
        try {
            Thread.sleep(100);
            task.setResultAndNotify("result");
            thread.join(2000);
        } catch (InterruptedException e) {
            fail("Thread interrompu");
        }
    }

    @Test
    public void testSetErrorAndNotify() {
        TaskRequest task = new TaskRequest("task1", new NetworkMessage(NetworkMessage.MessageType.TASK), new Socket(), 1);
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Object result = task.waitForResult();
                    assertNull(result, "Le résultat doit être null en cas d'erreur");
                    assertEquals("error", task.getError(), "L'erreur doit être 'error'");
                } catch (Exception e) {
                    fail("Thread interrompu");
                }
            }
        });

        thread.start();
        
        try {
            Thread.sleep(100);
            task.setErrorAndNotify("error");
            thread.join(2000);
        } catch (InterruptedException e) {
            fail("Thread interrompu");
        }
    }
}
