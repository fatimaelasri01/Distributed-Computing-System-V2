package common.model;

public interface TaskObserver {

    void onTaskCompleted(String taskId, Object result);
    void onTaskError(String taskId, Exception error);
}