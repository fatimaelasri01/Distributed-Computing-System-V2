package client.model;
import common.model.Task;
public class Client {

    private String clientId;
    private Task currentTask;
    private TaskQueue taskQueue;

    public Client(String clientId, TaskQueue taskQueue) {
        this.clientId = clientId;
        this.currentTask = null;
        this.taskQueue = taskQueue;
    }

    public String getClientId() {
        return clientId;
    }

    public Task getCurrentTask() {
        return currentTask;
    }

    public void setCurrentTask(Task currentTask) {
        this.currentTask = currentTask;
    }

    public TaskQueue getTaskQueue() {
        return taskQueue;
    }

    public void submitTask(Task task) {
        taskQueue.addTask(task);
    }

    public Task getNextTask() {
        return taskQueue.getNextTask();
    }

    public boolean hasPendingTasks() {
        return !taskQueue.isEmpty();
    }

    public int getQueueSize() {
        return taskQueue.size();
    }
    
    // public static void main(String[] args) {
    //     TaskQueue taskQueue = new TaskQueue(new java.util.PriorityQueue<>());
    //     Client client = new Client("client1", taskQueue);
    //     client.submitTask(new Task("master1.jar", 3, "slave1.jar", "option1", "data1", 2));
    //     client.submitTask(new Task("master2.jar", 5, "slave2.jar", "option2", "data2", 1));
    //     client.submitTask(new Task("master3.jar", 2, "slave3.jar", "option3", "data3", 3));
    //     System.out.println(client.getTaskQueue().getAllTasks());
    // }
}