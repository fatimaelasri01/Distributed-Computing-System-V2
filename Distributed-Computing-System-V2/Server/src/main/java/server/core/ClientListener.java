package server.core;

import java.net.ServerSocket;
import java.net.Socket;

import server.view.ServerView;

public class ClientListener implements Runnable {
    private int port;
    private ServerView view;;

    public ClientListener(int port, ServerView view) {
        this.port = port;
        this.view = view;
    }

    @Override
    public void run() {
        try{
            view.showMessage("ClientListener listening on port " + port);
            ServerSocket serverSocket = new ServerSocket(port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                view.showMessage("New client connected: " + clientSocket.getInetAddress().getHostAddress());
                
                Thread clientHandlerThread = new Thread(new ClientHandler(clientSocket, view));
                clientHandlerThread.setName("ClientHandlerThread-" + clientSocket.getInetAddress().getHostAddress());
                clientHandlerThread.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }   
}
