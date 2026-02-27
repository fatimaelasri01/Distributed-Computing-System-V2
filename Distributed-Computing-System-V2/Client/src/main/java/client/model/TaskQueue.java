package client.model; 
import java.util.PriorityQueue;

import  common.model.Task; 
public class TaskQueue {

    private PriorityQueue<Task> queue;

    public TaskQueue() {
        this.queue = new PriorityQueue<>();
    }

    public void addTask(Task task) {
        queue.offer(task);
    }

    public Task getNextTask() {
        return queue.poll();
    }
    
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }

    public String getAllTasks() {
        if (queue.isEmpty()) {
            return "La file d'attente est vide.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Tâches en attente:\n");
        for (Task task : queue) {
            sb.append(task.toString()).append("\n");
        }
        return sb.toString();
    }

    // public static void main(String[] args) {
    //     PriorityQueue<Task> pq = new PriorityQueue<>();
    //     TaskQueue taskQueue = new TaskQueue(pq);
    //     taskQueue.addTask(new Task("master1.jar", 3, "slave1.jar", "option1", "data1", 2));
    //     taskQueue.addTask(new Task("master2.jar", 5, "slave2.jar", "option2", "data2", 1));
    //     taskQueue.addTask(new Task("master3.jar", 2, "slave3.jar", "option3", "data3", 3));
    //     System.out.println(taskQueue.getAllTasks());
    // }

}