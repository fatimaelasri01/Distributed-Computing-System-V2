package server.model;

import java.util.ArrayList;
import java.util.List;

import common.model.Slave;
import server.view.ServerView;

public class SlaveRegistration {
    private static volatile SlaveRegistration instance;
    private List<Slave> registeredSlaves;
    private ServerView view;

    private SlaveRegistration(ServerView view) {
        this.view = view;
        this.registeredSlaves = new ArrayList<>();
    }

    public static void init(ServerView view) {
        if (instance == null) {
            synchronized (SlaveRegistration.class) {
                if (instance == null) {
                    instance = new SlaveRegistration(view);
                }
            }
        }

    }

    public static SlaveRegistration getInstance() {
        if (instance == null) {
            throw new IllegalStateException("SlaveRegistration not initialized.");
        }
        return instance;
    }

    public synchronized void registerSlave(Slave slave) {
        registeredSlaves.add(slave);
        view.showMessage("New slave registered: " + slave.getSlaveId() + " at " + slave.getIpAddress() + ":" + slave.getPort());
        view.showMessage("Total registered slaves: " + getRegisteredSlaveCount() + ", Available slaves: " + getAvailableSlaveCount());

        notifyAll();
    }

    public synchronized List<Slave> getAvailableSlaves(int requiredSlaves) {
        if (registeredSlaves.size() < requiredSlaves) {
            view.showMessage("Not enough slaves available. Required: " + requiredSlaves + ", Registered: " + registeredSlaves.size());
            return null;
        }

        while (getAvailableSlaveCount() < requiredSlaves) {
            try {
                view.showMessage("Waiting for slaves to register... Required: " + requiredSlaves + ", Registered: " + registeredSlaves.size());
                this.wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                view.showError("Slave retrieval interrupted: " + e.getMessage());
                return new ArrayList<>();
            }
            if (registeredSlaves.size() < requiredSlaves) {
                view.showMessage("Still not enough slaves available. Required: " + requiredSlaves + ", Registered: " + registeredSlaves.size());
                return null;
            }
        }
        List<Slave> availableSlaves = new ArrayList<>();
        int count = 0, found = 0;
        while(!registeredSlaves.isEmpty() && found < requiredSlaves) {
            if (registeredSlaves.get(count).isAvailable()) {
                registeredSlaves.get(count).setAvailable(false);
                availableSlaves.add(registeredSlaves.get(count));
                count++;
                found++;
            } else {
                count++;
            }
        }
        return availableSlaves;
    }

    public synchronized void releaseSlaves(List<Slave> slaves) {
        for (Slave slave : slaves) {
            slave.setAvailable(true);
        }
        view.showMessage("Slaves released: " + slaves.size() + ". Total registered slaves: " + getRegisteredSlaveCount());
        notifyAll();
    }

    public synchronized int getRegisteredSlaveCount() {
        return this.registeredSlaves.size();
    }

    public synchronized List<Slave> getRegisteredSlaves() {
        return new ArrayList<>(this.registeredSlaves);
    }

    public synchronized int getAvailableSlaveCount() {
        int count = 0;
        for (Slave slave : this.registeredSlaves) {
            if (slave.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public synchronized void removeSlave(Slave slave) {
        registeredSlaves.remove(slave);
        view.showMessage("Slave removed: " + slave.getSlaveId() + ". Total registered slaves: " + getRegisteredSlaveCount());
        notifyAll();
    }
}
