package slaves.view;

public class SlaveView {

    public void showWelcomeMessage(String slaveId, int port) {
        System.out.println("=============================================================");
        System.out.println("Welcome to SLAVE " + slaveId + " - Distributed Computing System");
        System.out.println("Listening on port: " + port);
        System.out.println("=============================================================");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showError(String errorMessage) {
        System.err.println("Error: " + errorMessage);
    }

    public void showRegistrationSuccess(String masterIp, int masterPort) {
        System.out.println("Successfully registered with the master server at IP: " + masterIp + ", Port: " + masterPort);
    }

    public void showRegistrationFailure(String errorMessage, String masterIp, int masterPort) {
        System.err.println("Failed to register with the master server at IP: " + masterIp + ", Port: " + masterPort + ". Error: " + errorMessage);
    }

    public void showListeningMessage(int port) {
        System.out.println("Slave is now listening for tasks on port: " + port);
    }

    public void showTaskReceived() {
        System.out.println("Received new task from master. Starting execution...");
    }

    public void showTaskCompleted() {
        System.out.println("Task execution completed. Sending results back to master...");
    }


}   