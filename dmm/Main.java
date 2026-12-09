package dmm;

import java.util.Scanner;
import java.io.IOException;


public class Main {
    // define colors
    static final String RESET = "\u001B[0m";
    static final String RED = "\u001B[31m";
    static final String GREEN = "\u001B[32m";
    static final String cyan = "\u001B[36m";
    static final String BOLD = "\u001B[1m";
    //define other statics
    static final int port = 5025; // default port for the Keysight 34461A DMM


    /**
     * @param args
     */
    public static void main(String[] args) {
        boolean exit = false;
        Scanner scanner = new Scanner(System.in);

        println(cyan, "==================================================");
        println(BOLD + cyan, " Keysight 34461A DMM Measurement");
        println(cyan, "==================================================");
        while (!exit) {
            newLine();
            println(RESET, "Main menu:");
            println(RESET, "1. Simulate Measurement");
            println(RESET, "2. Hardware Measurement");
            println(RESET, "3. About");
            println(RESET, "4. Exit");
            println(RESET, "Enter your choice (1-4): ");
            while (!scanner.hasNextInt()) { // Check if the input is an integer to avoid InputMismatchException
                String word = scanner.next();
                System.err.println(word + " is not an integer. Enter a valid integer:");
            }
            int choice = scanner.nextInt();
            switch (choice) {
                case 1:
                    // Call the methodes frome the sim class. passing the filename to allow this to change.
                    if (Sim.createMeas("measurement_data.txt")) {
                        Sim.readMeas("measurement_data.txt");
                    } else {
                        println(RED, "Failed to create or read the measurement data file.");
                    }
                    break;
                case 2:
                    println(RESET, "enter the IP address of the instrument");
                    while (true) {
                        String ip = scanner.next();
                        if (isvalidv4(ip)) {
                            realMeas(port, ip); // port is defined by the instrument This is in the main class and calls the realMeas method below
                            break;
                        } else {
                            println(RED, "Invalid IP address format. Please enter a valid IPv4 address:");
                        }
                    }
                    break;
                case 3:
                    About.show(); // this is in the about class and uses the show method
                    break;
                case 4:
                    exit = true;
                    System.out.println("Exiting the application. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 4.");
            }
            newLine();
        }
        scanner.close();
    }

    // main functions
    static void realMeas(int port, String ip) {
        keysight instrument = new keysight(); // this is in the intrument class and creates a new instance of the keysight class
        try {
            instrument.openCon(ip, port);// this is in the intrument class using the opencon method it opens the socket
            println(GREEN, "Connection established with the instrument at " + ip + ":" + port);
            String response = instrument.getIDN();
            println(GREEN, "Instrument response: " + response);
            if (instrument.correctDMM(response)) {
                println(RESET, "Instrument model verified. measure volts, resistance or current?");
            } else {
                println(RED, "Instrument model mismatch. Expected: 34461A");
            }
        } catch (IOException e) {
            println(RED, "Error: Unable to connect to the instrument at " + ip + ":" + port);
            println(RED, "Exception message: " + e.getMessage());
        } finally {
            instrument.closeCon(); // this is in the intrument class using the closecon method it closes the socket
        }
    }
    
    // helper functions
    // IP address validation method
    static boolean isvalidv4(String ip){
        if (ip == null || ip.isEmpty()) return false;
        String[] parts = ip.split("\\.");
        if (parts.length != 4) return false;
        for (String part : parts) {
            try {
                int num = Integer.parseInt(part);
                if (num < 0 || num > 255) return false;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }
    //postive integer validation method
    static int getPositiveIntegerInput(Scanner scanner) {
        while (true) {
            if (scanner.hasNextInt()) {
                int input = scanner.nextInt();
                if (input > 0) {
                    return input;
                } else {
                    System.out.println("Please enter a positive integer:");
                }
            } else {
                String word = scanner.next();
                System.err.println(word + " is not an integer. Enter a valid positive integer:");
            }
        }
    }
    //postive double validation method
    static double getPositiveDoubleInput(Scanner scanner) {
        while (true) {
            if (scanner.hasNextDouble()) {
                double input = scanner.nextDouble();
                if (input > 0) {
                    return input;
                } else {
                    System.out.println("Please enter a positive number:");
                }
            } else {
                String word = scanner.next();
                System.err.println(word + " is not a number. Enter a valid positive number:");
            }
        }
    }

    static void println(String color, String text) {
        System.out.println(color + text + RESET);
    }

    public static void newLine() {
        System.out.println();
    }
}