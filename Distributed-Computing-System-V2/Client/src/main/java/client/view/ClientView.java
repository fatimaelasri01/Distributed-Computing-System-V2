package client.view;

import java.util.Scanner;

public class ClientView {

    private Scanner scanner;
    public ClientView (Scanner scanner) {
        this.scanner = scanner;
    }

    public void showWelcomeMessage() {
        System.out.println("/////////////////////////////////////////////////");
        System.out.println("Welcome to CLIENT - Distributed Computing System");
        System.out.println("/////////////////////////////////////////////////");
    }

    public int showMenu() {
        System.out.println("=== Menu ===");
        System.out.println("Choisir une option svp:");
        System.out.println("1. Soumettre une tâche");
        System.out.println("2. Voir la file d'attente");
        System.out.println("3. Executer la tache suivante");
        System.out.println("4. Exécuter toutes les tâches");
        System.out.println("5. Quitter");
        System.out.print("Votre choix: ");
        String input = scanner.nextLine();
        try {
            int choix = Integer.parseInt(input);
            if (choix < 1 || choix > 5) {
                System.out.println("Choix invalide. Veuillez entrer un nombre entre 1 et 5.");
                return -1; 
            }
            return choix;
        } catch (NumberFormatException e) {
            System.out.println("Entrée invalide. Veuillez entrer un nombre.");
            return -1; 
        }
    }

    public String getCoordinatorClassName() {
        System.out.print("Entrez le nom de la classe principale du JAR master: ");
        return scanner.nextLine();
    }

    public String getCoordinatorJarPath() {
        System.out.print("Entrez le chemin du JAR master pour decouper et reconstruire le fichier: ");
        return scanner.nextLine();
    }

    public int getSlavesNumber() {
        System.out.print("Entrez le nombre de slaves : ");
        String input = scanner.nextLine();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Entrée invalide. Veuillez entrer un nombre.");
            return -1;
        }
    }

    public String getTaskClassName() {
        System.out.print("Entrez le nom de la classe principale du JAR task: ");
        return scanner.nextLine();
    }

    public String getTaskJarPath() {
        System.out.print("Entrez le chemin du JAR task pour executer la tache: ");
        return scanner.nextLine();
    }



    public String getOption() {
        System.out.print("Entrez l'option à exécuter : ");
        return scanner.nextLine();
    }

    public String getDataFilesPath() {
        System.out.print("Entrez le chemin de fichier des données : ");
        return scanner.nextLine();
    }

    public int getTaskPriority() {
        System.out.print("Entrez la priorité de la tâche (1-10, 1 étant la plus haute): ");
        String input = scanner.nextLine();
        try {
            int priority = Integer.parseInt(input);
            if (priority < 1 || priority > 10) {
                System.out.println("Priorité invalide. Veuillez entrer un nombre entre 1 et 10.");
                return -1; 
            }
            return priority;
        } catch (NumberFormatException e) {
            System.out.println("Entrée invalide. Veuillez entrer un nombre.");
            return -1; 
        }
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showError(String error) {
        System.err.println("Erreur: " + error);
    }

    public void showQueue(String queueInfo) {
        System.out.println("=== File d'attente des tâches ===");
        System.out.println(queueInfo);
    }

    // public static void main(String[] args) {
    //     Scanner scanner = new Scanner(System.in);
    //     ClientView view = new ClientView(scanner);
    //     view.showWelcomeMessage();
    //     int choix = view.showMenu();
    //     System.out.println("Vous avez choisi l'option: " + choix);
    //     if (choix == 1) {
    //         String masterJarPath = view.getMasterJarPath();
    //         int slavesNumber = view.getSlavesNumber();
    //         String slaveJarPath = view.getSlaveJarPath();
    //         String option = view.getOption();
    //         String dataFilesPath = view.getDataFilesPath();
    //         int taskPriority = view.getTaskPriority();
    //         System.out.println("Master JAR: " + masterJarPath);
    //         System.out.println("Nombre de slaves: " + slavesNumber);
    //         System.out.println("Slave JAR: " + slaveJarPath);
    //         System.out.println("Option: " + option);
    //         System.out.println("Chemin des fichiers de données: " + dataFilesPath);
    //         System.out.println("Priorité de la tâche: " + taskPriority);
    //     }
    // }

}