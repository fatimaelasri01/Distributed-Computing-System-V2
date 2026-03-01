package server.model;

import common.protocol.NetworkMessage;
import java.net.Socket;

public class TaskRequest implements Comparable<TaskRequest> {
    private String taskId;
    private NetworkMessage message;
    private Socket clientSocket;
    private int priority;

    private Object result;
    private boolean isCompleted;
    private String error;

    public TaskRequest(String taskId, NetworkMessage message, Socket clientSocket, int priority) {
        this.taskId = taskId;
        this.message = message;
        this.clientSocket = clientSocket;
        this.priority = priority;
        this.result = null;
        this.isCompleted = false;
        this.error = null;
    }

    public String getTaskId() {
        return taskId;
    }

    public NetworkMessage getMessage() {
        return message;
    }

    public java.net.Socket getClientSocket() {
        return clientSocket;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public Object getResult() {
        return result;
    }

    public Object setResult(Object result) {
        this.result = result;
        return result;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public synchronized Object waitForResult() {
        while (!isCompleted) {
            try {
                this.wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        if (error != null) {
            return null;
        }
        return this.result;
    }

    public synchronized void setResultAndNotify(Object result) {
        this.result = result;
        this.isCompleted = true;
        this.notify();
    }

    public synchronized void setErrorAndNotify(String error) {
        this.error = error;
        this.isCompleted = true;
        this.notify();
    }
    
    @Override
    public int compareTo(TaskRequest other) {
        return Integer.compare(other.priority, this.priority);
    }
}
