import java.io.*;
import java.util.*;

class Train {
    int trainNo;
    String trainName;

    Train(int trainNo, String trainName) {
        this.trainNo = trainNo;
        this.trainName = trainName;
    }
}

public class OnlineReservationSystem {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Train> trains = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        loadTrains();

        while (true) {
            System.out.println("\n===== ONLINE RESERVATION SYSTEM =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    registerUser();
                    break;
                case 2:
                    if (loginUser()) {
                        userMenu();
                    }
                    break;
                case 3:
                    System.exit(0);
            }
        }
    }

    // ================= LOAD TRAIN DATA =================
    static void loadTrains() throws Exception {
        BufferedReader br = new BufferedReader(new FileReader("trains.txt"));
        String line;
        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");
            trains.add(new Train(Integer.parseInt(data[0]), data[1]));
        }
        br.close();
    }

    // ================= REGISTER =================
    static void registerUser() throws Exception {
        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        String password = maskPassword("Enter Password: ");

        BufferedWriter bw = new BufferedWriter(new FileWriter("users.txt", true));
        bw.write(username + "," + password);
        bw.newLine();
        bw.close();

        System.out.println("Registration Successful!");
    }

    // ================= LOGIN =================
    static boolean loginUser() throws Exception {
        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        String password = maskPassword("Enter Password: ");

        BufferedReader br = new BufferedReader(new FileReader("users.txt"));
        String line;

        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");
            if (data[0].equals(username) && data[1].equals(password)) {
                System.out.println("Login Successful!");
                br.close();
                return true;
            }
        }

        br.close();
        System.out.println("Invalid Credentials!");
        return false;
    }

    // ================= PASSWORD MASKING =================
    static String maskPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] passwordArray = console.readPassword(prompt);
            return new String(passwordArray);
        } else {
            System.out.print(prompt);
            return sc.nextLine();
        }
    }

    // ================= USER MENU =================
    static void userMenu() throws Exception {
        while (true) {
            System.out.println("\n1. Make Reservation");
            System.out.println("2. Cancel Reservation");
            System.out.println("3. Logout");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    makeReservation();
                    break;
                case 2:
                    cancelReservation();
                    break;
                case 3:
                    return;
            }
        }
    }

    // ================= MAKE RESERVATION =================
    static void makeReservation() throws Exception {

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.println("Available Trains:");
        for (Train t : trains) {
            System.out.println(t.trainNo + " - " + t.trainName);
        }

        System.out.print("Enter Train Number: ");
        int trainNo = sc.nextInt();
        sc.nextLine();

        String trainName = "";
        for (Train t : trains) {
            if (t.trainNo == trainNo) {
                trainName = t.trainName;
            }
        }

        System.out.print("Enter Class Type: ");
        String classType = sc.nextLine();

        System.out.print("Enter Date: ");
        String date = sc.nextLine();

        System.out.print("From: ");
        String from = sc.nextLine();

        System.out.print("To: ");
        String to = sc.nextLine();

        int pnr = new Random().nextInt(9000) + 1000;

        BufferedWriter bw = new BufferedWriter(new FileWriter("reservations.txt", true));
        bw.write(pnr + "," + name + "," + trainNo + "," + trainName + "," +
                classType + "," + date + "," + from + "," + to);
        bw.newLine();
        bw.close();

        System.out.println("Reservation Successful! Your PNR: " + pnr);
    }

    // ================= CANCEL =================
    static void cancelReservation() throws Exception {
        System.out.print("Enter PNR: ");
        String pnr = sc.nextLine();

        File inputFile = new File("reservations.txt");
        File tempFile = new File("temp.txt");

        BufferedReader br = new BufferedReader(new FileReader(inputFile));
        BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile));

        String line;
        boolean found = false;

        while ((line = br.readLine()) != null) {
            if (line.startsWith(pnr + ",")) {
                found = true;
                System.out.println("Reservation Cancelled!");
                continue;
            }
            bw.write(line);
            bw.newLine();
        }

        br.close();
        bw.close();

        inputFile.delete();
        tempFile.renameTo(inputFile);

        if (!found)
            System.out.println("PNR Not Found!");
    }
}