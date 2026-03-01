package client.controller;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.io.File;

import client.model.Client;
import client.view.ClientView;

import common.model.Task;
import common.utils.SerializationUtils;
import common.protocol.NetworkMessage;

public class ClientController {

    private ClientView view;
    private Client model;
    private String serverIP;
    private int serverPort;

    // private Socket clientSocket;
    // private ObjectInputStream in;
    // private ObjectOutputStream out;

    public ClientController(ClientView view, Client model, String serverIP, int serverPort) {
        this.view = view;
        this.model = model;
        this.serverIP = serverIP;
        this.serverPort = serverPort;
    }

    // public void connectToServer(String host, int port) {
    //     try {
    //         clientSocket = new Socket(host, port);
    //         out = new ObjectOutputStream(clientSocket.getOutputStream());
    //         in = new ObjectInputStream(clientSocket.getInputStream());
    //         view.showMessage("Connected to server at " + host + ":" + port);
    //     } catch (Exception e) {
    //         view.showError("Failed to connect to server: " + e.getMessage());
    //     }
    // }

    public void submitTask(Task task) {
        
        Socket clientSocket = null;
        ObjectInputStream in = null;
        ObjectOutputStream out = null;
        boolean success = false;
        try {
            String coordinatorClass = task.getCoordinatorClassName();
            String coordinatorJar = task.getCoordinatorJarPath();

            String taskClass = task.getTaskClassName();
            String taskJar = task.getTaskJarPath();
            
            String dataFile = task.getData();

            byte[] coordinatorJarBytes = SerializationUtils.fileToBytes(coordinatorJar);
            byte[] taskJarBytes = SerializationUtils.fileToBytes(taskJar);
            byte[] dataFileByte = SerializationUtils.fileToBytes(dataFile);

            File file = new File(dataFile);
            String fileName = file.getName();

            NetworkMessage message = new NetworkMessage();
            message.setType(NetworkMessage.MessageType.TASK);

            message.setCoordinatorJarClassName(coordinatorClass);
            message.setCoordinatorJarFileName(coordinatorJar);
            message.setCoordinatorJarBytes(coordinatorJarBytes);

            message.setTaskJarClassName(taskClass);
            message.setTaskJarFileName(taskJar);
            message.setTaskJarBytes(taskJarBytes);

            message.setPayload(dataFileByte);

            message.addParam("dataFileName", dataFile);
            message.addParam("slavesNumber", String.valueOf(task.getNumSlaves()));
            message.addParam("option", task.getOption());
            message.addParam("priority", String.valueOf(task.getPriority()));

            clientSocket = new Socket(serverIP, serverPort);
            out = new ObjectOutputStream(clientSocket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(clientSocket.getInputStream());
            out.writeObject(message);
            out.flush();

            NetworkMessage response = (NetworkMessage) in.readObject();
            if (response.getType() == NetworkMessage.MessageType.RESULT) {
                byte[] resultBytes = (byte[]) response.getPayload();
                SerializationUtils.bytesToFile(resultBytes, "result_" + fileName);
                view.showMessage("Task completed successfully. Result saved to: " + "result_" + fileName);
                success = true;  
            }
            else if (response.getType() == NetworkMessage.MessageType.ERROR) {
                String errorMsg = (String) response.getPayload();
                view.showError("Task failed: " + errorMsg);
            } else {
                view.showError("Unexpected response from server.");
            }
        }
        catch (Exception e) {
            view.showError("Failed to submit task: " + e.getMessage());
        }
        finally {
            if (!success) {
                view.showError("Task submission failed. Task will be added to local queue.");
                model.submitTask(task);
            }
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (clientSocket != null) clientSocket.close();
            } catch (Exception e) {
                view.showError("Failed to close connection: " + e.getMessage());
            }
        }
    }

    public Task getTaskInfo() {
        String taskId = "task_" + System.currentTimeMillis();
        String taskClassName = view.getTaskClassName();
        while (taskClassName.isEmpty()) {
            view.showError("Task class name cannot be empty. Please enter a valid class name.");
            taskClassName = view.getTaskClassName();
        }
        String taskJarPath = view.getTaskJarPath();
        while (taskJarPath.isEmpty()) {
            view.showError("Task JAR path cannot be empty. Please enter a valid path.");
            taskJarPath = view.getTaskJarPath();
        }
        String coordinatorClassName = view.getCoordinatorClassName();
        while (coordinatorClassName.isEmpty()) {
            view.showError("Coordinator class name cannot be empty. Please enter a valid class name.");
            coordinatorClassName = view.getCoordinatorClassName();
        }
        String coordinatorJarPath = view.getCoordinatorJarPath();
        while (coordinatorJarPath.isEmpty()) {
            view.showError("Coordinator JAR path cannot be empty. Please enter a valid path.");
            coordinatorJarPath = view.getCoordinatorJarPath();
        }
        String dataFilesPath = view.getDataFilesPath();
        while (dataFilesPath.isEmpty()) {
            view.showError("Data files path cannot be empty. Please enter a valid path.");
            dataFilesPath = view.getDataFilesPath();
        }
        String option = view.getOption();
        while (option.isEmpty()) {
            view.showError("Option cannot be empty. Please enter a valid option.");
            option = view.getOption();
        }
        int slavesNumber = view.getSlavesNumber();
        while (slavesNumber == -1) {
            slavesNumber = view.getSlavesNumber();
        }
        int priority = view.getTaskPriority();
        while (priority == -1) {
            priority = view.getTaskPriority();
        }
        return new Task(taskId, taskClassName, taskJarPath, coordinatorClassName, coordinatorJarPath, dataFilesPath, option, slavesNumber, priority);
    }

    public void start() {
        view.showWelcomeMessage();
        int choix;
        while (true) {
            choix = view.showMenu();
            if (choix == 5) {
                view.showMessage("Exiting application. Goodbye!");
                break;
            }
            else {
                switch (choix) {
                    case 1:
                        Task task = getTaskInfo();
                        if (task != null) {
                            model.submitTask(task);
                            view.showMessage("Task added to queue with ID: " + task.getTaskId());
                        }
                        break;
                    case 2:
                        view.showQueue(model.hasPendingTasks() ? model.getTaskQueue().getAllTasks() : "No tasks in queue.");
                        break;
                    case 3:
                        view.showMessage("Executing next task.");
                        Task nextTask = model.getNextTask();
                        if (nextTask != null) {
                            submitTask(nextTask);
                        } else {
                            view.showError("No tasks in queue.");
                        }
                        break;
                    case 4:
                        view.showMessage("Executing all tasks.");
                        while (model.hasPendingTasks()) {
                            Task t = model.getNextTask();
                            submitTask(t);
                        }
                        break; 
                    default:
                        view.showError("Invalid choice. Please select a valid option.");
                        break;
                }
            }
        }
    }

    // public void disconnect() {
    //     try {
    //         if (in != null) in.close();
    //         if (out != null) out.close();
    //         if (clientSocket != null) clientSocket.close();
    //         view.showMessage("Disconnected from server.");
    //     } catch (Exception e) {
    //         view.showError("Failed to disconnect: " + e.getMessage());
    //     }
    // }  
    
    // public static void main(String[] args) {
    //     ClientView view = new ClientView(new java.util.Scanner(System.in));
    //     Client model = new Client("client1", new TaskQueue(new java.util.PriorityQueue<>()));
    //     ClientController controller = new ClientController(view, model);
    //     controller.connectToServer("localhost", 12345);
    //     controller.run();
    // }


}
