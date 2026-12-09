package dmm;

import java.util.Scanner;
import java.io.IOException;
import java.lang.Thread;


public class Main {
    // define colors
    static final String RESET = "\u001B[0m";
    static final String RED = "\u001B[31m";
    static final String GREEN = "\u001B[32m";
    static final String cyan = "\u001B[36m";
    static final String BOLD = "\u001B[1m";
    //define other statics
    static final int port = 5025; // Keysight defined
    static final int timeM = 1000; 

    /**
     * @param args
     */
    public static void main(String[] args) {
        boolean exit = false;
        Scanner scanner = new Scanner(System.in);
        Instrument siminst = new siminst(); // example of polymorphism, siminst is a subclass of Instrument, but we can use it as an Instrument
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
                   try {siminst.openCon("192.168.1.100", 5025);} 
                   catch (IOException e) { 
                    // do nothing its a sim so it will always work
                   }
                    // this is in the siminst class and uses the opencon method it opens the socket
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
                            realMeas(port, ip, scanner); // port is defined by the instrument This is in the main class and calls the realMeas method below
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
    static void realMeas(int port, String ip, Scanner scanner) {
        String measString = "";
        keysight instrument = new keysight();
        try {
            instrument.openCon(ip, port);// this is in the intrument class using the opencon method it opens the socket
            println(GREEN, "Connection established with the instrument at " + ip + ":" + port);
            String response = instrument.getIDN();
            println(GREEN, "Instrument response: " + response);
            if (instrument.correctDMM(response)) {
                println(RESET, "Instrument model verified. Enter a character to measure (V)olts, (R)esistance or (C)urrent?"); // really should be I for current but oh well
                char Mtype = scanner.next().toUpperCase().charAt(0);
                println(RESET, "Enter the number of measurements to take:");
                int Mcount = getPositiveIntegerInput(scanner);
                if (Mtype == 'V' || Mtype == 'R' || Mtype == 'C') {
                    println(RESET, "Taking " + Mcount + " measurements...");
                    for (int i = 0; i < Mcount; i++) {
                        String measResponse = "";
                        switch (Mtype) {
                            case 'V':
                                measResponse = instrument.MeasVolt();
                                measString += "Voltage " + ": " + measResponse + System.lineSeparator();
                                break;
                            case 'R':
                                measResponse = instrument.MeasRes();
                                measString += "Resistance " + ": " + measResponse + System.lineSeparator();   
                                break;
                            case 'C':
                                measResponse = instrument.MeasCurr();
                                measString += "Current " + ": " + measResponse + System.lineSeparator();
                                break;
                        }
                        
                        println(GREEN, "Measurement " + (i + 1) + ": " + measResponse);
                        try {
                            Thread.sleep(timeM);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                   println(RESET, "Saving measurements to measurement_data.txt...");
                    Sim.saveMeas("Real_data.txt", measString); // this is in the sim class and uses the saveMeas method
                } else {
                    println(RED, "Invalid measurement type. Please enter V, R, or C.");
                }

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