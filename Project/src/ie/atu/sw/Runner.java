// Runner.java - where the main application logic is
package ie.atu.sw;

import java.util.Scanner;
import java.io.IOException;

public class Runner {
    // Used to repeat elements like "=====". Used as a visual separator.
    // Helper method to repeat a string. Using StringBuilder for efficiency.
    private static String repeat(String str, int times) {
        StringBuilder sb = new StringBuilder(); // Using StringBuilder for efficiency
        for (int i = 0; i < times; i++) { // Append the string 'times' times
            sb.append(str);
        }
        return sb.toString(); // Convert StringBuilder to String and return
    }

    // Main method to run the application
    public static void main(String[] args) {
        // Create a scanner for user input
        Scanner scanner = new Scanner(System.in);
        LookUpTable table = null; // holds the lookup table for terms and codes
        TextProcessor processor = null; // Encryption and decryption logic

        try {
            // Prompts user to enter the path to the encoding file
            System.out.print("Enter path to encoding file (e.g., tokens.csv): ");
            String encodingFile = scanner.nextLine();

            table = new LookUpTable(15000); // Capacity can be adjusted as needed
            table.loadFromFile(encodingFile); // loads the encoding file into the lookup table

            processor = new TextProcessor(table); // Initializes the TextProcessor with the loaded lookup table

        } catch (IOException e) {
            // Handles any IO exceptions that occur while loading the encoding file e.g file not found
            System.out.println("Error loading dictionary: " + e.getMessage());
            scanner.close(); // Closes the scanner to prevent resource leaks
            return; // Exits the application if the encoding file cannot be loaded
        }

        // Main menu loop
        while (true) {
            // Displays the main menu options with visual separators from the repeat method
            System.out.println("\n" + repeat("=", 40));
            System.out.println("TEXT ENCRYPTION/DECRYPTION SYSTEM");
            System.out.println(repeat("=", 40));
            System.out.println("1. Encrypt text file");
            System.out.println("2. Decrypt text file");
            System.out.println("3. Encrypt single message");
            System.out.println("4. Decrypt single message");
            System.out.println("5. Exit");
            System.out.println(repeat("=", 40));
            System.out.print("Choose an option (1-5): ");
            // Reads user input for menu choice
            String choice = scanner.nextLine(); // Stores the user's choice

            try {
                // Switch case to handle user choices
                switch (choice) {
                    case "1": // Encrypts a text file
                        encryptFileOption(scanner, processor); // Calls method to handle file encryption
                        break;
                    case "2": // Decrypts a text file
                        decryptFileOption(scanner, processor);
                        break;
                    case "3": // Encrypts a single message
                        encryptMessageOption(scanner, processor);
                        break;
                    case "4": // Decrypts a single message. Useful for testing individual words to check accuracy.
                        decryptMessageOption(scanner, processor);
                        break;
                    case "5": // Exits the application
                        System.out.println("Goodbye!");
                        scanner.close(); // Closes the scanner to prevent resource leaks
                        return;
                    default: // Handles invalid choices
                        System.out.println("Invalid choice. Please enter 1-5.");
                }
            } catch (Exception e) { // Catches any exceptions that occur during processing e.g. file not found, IO errors
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // Methods to handle each of the menu options above

    private static void encryptFileOption(Scanner scanner, TextProcessor processor) throws Exception {
        // Prompts user for input and output file paths for encryption
        System.out.print("Enter path to input text file: ");
        String inputPath = scanner.nextLine();
        System.out.print("Enter path to output encrypted file: ");
        String outputPath = scanner.nextLine();

        processor.encryptFile(inputPath, outputPath); // Calls the TextProcessor to encrypt the file
    }

    // Decrypts a file using the TextProcessor
    private static void decryptFileOption(Scanner scanner, TextProcessor processor) throws Exception {
        // Prompts user for input and output file paths for decryption
        System.out.print("Enter path to encrypted text file: ");
        // Reads the input path for the encrypted file
        String inputPath = scanner.nextLine();
        System.out.print("Enter path to output decrypted file: ");
        String outputPath = scanner.nextLine(); // Reads the output path for the decrypted file

        processor.decryptFile(inputPath, outputPath); // Calls the TextProcessor to decrypt the file
    }

    // Method that encrypts a single message using the TextProcessor
    private static void encryptMessageOption(Scanner scanner, TextProcessor processor) {
        System.out.print("Enter message to encrypt: ");
        String message = scanner.nextLine();
        String encrypted = processor.encrypt(message);
        System.out.println("Encrypted: " + encrypted);
    }

    // Method that decrypts a single message using the TextProcessor
    private static void decryptMessageOption(Scanner scanner, TextProcessor processor) {
        System.out.print("Enter encrypted codes to decrypt: ");
        String codes = scanner.nextLine();
        String decrypted = processor.decrypt(codes);
        System.out.println("Decrypted: " + decrypted);
    }
}
