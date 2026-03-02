package server.model;

import java.util.concurrent.PriorityBlockingQueue;

import server.view.ServerView;

public class TaskManager {
    private static volatile TaskManager instance;

    private PriorityBlockingQueue<TaskRequest> taskQueue;
    private ServerView view;

    private TaskManager(ServerView view) {
        this.taskQueue = new PriorityBlockingQueue<>();
        this.view = view;
    }

    public static void init(ServerView view) {
        if (instance == null) {
            synchronized (TaskManager.class) {
                if (instance == null) {
                    instance = new TaskManager(view);
                }
            }
        }
    }

    public static TaskManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("TaskManager not initialized. Call TaskManager.init(view) before accessing the instance.");
        }
        return instance;
    }

    public void submitTaskRequest(TaskRequest request) {
        taskQueue.put(request);
        view.showMessage("Task submitted: " + request.getTaskId());
    }

    public TaskRequest getNextTaskRequest() {
        try {
            TaskRequest request = taskQueue.take();
            view.showMessage("Task retrieved for processing: " + request.getTaskId());
            return request;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            view.showError("Task retrieval interrupted: " + e.getMessage());
            return null;
        }
    }

    public void resubmitTaskRequest(TaskRequest request) {
        taskQueue.put(request);
        view.showMessage("Task resubmitted: " + request.getTaskId());
    }

    public int countTasksToExecute() {
        return taskQueue.size();
    }
}