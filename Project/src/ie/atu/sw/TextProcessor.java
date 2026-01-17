// TextProcessor.java - This class does all the  work of encrypting and decrypting text
package ie.atu.sw;

public class TextProcessor {
    private LookUpTable table; // This is the dictionary that has all the words and codes
    
    // These are punctuation marks that we can encode (turn into numbers)
    private final String codedPunctuations = "!\\&'()*+-.";

    // Constructor - this runs when we create a new TextProcessor
    public TextProcessor(LookUpTable table) {
        this.table = table; // Save the dictionary so we can use it later
    }

    // ENCRYPTION METHODS 
    // These methods turn normal text into codes

    // Main method that encrypts a whole message
    public String encrypt(String message) { 
        StringBuilder result = new StringBuilder(); // This will hold our final answer
        String[] tokens = message.split("\\s+"); // Split the message by spaces to get individual words

        // Go through each word in the message
        for (String token : tokens) {
            if (token.isEmpty()) continue; // Skip empty words (just in case)
            processToken(token, result); // Process each word and add codes to result
        }

        return result.toString().trim(); // Convert to string and remove extra spaces
    }

    // This method handles one word at a time (including punctuation)
    private void processToken(String token, StringBuilder result) {
        // We need to separate the word from punctuation at the end
        // For example: "hello!" becomes word="hello" and punctuation="!"
        
        int splitPos = token.length(); // Start from the end of the token
        
        // Go backwards from the end to find where trailing punctuation starts.
        // We treat characters that are not letters/digits and are not in our codedPunctuations
        // as part of trailing punctuation to be encoded as 0 (unknown).
        while (splitPos > 0) {
            char ch = token.charAt(splitPos - 1); // Get the character
            // If it's not a letter/number and not in our coded punctuation list
            if (!Character.isLetterOrDigit(ch) && !codedPunctuations.contains(String.valueOf(ch))) {
                splitPos--; // Move backwards (include it in trailing punctuation)
            } else {
                break; // Stop when we find a letter/number or a coded punctuation character
            }
        }

        // Now split the token into the word part and the trailing punctuation part
        String word = token.substring(0, splitPos).toLowerCase(); // The main word (make it lowercase so it matches our dictionary)
        String trailingPunct = token.substring(splitPos); // The punctuation at the end

        // Try to encrypt the main word (this may append one or more codes to result)
        encodeWordRecursively(word, result);

        // Now handle the trailing punctuation marks one by one
        for (char punc : trailingPunct.toCharArray()) {
            String puncStr = String.valueOf(punc); // Convert char to string
            if (codedPunctuations.contains(puncStr)) { // Check if we can encode this punctuation
                int code = table.getCode(puncStr); // Get the code for this punctuation
                result.append(code != -1 ? code : 0).append(" "); // Add the code (or 0 if not found)
            } else {
                result.append("0 "); // Use 0 for punctuation we can't encode
            }
        }
    }

    // This is the most important method. Tries different ways to encode a word
    private boolean encodeWordRecursively(String word, StringBuilder result) {
        if (word.isEmpty()) return true; // If word is empty, we're done

        // STEP 1: Try to find the exact word in our dictionary
        int code = table.getCode(word);
        if (code != -1) { // -1 means "not found"
            result.append(code).append(" "); // Found it. Add the code
            return true; // Success
        }

        // STEP 2: if the word wasn't found exactly, so let's try to break it apart
        // We'll use the suffixes that are in our CSV file (the ones with @@)
        String[] csvSuffixes = getSuffixesFromMyCSVFile();
        
        // Try each suffix to see if our word ends with it
        for (String suffix : csvSuffixes) {
            // Check if the word is long enough and ends with this suffix
            if (word.length() > suffix.length() && word.endsWith(suffix)) {
                // Get the part before the suffix (the "base" word)
                String base = word.substring(0, word.length() - suffix.length());
                
                // Try to find the base word (with some spelling transformations)
                int baseCode = findBaseWordInDictionary(base);
                
                if (baseCode != -1) { // We found the base word!
                    int suffixCode = getCodeForSuffixFromCSV(suffix);
                    result.append(baseCode).append(" "); // Add base word code
                    result.append(suffixCode).append(" "); // Add suffix code
                    return true; // Success!
                }
            }
        }

        // STEP 3: Try splitting the word at every possible position
        // Start from the end and work backwards
        for (int splitPos = word.length() - 1; splitPos >= 1; splitPos--) {
            String prefix = word.substring(0, splitPos); // First part
            String suffix = word.substring(splitPos); // Second part

            // Check if the second part (suffix) is in our CSV file
            int suffixCode = getCodeForSuffixFromCSV(suffix);
            
            if (suffixCode != -1) { // We found the suffix!
                // Try to encode the first part recursively
                StringBuilder tempResult = new StringBuilder();
                if (encodeWordRecursively(prefix, tempResult)) {
                    result.append(tempResult); // Add the prefix codes
                    result.append(suffixCode).append(" "); // Add suffix code
                    return true; // Success!
                }
            }
        }

        // STEP 4: We couldn't encode this word at all
        result.append("0 "); // Use 0 for unknown words
        return false; // Failed to encode
    }

