package server.core;

import java.net.ServerSocket;
import java.net.Socket;

import server.view.ServerView;
import server.controller.ServerController;

public class ClientListener implements Runnable {
    private int port;
    private ServerView view;
    private ServerController controller;

    public ClientListener(int port, ServerView view, ServerController controller) {
        this.port = port;
        this.view = view;
        this.controller = controller;
    }

    @Override
    public void run() {
        ServerSocket serverSocket = null;
        try{
            view.showMessage("ClientListener listening on port " + port);
            serverSocket = new ServerSocket(port);
            while (controller.isRunning()) {
                Socket clientSocket = serverSocket.accept();
                view.showMessage("New client connected: " + clientSocket.getInetAddress().getHostAddress());
                
                Thread clientHandlerThread = new Thread(new ClientHandler(clientSocket, view));
                clientHandlerThread.setName("ClientHandlerThread-" + clientSocket.getInetAddress().getHostAddress());
                clientHandlerThread.start();
            }
        } catch (Exception e) {
            view.showError("Error in ClientListener: " + e.getMessage());
            controller.stop();
        } finally {
            if (serverSocket != null) {
                try {
                    serverSocket.close();
                } catch (Exception e) {
                    view.showError("Error closing server socket: " + e.getMessage());
                }
            }
        }
    }   
}
