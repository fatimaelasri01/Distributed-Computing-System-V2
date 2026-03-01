package server.core;

import java.net.Socket;

import common.protocol.NetworkMessage;
import common.model.Slave;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import server.model.SlaveRegistration;
import server.view.ServerView;

public class SlaveHandler implements Runnable {
    private Socket slaveSocket;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private ServerView view;

    public SlaveHandler(Socket slaveSocket, ServerView view) {
        this.slaveSocket = slaveSocket;
        this.view = view;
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