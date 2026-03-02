package server.controller;

import server.view.ServerView;

import server.core.ClientListener;
import server.core.Dispatcher;
import server.core.SlaveListener;
import server.model.TaskManager;
import server.model.SlaveRegistration;

public class ServerController {

    private int portClients;
    private int portSlaves;
    private Dispatcher dispatcher;
    private ServerView view;
    private Thread clientListenerThread;
    private Thread slaveListenerThread;
    private volatile boolean running = true;

    public ServerController(int portClients, int portSlaves, ServerView view) {
        this.portClients = portClients;
        this.portSlaves = portSlaves;
        this.view = view;
    }

    public void start() {
        view.showMessage("Starting server on ports: Users - " + portClients + ", Slaves - " + portSlaves);
        try {
            TaskManager.init(view);
            SlaveRegistration.init(view);

            clientListenerThread = new Thread(new ClientListener(portClients, view, this));
            clientListenerThread.setName("ClientListenerThread");
            clientListenerThread.start();

            dispatcher = new Dispatcher(view, this);
            Thread dispatcherThread = new Thread(dispatcher);
            dispatcherThread.setName("DispatcherThread");
            dispatcherThread.setDaemon(true);
            dispatcherThread.start();

            slaveListenerThread = new Thread(new SlaveListener(portSlaves, view, this));
            slaveListenerThread.setName("SlaveListenerThread");
            slaveListenerThread.setDaemon(true);
            slaveListenerThread.start();

            view.showMessage("server wait for connection ..");
        } catch (Exception e) {
            view.showError("Error starting server: " + e.getMessage());
            stop();
        }
    }

    public void stop() {
        running = false;
        if (dispatcher != null) {
            dispatcher.stop();
        }
        if (clientListenerThread != null && clientListenerThread.isAlive()) {
            clientListenerThread.interrupt();
        }
        if (slaveListenerThread != null && slaveListenerThread.isAlive()) {
            slaveListenerThread.interrupt();
        }
        view.showMessage("Server stopped");
    }

    public boolean isRunning() {
        return running;
    }
}
