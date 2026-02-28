package slaves;

import slaves.model.SlaveWorker;
import slaves.view.SlaveView;
import slaves.controller.SlaveController;

import java.net.InetAddress;

import common.model.Slave;

public class SlaveApp {
    public static void main(String[] args) {
        if (args.length != 3 || args[0].isEmpty() || args[1].isEmpty() || args[2].isEmpty()) {
            System.out.println("Usage: java -jar Slave.jar <masterIP> <masterSlavesPort> <slavePort>");
            return;
        }
        String masterIp = args[0];
        int masterPort;
        int slavePort;
        try {
            masterPort = Integer.parseInt(args[1]);
            slavePort = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            System.out.println("Invalid port number. Please enter valid integers for the ports.");
            return;
        }

        try {
            String slaveId = "slave-" + slavePort; // Generate a unique slave ID based on the port
            String slaveInetAddress = InetAddress.getLocalHost().getHostAddress();
            Slave slave = new Slave(slaveId, slaveInetAddress, slavePort);
            SlaveWorker model = new SlaveWorker(slave, masterIp, masterPort);
            SlaveView view = new SlaveView();
            SlaveController controller = new SlaveController(view, model);
            controller.start();
        } catch (Exception e) {
            System.out.println("Failed to start slave: " + e.getMessage());
        }
    }
}