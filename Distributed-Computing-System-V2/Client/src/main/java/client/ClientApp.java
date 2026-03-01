package client;

import java.util.Scanner;

import client.model.TaskQueue;
import client.model.Client;
import client.controller.ClientController;
import client.view.ClientView;


public class ClientApp {
    public static void main(String[] args) {

        while (args.length != 2 || args[0].isEmpty() || args[1].isEmpty()) {
            System.out.println("Usage: java -jar User.jar <IP> <port>");
            return;
        }
        String serverIp = args[0];
        int serverPort;
        try {
            serverPort = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.out.println("Invalid port number. Please enter a valid integer for the port.");
            return;
        }    

        Scanner scanner = new Scanner(System.in);
        ClientView view = new ClientView(scanner);

        TaskQueue taskQueue = new TaskQueue();
        Client client = new Client("client1", taskQueue);

        ClientController controller = new ClientController(view, client, serverIp, serverPort);
        controller.start();
    }
}