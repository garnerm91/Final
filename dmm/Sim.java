package dmm;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
// sim holds the methods for all file operations simulation or not
public class Sim {
     static boolean createMeas(String filename) {
        // first check if the measurement data file exists
        File file = new File(filename);
        if (file.exists()) {
            Main.println(Main.GREEN, "Measurement data file found: " + filename);
        } else {
            Main.println(Main.RED, "Measurement data file not found. Creating a new file: " + filename);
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
                return false;
            }
        }
        return true;
    }
    static void readMeas(String filename) {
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
            Main.println(Main.GREEN, "Total measurements: " + sum);
            Main.println(Main.RESET, "Maximum measurement value: " + max);
            Main.println(Main.RESET, "Minimum measurement value: " + min);
            BR.close();
        } catch (IOException e) {
            System.out.println("Error reading the file: " + e.getMessage());
        }
    }

    static void saveMeas(String filename, String measString) {
        File file = new File(filename);
        try (FileWriter FW = new FileWriter(filename);
                BufferedWriter BW = new BufferedWriter(FW)) {
            BW.write(measString);
            Main.println(Main.GREEN, "Measurements saved to " + filename);
            BW.close();
            FW.close();
        } catch (IOException e) {
            System.out.println("Error writing to the file: " + e.getMessage());
        }
    }


}
