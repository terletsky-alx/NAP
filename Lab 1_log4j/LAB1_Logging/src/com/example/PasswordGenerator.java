//trace - debug - warn - error - fatal
package com.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.security.SecureRandom;
import java.util.Scanner;

public class PasswordGenerator {
    private static final Logger logger = LogManager.getLogger(PasswordGenerator.class);
    private static SecureRandom random = new SecureRandom();
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    public static void main(String[] args) {
        logger.info("Password Generator");
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                printMenu();
                String choice = scanner.nextLine();
                logger.debug("User chose: {}", choice);
                switch (choice) {
                    case "1":
                        generatePassword(scanner);
                        break;
                    case "2":
                        logger.info("Program completed by user.");
                        System.out.println("Goodbye.");
                        return;
                    default:
                        logger.warn("Invalid menu selection: {}", choice);
                        System.out.println("Invalid menu selection. Please, try again.");
                }
            }
        } catch (Exception e) {
            logger.error("Critical error: {}", e.getMessage(), e);
        }
    }

    private static void printMenu() {
        System.out.println("PASSWORD GENERATOR");
        System.out.println("1. Generate password");
        System.out.println("2. Exit");
        System.out.print("Select an option: ");
    }

    private static void generatePassword(Scanner scanner) {
        logger.info("Beginning password generation");

        try {
            System.out.print("Input password length (min - 8 | max - 32): ");
            int length = Integer.parseInt(scanner.nextLine());
            if (length < 8 || length > 32) {
                logger.warn("Invalid password length: {}", length);
                System.out.println("Error. Password length should be between 8 and 32.");
                return;
            }

            System.out.println("\nSelect character types:");
            System.out.println("1. Letters only (a-z, A-Z)");
            System.out.println("2. Letters and numbers");
            System.out.println("3. Letters, numbers, and special characters");
            System.out.println("4. Numbers only");
            System.out.print("Your choice: ");

            int type = Integer.parseInt(scanner.nextLine());

            logger.info("Parameters of generation: Length - {}, Type - {}", length, type);

            String password = generatePasswordByType(length, type);
            String strength = checkPasswordStrength(password);

            System.out.println("\nRESULT");
            System.out.println("Generated password: " + password);
            System.out.println("Password complexity: " + strength);
            System.out.println("Length: " + password.length() + " characters");

            logger.info("Password generated - Length: {}, Complexity: {}", password.length(), strength);
            logger.debug("Generated password: {}", password);

        } catch (NumberFormatException e) {
            logger.error("Number input error: {}", e.getMessage(), e);
            System.out.println("Invalid input. Please, input correct number.");
        } catch (Exception e) {
            logger.error("Unexpected error: {}", e.getMessage(), e);
            System.out.println("An error occurred while generating the password.");
        }
    }

    private static String generatePasswordByType(int length, int type) {
        logger.debug("Generating password using type: {}", type);
        String chars = "";

        switch (type) {
            case 1:
                chars = LOWERCASE + UPPERCASE;
                logger.debug("Generating password using only letters");
                break;
            case 2:
                chars = LOWERCASE + UPPERCASE + DIGITS;
                logger.debug("Generating password using letters and numbers");
                break;
            case 3:
                chars = LOWERCASE + UPPERCASE + DIGITS + SPECIAL;
                logger.debug("Generating password using letters, numbers and special characters");
                break;
            case 4:
                chars = DIGITS;
                logger.debug("Generating password using only digits");
                break;
            default:
                logger.warn("Invalid type: {}, using all symbols", type);
                chars = LOWERCASE + UPPERCASE + DIGITS + SPECIAL;
        }

        StringBuilder password = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(chars.length());
            password.append(chars.charAt(randomIndex));
        }
        return password.toString();
    }

    private static String checkPasswordStrength(String password) {
        boolean hasLower = false;
        boolean hasUpper = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }

        int typeCount = 0;
        if (hasLower) typeCount++;
        if (hasUpper) typeCount++;
        if (hasDigit) typeCount++;
        if (hasSpecial) typeCount++;

        if (password.length() >= 12 && typeCount >= 3) {
            return "HARD";
        } else if (password.length() >= 8 && typeCount >= 2) {
            return "MEDIUM";
        } else {
            return "WEAK";
        }
    }
}