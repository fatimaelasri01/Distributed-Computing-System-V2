package server;

import server.view.ServerView;

import java.net.InetAddress;

import server.controller.ServerController;

public class ServerApp {

    private static ServerView view = new ServerView();
    public static void main(String[] args) {
        if (args.length <2) {
            view.showError("Usage: java ServerApp <portUsers> <portSlaves>");
            return;
        }

        int portClients = Integer.parseInt(args[0]);
        int portSlaves = Integer.parseInt(args[1]);

        try {
            String serverInetAdress = InetAddress.getLocalHost().getHostAddress();
            view.showMessage("Server is starting in address:" + serverInetAdress);
        } catch (Exception e) {
            view.showError("Error getting server address: " + e.getMessage());
        }

        ServerController controller = new ServerController(portClients, portSlaves, view);
        controller.start();
    }
}