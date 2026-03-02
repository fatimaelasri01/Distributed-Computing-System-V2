package server.core;

import server.view.ServerView;
import java.net.ServerSocket;
import java.net.Socket;
import server.controller.ServerController;

public class SlaveListener implements Runnable{
    private int port;
    private ServerView view;
    private ServerController controller;

    public SlaveListener(int port, ServerView view, ServerController controller) {
        this.port = port;
        this.view = view;
        this.controller = controller;
    }

    @Override
    public void run() {
        ServerSocket serverSocket = null;
        try{
            view.showMessage("SlaveListener listening on port " + port);
            serverSocket = new ServerSocket(port);
            while(controller.isRunning()) {
                Socket slaveSocket = serverSocket.accept();
                view.showMessage("New slave connected: " + slaveSocket.getInetAddress().getHostAddress());

                Thread slaveHandlerThread = new Thread(new SlaveHandler(slaveSocket, view, controller));
                slaveHandlerThread.setName("SlaveHandlerThread-" + slaveSocket.getInetAddress().getHostAddress());
                slaveHandlerThread.start();
            }
        } catch (Exception e) {
            view.showError("Error in SlaveListener: " + e.getMessage());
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
