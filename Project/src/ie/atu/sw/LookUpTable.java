// LookUpTable.java - A class to manage a lookup table for terms and their associated codes. Acts as a dictionary.
package ie.atu.sw;

import java.io.BufferedReader; // Importing BufferedReader for reading text from character-input
import java.io.FileReader;
import java.io.IOException;

public class LookUpTable { // Class to represent a lookup table for terms and their codes
    private String[] terms; // Array to store terms (words)
    private int[] codes;    // Array to store associated codes
    private int size;       // Current number of entries
    private int capacity;   // Maximum capacity of the table

    public LookUpTable(int capacity) { // Constructor to initialize the lookup table with a specified capacity
        this.capacity = capacity;             // Set the maximum capacity of the table
        this.terms = new String[capacity];    // Initialize the terms array with the specified capacity
        this.codes = new int[capacity];       // Initialize the codes array with the specified capacity
        this.size = 0;                        // Initialize the current size to zero
    }

    // Load dictionary from CSV file
    public void loadFromFile(String filePath) throws IOException {
        // BufferedReader is used to read text from a character-input stream
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        // Read each line from the file until the end or until the capacity is reached
        String line;
        size = 0;

        // Read lines from the file and split them into terms and codes using the comma as a guide
        while ((line = reader.readLine()) != null && size < capacity) { // Read a line from the file
            String[] parts = line.split(","); // Split the line into parts using comma as a delimiter
            if (parts.length == 2) { // Check if the line has exactly two parts
                terms[size] = parts[0].trim();
                codes[size] = Integer.parseInt(parts[1].trim());
                size++;
            }
        }
        reader.close(); // Close the BufferedReader to release resources
        System.out.println("Dictionary loaded: " + size + " items."); // Print the number of items loaded from the file.
    }


    // Get code for exact word match
    public int getCode(String word) {
        for (int i = 0; i < size; i++) { // Iterate through the terms array
            // Check if the term matches the word exactly and does not start with "@@"
            if (!terms[i].startsWith("@@") && terms[i].equals(word)) {
                return codes[i]; // Return the associated code if a match is found
            }
        }
        return -1; // Not found
    }

    // Get code for suffix match (terms starting with @@)
    public int getSuffixCode(String word) { // Get code for terms that start with "@@"
        for (int i = 0; i < size; i++) { // Iterate through the terms array
            if (terms[i].startsWith("@@")) { // Check if the term starts with "@@"
                String suffix = terms[i].substring(2); // Extract the suffix by removing the "@@"
                if (word.endsWith(suffix)) { // Check if the word ends with the suffix
                    return codes[i];
                }
            }
        }
        return -1; // Not found
    }

    // Get word/term for a given code
    public String getWord(int code) {
        for (int i = 0; i < size; i++) {
            if (codes[i] == code) {
                return terms[i];
            }
        }
        return null; // Not found
    }

    // Getters for array access
    public int getSize() { return size; } // Returns the current size of the lookup table
    public String getTerm(int index) { return (index < size) ? terms[index] : null; } // Returns the term at index or null
    public int getCodeAt(int index) { return (index < size) ? codes[index] : -1; } // Returns the code at index or -1
}
