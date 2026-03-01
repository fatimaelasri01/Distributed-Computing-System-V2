package server.core;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import common.protocol.NetworkMessage;
import server.model.TaskRequest;
import server.view.ServerView;
import server.model.TaskManager;


public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private ObjectInputStream input;
    private ObjectOutputStream output;

    private ServerView view;

    public ClientHandler(Socket clientSocket, ServerView view) {
        this.clientSocket = clientSocket;
        this.view = view;
    }
    
    @Override
    public void run() { 
        try {
            output = new ObjectOutputStream(clientSocket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(clientSocket.getInputStream());

            NetworkMessage message = (NetworkMessage) input.readObject();
            view.showMessage("Received message from client: " + message.getType());

            if (message.getType() != NetworkMessage.MessageType.TASK) {
                NetworkMessage errMsg = new NetworkMessage(NetworkMessage.MessageType.ERROR);
                errMsg.setPayload("Invalid message type. Expected TASK, but received: " + message.getType());
                output.writeObject(errMsg);
                output.flush();
                return;
            }

            String priorityStr = message.getParam("priority");
            int priority = (priorityStr != null) ? Integer.parseInt(priorityStr) : 5;
            String taskId = "task-" + System.currentTimeMillis()+"-" + clientSocket.getInetAddress();

            TaskRequest request = new TaskRequest(taskId, message, clientSocket,priority);
            NetworkMessage response = processTask(request);

            output.writeObject(response);
            output.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try {
                if (input != null) input.close();
                if (output != null) output.close();
                if (clientSocket != null) clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private NetworkMessage processTask(TaskRequest request) { 
        view.showMessage("processing task " + request.getTaskId() + " with priority " + request.getPriority());

        TaskManager.getInstance().submitTaskRequest(request);
        
        Object result = request.waitForResult();
        NetworkMessage response;

        if (request.getError() != null) {
            view.showError("Error processing task " + request.getTaskId() + ": " + request.getError());
            response = new NetworkMessage(NetworkMessage.MessageType.ERROR);
            response.setPayload("Error : " + request.getError());
            return response;
        } else {
            view.showMessage("Task " + request.getTaskId() + " completed with result: " + result);
            response = new NetworkMessage(NetworkMessage.MessageType.RESULT);
            response.setPayload(result);
        }

        return response;
    }
}