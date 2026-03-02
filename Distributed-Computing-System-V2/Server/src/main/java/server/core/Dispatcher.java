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

import java.net.Socket;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import java.io.File;
import java.util.List;
import java.util.ArrayList;

import server.controller.ServerController;

public class Dispatcher implements Runnable{
    private ServerView view;
    private boolean running;
    private ServerController controller;

    public Dispatcher(ServerView view, ServerController controller) {
        this.view = view;
        this.running = true;
        this.controller = controller;
        this.running = true;
    }

    @Override
    public void run() {
        view.showMessage("Dispatcher started");

        while (running && controller.isRunning()) {
            TaskRequest taskRequest = null;
            List<Slave> assignedSlaves = null;

            try {
                view.showMessage("Dispatcher waiting for tasks...");
                taskRequest = TaskManager.getInstance().getNextTaskRequest();
                if (taskRequest == null) {
                    continue;
                }

                view.showMessage("Dispatcher picked up task: " + taskRequest.getTaskId() + " with priority " + taskRequest.getPriority());
                NetworkMessage message = taskRequest.getMessage();
                byte[] coordinatorJarBytes = message.getCoordinatorJarBytes();
                String coordinatorClassName = message.getCoordinatorJarClassName();
                byte[] taskJarBytes = message.getTaskJarBytes();
                String taskJarClassName = message.getTaskJarClassName();
                Object data = message.getPayload();
                String dataFileName = message.getParam("dataFileName");
                String option = message.getParam("option");
                int numSlaves = Integer.parseInt(message.getParam("slavesNumber"));

                view.showMessage("Task requires " + numSlaves + " slaves. Checking availability...");
                assignedSlaves = SlaveRegistration.getInstance().getAvailableSlaves(numSlaves);
                if (assignedSlaves == null) {
                    view.showMessage("Error: task cannot be processed due to insufficient available slaves.");
                    taskRequest.setErrorAndNotify("Not enough slaves available to process the task, you need at least :" + numSlaves);
                    TaskManager.getInstance().resubmitTaskRequest(taskRequest);
                    continue;
                }
                if (assignedSlaves.isEmpty()) {
                    view.showMessage("Error retrieving slaves for task");
                    taskRequest.setErrorAndNotify("Error retrieving slaves for task. Please try again later.");
                    TaskManager.getInstance().resubmitTaskRequest(taskRequest);
                    continue;
                }

                view.showMessage("Assigned slaves for task " + taskRequest.getTaskId() + ": " + assignedSlaves);
                Object finalResult = executeTaskOnSlaves(coordinatorJarBytes, coordinatorClassName, taskJarBytes, taskJarClassName, data, dataFileName, option, assignedSlaves);

                if (finalResult == null) {
                    view.showError("Task execution failed, final result is null.");
                    taskRequest.setErrorAndNotify("Task execution failed. One of the slaves may have returned a null result, or there was an error during execution or communicating with slave. Please check the server logs for more details.");
                    TaskManager.getInstance().resubmitTaskRequest(taskRequest);
                    continue;
                }

                taskRequest.setResultAndNotify(finalResult);
                view.showMessage("Task " + taskRequest.getTaskId() + " completed successfully, notifying client...");

                SlaveRegistration.getInstance().releaseSlaves(assignedSlaves);
                assignedSlaves = null;
                view.showMessage("Slaves released for task " + taskRequest.getTaskId());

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
        File tempCoordinatorJar = null;

        try {
            tempCoordinatorJar = File.createTempFile("coordinator_", ".jar");
            SerializationUtils.bytesToFile(coordinatorJarBytes, tempCoordinatorJar.getPath());

            JobCoordinator coordinator = TaskFactory.createJobCoordinator(
                    coordinatorClassName, tempCoordinatorJar.getPath());

            view.showMessage("Coordinator loaded " + coordinatorClassName + " from temporary JAR: " + tempCoordinatorJar.getPath());

            List<Object> parts = coordinator.split(data, assignedSlaves.size());
            view.showMessage("Data split into " + parts.size() + " parts for");

            List<Object> results = distributeToSlave(assignedSlaves, taskJarBytes, taskJarClassName, parts, option);
            view.showMessage("Results collected from slaves, starting to merge...");

            for (Object result : results) {
                if (result == null) {
                    view.showError("One of the slaves returned a null result or error communicating with the slave, cannot merge results.");
                    return null;
                }
            }

            Object finalResult = coordinator.merge(results);
            view.showMessage("Results merged successfully");

            return finalResult;
        } catch (Exception e) {
            view.showError("Error during task execution: " + e.getMessage());
            return null;
        } finally {
            try {
                if (tempCoordinatorJar != null && tempCoordinatorJar.exists()) tempCoordinatorJar.delete();
            } catch (Exception e) {
                view.showError("Cleanup error: " + e.getMessage());
            }
        }
    }

    private List<Object> distributeToSlave(List<Slave> slaves, byte[] taskJarBytes, String taskJarClassName, List<Object> parts, String option) throws Exception {
        int numSlaves = slaves.size();
        Object[] results = new Object[numSlaves];
        Thread[] threads = new Thread[numSlaves];

        for (int i = 0; i < numSlaves; i++) {
            final int index = i;
            final Slave slave = slaves.get(i);
            final Object data = parts.get(i);

            threads[index] = new Thread(new Runnable() {
                @Override
                public void run() {
                    view.showMessage("Sending task to slave: " + slave.getSlaveId());
                    results[index] = sendTaskToSlave(slave, taskJarBytes, taskJarClassName, data, option);
                    view.showMessage("Received result from slave: " + slave.getSlaveId());
                }
            });
            threads[index].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        List<Object> resultsList = new ArrayList<>();
        for (Object result : results) {
            resultsList.add(result);
        }

        return resultsList;
    }

    private Object sendTaskToSlave(Slave slave, byte[] taskJarBytes, String taskJarClassName, Object data, String option) {
        Socket socket = null;
        ObjectOutputStream output = null;
        ObjectInputStream input = null;
        try {
            socket = new Socket(slave.getIpAddress(), slave.getPort());
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(socket.getInputStream());

            NetworkMessage message = new NetworkMessage(NetworkMessage.MessageType.TASK);
            message.setTaskJarBytes(taskJarBytes);
            message.setTaskJarClassName(taskJarClassName);
            message.setPayload(data);
            message.addParam("option", option);
            output.writeObject(message);
            output.flush();

            NetworkMessage response = (NetworkMessage) input.readObject();
            if (response.getType() != NetworkMessage.MessageType.PARTIAL_RESULT) {
                view.showError("Invalid response from slave " + slave.getSlaveId() + ": " + response.getType());
                return null;
            }
            return response.getPayload();
        } catch (Exception e) {
            SlaveRegistration.getInstance().removeSlave(slave);
            view.showError("Error communicating with slave " + slave.getSlaveId() + ": " + e.getMessage());
            return null;
        } finally {
            try {
                if (input != null) input.close();
                if (output != null) output.close();
                if (socket != null) socket.close();
            } catch (Exception e) {
                view.showError("Error closing connection to slave " + slave.getSlaveId() + ": " + e.getMessage());
            }
        }
    }

    public void stop() {
        running = false;
    }
}


