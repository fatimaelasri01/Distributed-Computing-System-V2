package server.core;

import java.net.Socket;

import common.protocol.NetworkMessage;
import common.model.Slave;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.SocketTimeoutException;

import server.model.SlaveRegistration;
import server.view.ServerView;
import server.controller.ServerController;

public class SlaveHandler implements Runnable {
    private Socket slaveSocket;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private ServerView view;
    private static final long PING_TIMEOUT = 30000;
    private ServerController controller;

    public SlaveHandler(Socket slaveSocket, ServerView view, ServerController controller) {
        this.slaveSocket = slaveSocket;
        this.view = view;
        this.controller = controller;
    }

    @Override
    public void run() {
        try {
            output = new ObjectOutputStream(slaveSocket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(slaveSocket.getInputStream());

            NetworkMessage message = (NetworkMessage) input.readObject();
            view.showMessage("Received message from slave: " + message.getType());

            if (message.getType() != NetworkMessage.MessageType.REGISTER) {
                NetworkMessage errMsg = new NetworkMessage(NetworkMessage.MessageType.ERROR);
                errMsg.setPayload("Invalid message type. Expected REGISTER, but received: " + message.getType());
                //errMsg.addParam("status", "rejected");
                output.writeObject(errMsg);
                output.flush();
                return;
            }
            String slaveId = message.getParam("slaveId");
            String slaveIp = message.getParam("slaveIp");
            int slavePort = Integer.parseInt(message.getParam("slavePort"));

            view.showMessage("Registering new slave: " + slaveId + " at " + slaveIp + ":" + slavePort);
            Slave newSlave = new Slave(slaveId, slaveIp, slavePort);
            SlaveRegistration.getInstance().registerSlave(newSlave);

            NetworkMessage response = new NetworkMessage(NetworkMessage.MessageType.REGISTER_SUCCESS);
            response.setPayload("Slave registered successfully: " + slaveId);
            //response.addParam("status", "registered");
            output.writeObject(response);
            output.flush();

            long lastConnectionTime = System.currentTimeMillis();
            slaveSocket.setSoTimeout(1000);
            while (controller.isRunning()) {
                try {
                    NetworkMessage msg = (NetworkMessage) input.readObject();
                if (msg.getType() == NetworkMessage.MessageType.PING) {
                    view.showMessage("Received ping from slave: " + slaveId);
                    lastConnectionTime = System.currentTimeMillis();
                }
                } catch (SocketTimeoutException e) {
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastConnectionTime > PING_TIMEOUT) {
                        view.showError("Slave " + slaveId + " timed out. Removing from registry.");
                        SlaveRegistration.getInstance().removeSlave(newSlave);
                        break;
                    }
                }
                
            }
        } catch (Exception e) {
            view.showError("Error in SlaveHandler: " + e.getMessage());
        } finally {
            try {
                if (input != null) input.close();
                if (output != null) output.close();
                if (slaveSocket != null) slaveSocket.close();
            } catch (Exception e) {
                view.showError("Error closing resources in SlaveHandler: " + e.getMessage());
            }
        }
    }
}