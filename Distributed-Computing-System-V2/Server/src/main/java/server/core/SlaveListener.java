package server.core;

import server.view.ServerView;
import java.net.ServerSocket;
import java.net.Socket;

public class SlaveListener implements Runnable{
    private int port;
    private ServerView view;

    public SlaveListener(int port, ServerView view) {
        this.port = port;
        this.view = view;
    }

    @Override
    public void run() {
        try{
            view.showMessage("SlaveListener listening on port " + port);
            ServerSocket serverSocket = new ServerSocket(port);
            while(true) {
                Socket slaveSocket = serverSocket.accept();
                view.showMessage("New slave connected: " + slaveSocket.getInetAddress().getHostAddress());

                Thread slaveHandlerThread = new Thread(new SlaveHandler(slaveSocket, view));
                slaveHandlerThread.setName("SlaveHandlerThread-" + slaveSocket.getInetAddress().getHostAddress());
                slaveHandlerThread.start();
            }

        } catch (Exception e) {
            view.showError("Error in SlaveListener: " + e.getMessage());
        }
    }
}
