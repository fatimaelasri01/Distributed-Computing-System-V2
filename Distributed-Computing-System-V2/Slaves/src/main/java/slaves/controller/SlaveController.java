package slaves.controller;

import slaves.view.SlaveView;

import java.net.ServerSocket;
import java.net.Socket;

import common.protocol.NetworkMessage;

import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;

import slaves.model.SlaveWorker;

public class SlaveController {
    private SlaveView view;
    private SlaveWorker worker;
    Socket socket = null;
    private ObjectOutputStream out = null; 
    boolean success = false;

    public SlaveController(SlaveView view, SlaveWorker worker) {
        this.view = view;
        this.worker = worker;
    }

    public boolean registerWithMaster() {
        ObjectInputStream in = null;
        try {
            socket = new Socket(worker.getMasterIp(), worker.getMasterPort());
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            NetworkMessage registrationMessage = new NetworkMessage();
            registrationMessage.setType(NetworkMessage.MessageType.REGISTER);
            registrationMessage.addParam("slaveId", worker.getSlaveId());
            registrationMessage.addParam("slaveIp", worker.getSlaveIp());
            registrationMessage.addParam("slavePort", worker.getSlavePort() + "");
            out.writeObject(registrationMessage);
            out.flush();
            NetworkMessage response = (NetworkMessage) in.readObject();
            if (response.getType() == NetworkMessage.MessageType.REGISTER_SUCCESS) {
                view.showRegistrationSuccess(worker.getMasterIp(), worker.getMasterPort());
                success = true;
                return true;
            } else {
                view.showRegistrationFailure("error message from master", worker.getMasterIp(), worker.getMasterPort());
                return false;
            }
        }catch (Exception e) {
            view.showRegistrationFailure(e.getMessage(), worker.getMasterIp(), worker.getMasterPort());
            return false;
        } finally {
            try {
                if (!success && out != null) out.close();
                if (!success && socket != null) socket.close();
            } catch (Exception e) {
                view.showError("Failed to close connection: " + e.getMessage());
            }
        }
    }

    public void handeleTask(Socket socket) {
        ObjectOutputStream out = null;
        ObjectInputStream in = null;

        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            NetworkMessage taskMessage = (NetworkMessage) in.readObject();
            if (taskMessage.getType() == NetworkMessage.MessageType.TASK) 
            {
                byte[] taskJarBytes = taskMessage.getTaskJarBytes();
                String taskJarClassName = taskMessage.getTaskJarClassName();
                Object data = taskMessage.getPayload();
                String option = taskMessage.getParam("option");

                view.showTaskReceived();

                Object result = worker.executeTask(taskJarBytes, taskJarClassName, data, option);

                view.showTaskCompleted();

                NetworkMessage resultMessage = new NetworkMessage();
                resultMessage.setType(NetworkMessage.MessageType.PARTIAL_RESULT);
                resultMessage.setPayload(result);
                out.writeObject(resultMessage);
                out.flush();
            }
            else {
                view.showError("Received unknown message type from master.");
                return;
            }
        } catch (Exception e) {
            view.showError("Error handling task: " + e.getMessage());
            try {
                if (out != null) {
                    NetworkMessage errorMessage = new NetworkMessage();
                    errorMessage.setType(NetworkMessage.MessageType.ERROR);
                    errorMessage.setPayload(e.getMessage());
                    out.writeObject(errorMessage);
                    out.flush();
                }
            } catch (Exception ex) {
                view.showError("Failed to send error message to master: " + ex.getMessage());
            }
        } finally {
            try {
                if (out != null) out.close();
                if (in != null) in.close();
                if (socket != null) socket.close();
            } catch (Exception e) {
                view.showError("Failed to close connection: " + e.getMessage());
            }
        }
    }

    public void startListening() {
        ServerSocket serverSocket = null;
        try {
            serverSocket = new ServerSocket(worker.getSlavePort());
            view.showListeningMessage(worker.getSlavePort());
            while (true) {
                Socket socket = serverSocket.accept();
                handeleTask(socket);
            }
        }catch (Exception e) {
            view.showError("Error starting slave server: " + e.getMessage());
        } finally {
            try {
                if (serverSocket != null) serverSocket.close();
            } catch (Exception e) {
                view.showError("Failed to close server socket: " + e.getMessage());
            }
        }
    }


    public void startHeartbeat() {
        new Thread(() -> {
            try {
                while (true) {
                    Thread.sleep(5000);
                    NetworkMessage ping = new NetworkMessage(NetworkMessage.MessageType.PING);
                    out.writeObject(ping);
                    out.flush();
                    view.showMessage("Sent PING to master");
                }
            } catch (Exception e) {
                view.showError("Heartbeat failed: " + e.getMessage());
            }
        }).start();
    }

    public void start() {
        view.showWelcomeMessage(worker.getSlaveId(), worker.getSlavePort());
        if (registerWithMaster()) {
            startHeartbeat();
            startListening();
        } else {
            view.showError("Failed to register with master. Slave will not start.");
        }
    }
}