    // This method gets all the suffixes from our CSV file (the ones starting with @@)
    private String[] getSuffixesFromMyCSVFile() {
        // First, count how many suffixes we have
        int suffixCount = 0;
        for (int i = 0; i < table.getSize(); i++) {
            String term = table.getTerm(i);
            if (term != null && term.startsWith("@@")) { // Found a suffix
                suffixCount++;
            }
        }

        // Create an array to hold all the suffixes
        String[] suffixes = new String[suffixCount];
        int index = 0;
        
        // Go through the dictionary again and collect the suffixes
        for (int i = 0; i < table.getSize(); i++) {
            String term = table.getTerm(i);
            if (term != null && term.startsWith("@@")) {
                suffixes[index++] = term.substring(2); // Remove the @@ and save just the suffix
            }
        }

        // Sort the suffixes by length (longest first)
        // This is important! We want to try "tion" before "ion" for example
        for (int i = 0; i < suffixes.length - 1; i++) {
            for (int j = i + 1; j < suffixes.length; j++) {
                if (suffixes[i].length() < suffixes[j].length()) {
                    // Swap them
                    String temp = suffixes[i];
                    suffixes[i] = suffixes[j];
                    suffixes[j] = temp;
                }
            }
        }

        return suffixes; // Return our sorted list of suffixes
    }

    // Get the code number for a suffix from our CSV file
    private int getCodeForSuffixFromCSV(String suffix) {
        // Look for the @@version first (this is how suffixes are stored)
        for (int i = 0; i < table.getSize(); i++) {
            String term = table.getTerm(i);
            if (term != null && term.startsWith("@@") && 
                term.substring(2).equals(suffix)) { // Found it!
                return table.getCodeAt(i);
            }
        }
        
        // If we didn't find @@suffix, maybe it's stored as a regular word
        return table.getCode(suffix);
    }

    // This method tries to find a base word, handling English spelling rules
    private int findBaseWordInDictionary(String base) {
        if (base.isEmpty()) return -1; // Can't find empty word

        // TRY 1: Look for the exact base word
        int code = table.getCode(base);
        if (code != -1) return code; // Found it!

        // TRY 2: Maybe we need to add 'e' to the end
        // Example: "hoping" -> "hop" + "ing", but the base is really "hope"
        code = table.getCode(base + "e");
        if (code != -1) return code; // Found it!

        // TRY 3: Maybe the base has a doubled letter we need to remove
        // Example: "running" -> "runn" + "ing", but the base is really "run"
        if (base.length() >= 2) {
            char lastChar = base.charAt(base.length() - 1);
            char secondLastChar = base.charAt(base.length() - 2);
            if (lastChar == secondLastChar && isConsonant(lastChar)) {
                String undoubled = base.substring(0, base.length() - 1);
                code = table.getCode(undoubled);
                if (code != -1) return code; // Found it!
            }
        }

        // TRY 4: Maybe 'i' should be 'y'
        // Example: "happier" -> "happi" + "er", but the base is really "happy"
        if (base.endsWith("i")) {
            String withY = base.substring(0, base.length() - 1) + "y";
            code = table.getCode(withY);
            if (code != -1) return code; // Found it!
        }

        // TRY 5: Maybe we need to remove 'e' from the end
        // Example: "hoped" -> "hope" + "d", but we're looking for "hope"
        if (base.endsWith("e") && base.length() > 1) {
            String withoutE = base.substring(0, base.length() - 1);
            code = table.getCode(withoutE);
            if (code != -1) return code; // Found it!
        }

        return -1; // Couldn't find the base word anywhere
    }

    // Helper method to check if a letter is a consonant (not a vowel)
    private boolean isConsonant(char c) {
        return "bcdfghjklmnpqrstvwxyzBCDFGHJKLMNPQRSTVWXYZ".indexOf(c) >= 0;
    }

    // DECRYPTION 
    // These methods turn  codes back into normal text
    
    // Main method that decrypts a string of numbers back to words
    public String decrypt(String encryptedText) {
        StringBuilder result = new StringBuilder(); // This will hold our final answer
        String[] parts = encryptedText.trim().split("\\s+"); // Split by spaces to get individual numbers

        // Go through each number
        for (String part : parts) {
            if (part.isEmpty()) continue; // Skip empty parts

            try {
                int code = Integer.parseInt(part); // Convert string to number
                if (code == 0) { // 0 means "unknown word"
                    result.append("???? "); // Show that we don't know this word
                } else {
                    String word = table.getWord(code); // Look up the word for this code
                    if (word != null) { // Found it!
                        // If it's a suffix (starts with @@), remove the @@
                        if (word.startsWith("@@")) {
                            result.append(word.substring(2)).append(" ");
                        } else {
                            result.append(word).append(" ");
                        }
                    } else { // Couldn't find this code
                        result.append("[???] ");
                    }
                }
            } catch (NumberFormatException e) { // The "part" wasn't a valid number
                result.append("[INVALID] ");
            }
        }

        return result.toString().trim(); // Convert to string and remove extra spaces
    }

    // FILE PROCESSING METHODS
    // These methods work with files instead of just single messages
    
    // Encrypt a whole file
    public void encryptFile(String inputPath, String outputPath) throws Exception {
        // Open the input file for reading
        java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(inputPath));
        // Open the output file for writing
        java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(outputPath));
        String line;

        // Read each line from the input file
        while ((line = reader.readLine()) != null) {
            String encrypted = encrypt(line); // Encrypt this line
            writer.write(encrypted); // Write the encrypted line to output file
            writer.newLine(); // Add a new line
        }

        // Always close files when we're done!
        reader.close();
        writer.close();
        System.out.println("Encryption complete. Output written to: " + outputPath);
    }

    // Decrypt a whole file
    public void decryptFile(String inputPath, String outputPath) throws Exception {
        // Open the input file for reading
        java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(inputPath));
        // Open the output file for writing
        java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(outputPath));
        String line;

        // Read each line from the input file
        while ((line = reader.readLine()) != null) {
            String decrypted = decrypt(line); // Decrypt this line
            writer.write(decrypted); // Write the decrypted line to output file
            writer.newLine(); // Add a new line
        }

        // Always close files when done
        reader.close();
        writer.close();
        System.out.println("Decryption complete. Output written to: " + outputPath);
    }
}
