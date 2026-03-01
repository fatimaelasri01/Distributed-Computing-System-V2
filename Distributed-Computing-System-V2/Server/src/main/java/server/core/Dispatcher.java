package server.core;

import server.model.TaskManager;
import server.model.TaskRequest;
import server.view.ServerView;
import common.interfaces.JobCoordinator;
import common.model.Slave;
import common.model.TaskFactory;
import common.protocol.NetworkMessage;
import common.utils.SerializationUtils;
import server.model.SlaveRegistration;

import java.io.File;
import java.net.URLClassLoader;
import java.util.List;
import java.net.URL;

public class Dispatcher implements Runnable{
    private ServerView view;
    private boolean running;

    public Dispatcher(ServerView view) {
        this.view = view;
        this.running = true;
    }

    @Override
    public void run() {
        view.showMessage("Dispatcher started");

        while (running) {
            TaskRequest taskRequest = null;
            List<Slave> assignedSlaves = null;

            try {
                taskRequest = TaskManager.getInstance().getNextTaskRequest();
                if (taskRequest == null) {
                    continue;
                }

                NetworkMessage message = taskRequest.getMessage();
                byte[] coordinatorJarBytes = message.getCoordinatorJarBytes();
                String coordinatorClassName = message.getCoordinatorJarClassName();
                byte[] taskJarBytes = message.getTaskJarBytes();
                String taskJarClassName = message.getTaskJarClassName();
                Object data = message.getPayload();
                String dataFileName = message.getParam("dataFileName");
                String option = message.getParam("option");
                int numSlaves = Integer.parseInt(message.getParam("slavesNumber"));

                assignedSlaves = SlaveRegistration.getInstance().getAvailableSlaves(numSlaves);
                if (assignedSlaves == null) {
                    view.showMessage("Error: task cannot be processed due to insufficient available slaves.");
                    taskRequest.setErrorAndNotify("Not enough slaves available to process the task, you need at least :" + numSlaves);
                    continue;
                }
                if (assignedSlaves.isEmpty()) {
                    view.showMessage("Error retrieving slaves for task");
                    taskRequest.setErrorAndNotify("Error retrieving slaves for task. Please try again later.");
                    continue;
                }

                Object finalResult = executeTaskOnSlaves(coordinatorJarBytes, coordinatorClassName, taskJarBytes, taskJarClassName, data, dataFileName, option, assignedSlaves);

                taskRequest.setResultAndNotify(finalResult);

                SlaveRegistration.getInstance().releaseSlaves(assignedSlaves);
                assignedSlaves = null; // éviter double release dans catch

                view.showMessage("Task completed: " + taskRequest.getTaskId());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                view.showError("Dispatcher interrupted: " + e.getMessage());
                running = false;
            } catch (Exception e) {
                view.showError("Error processing task: " + e.getMessage());
                if (taskRequest != null) {
                    taskRequest.setErrorAndNotify("Error processing task: " + e.getMessage());
                }
                if (assignedSlaves != null) {
                    SlaveRegistration.getInstance().releaseSlaves(assignedSlaves);
                }
            }
        }       
    }
 
    private Object executeTaskOnSlaves(byte[] coordinatorJarBytes, String coordinatorClassName, byte[] taskJarBytes, String taskJarClassName, Object data, String dataFileName, String option, List<Slave> assignedSlaves) throws Exception {
        File tempCoordinatorJar;
        URLClassLoader classLoader;

        try {
            tempCoordinatorJar = File.createTempFile("coordinator_", ".jar");
            SerializationUtils.bytesToFile(coordinatorJarBytes, tempCoordinatorJar.getPath());
            classLoader = new URLClassLoader(new URL[]{tempCoordinatorJar.toURI().toURL()});

            JobCoordinator coordinator = TaskFactory.createJobCoordinator(
                    coordinatorClassName, classLoader);

            view.showMessage("Coordinator loaded " + coordinatorClassName + " from temporary JAR: " + tempCoordinatorJar.getPath());

            List<Object> parts = coordinator.split(data, assignedSlaves.size());
            view.showMessage("Data split into " + parts.size() + " parts for");

            List<Object> results = distributeToSlave(assignedSlaves, taskJarBytes, taskJarClassName, parts, dataFileName,option);
            view.showMessage("Results collected from slaves, starting to merge...");

            Object finalResult = coordinator.merge(results);
            view.showMessage("Results merged successfully");

            return finalResult;
        } catch (Exception e) {
            view.showError( e.getMessage());
        } finally {
            try {
                if (classLoader != null) classLoader.close();
                if (tempCoordinatorJar != null && tempCoordinatorJar.exists()) tempCoordinatorJar.delete();
            } catch (Exception e) {
                view.showError("Cleanup error: " + e.getMessage());
            }
        }
    }

    private List<Object> distributeToSlave(List<Slave> slaves, byte[] taskJarBytes, String taskJarClassName, List<Object> parts, String dataFileName, String option) throws Exception {
        
    }
}


