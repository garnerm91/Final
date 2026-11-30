package dmm;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class Main {
    // define colors
    static final String RESET = "\u001B[0m";
    static final String RED = "\u001B[31m";
    static final String GREEN = "\u001B[32m";
    static final String cyan = "\u001B[36m";
    static final String BOLD = "\u001B[1m";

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
            println(RESET, "2. Hardware Measurement Placeholder");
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
                    // Call the simulation method
                    simulateMeas();
                    break;
                case 2:
                    // Call the hardware measurement placeholder method
                    System.out.println("Hardware Measurement Placeholder...");
                    break;
                case 3:
                    About.show();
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
    static void simulateMeas() {
        // first check if the measurement data file exists
        String filename = "measurement_data.txt";
        File file = new File(filename);
        if (file.exists()) {
            println(GREEN, "Measurement data file found: " + filename);
        } else {
            println(RED, "Measurement data file not found. Creating a new file: " + filename);
            try (FileWriter FW = new FileWriter(filename);
                    BufferedWriter BW = new BufferedWriter(FW)) {
                Random rand = new Random();
                double measVal;
                for (int i = 1; i <= 5; i++) {
                    measVal = rand.nextDouble() * 100; // Generate a random measurement value between 0 and 100
                    measVal = Math.round(measVal * 100.0) / 100.0; // Round to 2 decimal places to make it easier to
                                                                   // read
                    BW.write("Voltage : " + measVal + System.lineSeparator());
                }
                System.out.println("Default measurement data written to " + filename);
                BW.close();
                FW.close();
            } catch (IOException e) {
                System.out.println("Error creating or writing to the file: " + e.getMessage());
                return;
            }
        }
        // Read and display the contents of the measurement data file
        int sum = 0;
        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;
        try (BufferedReader BR = new BufferedReader(new java.io.FileReader(filename))) {
            String line;
            System.out.println("Measurement Data:");
            while ((line = BR.readLine()) != null) {
                System.out.println(line);
                String[] tokens = line.split(" ");
                max = Math.max(max, Double.parseDouble(tokens[tokens.length - 1]));
                min = Math.min(min, Double.parseDouble(tokens[tokens.length - 1]));
                sum++;
            }
            println(GREEN, "Total measurements: " + sum);
            println(RESET, "Maximum measurement value: " + max);
            println(RESET, "Minimum measurement value: " + min);
            BR.close();
        } catch (IOException e) {
            System.out.println("Error reading the file: " + e.getMessage());
        }
    }

    // boilerplate code
    static void println(String color, String text) {
        System.out.println(color + text + RESET);
    }

    public static void newLine() {
        System.out.println();
    }
}