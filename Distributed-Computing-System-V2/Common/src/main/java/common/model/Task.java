package common.model;

import java.io.Serializable;

public class Task implements Serializable, Comparable<Task> {

    private static final long serialVersionUID = 1L;

    private String taskId;
    private String taskClassName;
    private String taskJarPath;
    private String coordinatorClassName;
    private String coordinatorJarPath;
    private String data;
    private String option;
    private int numSlaves;
    private int priority;

    public Task(String taskId,
                String taskClassName,
                String taskJarPath,
                String coordinatorClassName,
                String coordinatorJarPath,
                String data,
                String option,
                int numSlaves,
                int priority) {

        this.taskId = taskId;
        this.taskClassName = taskClassName;
        this.taskJarPath = taskJarPath;
        this.coordinatorClassName = coordinatorClassName;
        this.coordinatorJarPath = coordinatorJarPath;
        this.data = data;
        this.option = option;
        this.numSlaves = numSlaves;
        this.priority = priority;
    }

    public String getTaskId() {
        return taskId;
    }

    public String getTaskClassName() {
        return taskClassName;
    }

    public String getTaskJarPath() {
        return taskJarPath;
    }

    public String getCoordinatorClassName() {
        return coordinatorClassName;
    }

    public String getCoordinatorJarPath() {
        return coordinatorJarPath;
    }

    public String getData() {
        return data;
    }

    public String getOption() {
        return option;
    }

    public int getNumSlaves() {
        return numSlaves;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public String toString() {
        return String.format(
            "Task[ID=%s, TaskClass=%s, TaskJar=%s, CoordinatorClass=%s, CoordinatorJar=%s, Data=%s, Option=%s, Slaves=%d, Priority=%d]",
            taskId,
            taskClassName,
            taskJarPath,
            coordinatorClassName,
            coordinatorJarPath,
            data,
            option,
            numSlaves,
            priority
        );
    }

    @Override
    public int compareTo(Task other) {
        return Integer.compare(this.priority, other.priority);
    }
}

/*

public class Task implements Serializable, Comparable<Task> {
    private static final long serialVersionUID = 1L;

    private final String taskId;
    private final String taskClassName;
    private final String taskJarPath;
    private final String coordinatorClassName;
    private final String coordinatorJarPath;
    private final String data;
    private final String option;
    private final int numSlaves;
    private final int priority;

    private Task(Builder builder) {
        this.taskId = builder.taskId;
        this.taskClassName = builder.taskClassName;
        this.taskJarPath = builder.taskJarPath;
        this.coordinatorClassName = builder.coordinatorClassName;
        this.coordinatorJarPath = builder.coordinatorJarPath;
        this.data = builder.data;
        this.option = builder.option;
        this.numSlaves = builder.numSlaves;
        this.priority = builder.priority;
    }

    public static class Builder {
        private String taskId;
        private String taskClassName;
        private String taskJarPath;
        private String coordinatorClassName;
        private String coordinatorJarPath;
        private String data;
        private String option;
        private int numSlaves;
        private int priority;

        public Builder setTaskId(String taskId) {
            this.taskId = taskId;
            return this;
        }

        public Builder setTaskClassName(String taskClassName) {
            this.taskClassName = taskClassName;
            return this;
        }

        public Builder setTaskJarPath(String taskJarPath) {
            this.taskJarPath = taskJarPath;
            return this;
        }

        public Builder setCoordinatorClassName(String coordinatorClassName) {
            this.coordinatorClassName = coordinatorClassName;
            return this;
        }

        public Builder setCoordinatorJarPath(String coordinatorJarPath) {
            this.coordinatorJarPath = coordinatorJarPath;
            return this;
        }

        public Builder setData(String data) {
            this.data = data;
            return this;
        }

        public Builder setOption(String option) {
            this.option = option;
            return this;
        }

        public Builder setNumSlaves(int numSlaves) {
            this.numSlaves = numSlaves;
            return this;
        }

        public Builder setPriority(int priority) {
            this.priority = priority;
            return this;
        }

        public Task build() {
            return new Task(this);
        }
    }
        
    @Override
    public int compareTo(Task other) {
        return Integer.compare(other.priority, this.priority);
    }
}
 */