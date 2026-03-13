package com.hospital_management_system;

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class patient {
    int patientID, age;
    String name, mobileNumber, email, city, medicalHistory;

    private static final String FILE_NAME = "patients.txt";

    patient(int id, String name, String number, String mail, String city, String med_hist, int age) {
        this.patientID = id;
        this.name = name;
        this.age = age;
        this.mobileNumber = number;
        this.medicalHistory = med_hist;
        this.email = mail;
        this.city = city;
    }

    void display() {
        System.out.println("Patient ID: " + patientID);
        System.out.println("Name: " + name);
        System.out.println("Mobile Number: " + mobileNumber);
        System.out.println("Email: " + email);
        System.out.println("City: " + city);
        System.out.println("Age: " + age);
        System.out.println("Medical History: " + medicalHistory);
        System.out.println("----------------------------");
    }

    // Save a single patient as a line: ID|Name|Mobile|Email|City|Age|MedicalHistory
    private String toFileFormat() {
        return patientID + "|" + name + "|" + mobileNumber + "|" + email + "|" + city + "|" + age + "|" + medicalHistory;
    }

    // Parse a line from file into a Patient object
    private static patient fromFileFormat(String line) {
        String[] parts = line.split("\\|", 7); // 7 fields
        if (parts.length < 7) return null;

        try {
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            String mobile = parts[2].trim();
            String email = parts[3].trim();
            String city = parts[4].trim();
            int age = Integer.parseInt(parts[5].trim());
            String medHist = parts[6].trim();

            return new patient(id, name, mobile, email, city, medHist, age);
        } catch (Exception e) {
            System.out.println("Error parsing line: " + line);
            return null;
        }
    }

    // Load all patients from text file into ArrayList
    static void loadPatients(ArrayList<patient> list) {
        list.clear();
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No existing patients file found. Starting fresh.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    patient p = fromFileFormat(line);
                    if (p != null) {
                        list.add(p);
                    }
                }
            }
            System.out.println("Loaded " + list.size() + " patients from " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    // Save entire patient list to text file
    static void savePatients(ArrayList<patient> list) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (patient p : list) {
                bw.write(p.toFileFormat());
                bw.newLine();
            }
            System.out.println("Patients saved to " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Error saving to file: " + e.getMessage());
        }
    }

    public static void runPatientMenu(Scanner scan) {
        Scanner input = new Scanner(System.in);
        ArrayList<patient> patientList = new ArrayList<>();

        // Load from file at startup
        loadPatients(patientList);

        while (true) {
            System.out.println("\n--- PATIENT MENU ---");
            System.out.println("1. Add Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. Edit Patient");
            System.out.println("4. Delete Patient");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            
            if (!input.hasNextInt()) {
                System.out.println("Please enter a valid number!");
                input.next();
                continue;
            }
            int choice = input.nextInt();
            input.nextLine(); // consume newline

            // ADD PATIENT
            if (choice == 1) {
                while (true) {
                    System.out.print("Enter Patient ID: ");
                    int id = Integer.parseInt(input.nextLine());

                    // Check duplicate ID
                    boolean exists = patientList.stream().anyMatch(p -> p.patientID == id);
                    if (exists) {
                        System.out.println("Patient ID already exists! Try another.");
                        continue;
                    }

                    System.out.print("Enter Patient Name: ");
                    String name = input.nextLine();

                    System.out.print("Enter Mobile Number: ");
                    String mobile = input.nextLine();

                    System.out.print("Enter Email ID: ");
                    String email = input.nextLine();

                    System.out.print("Enter City: ");
                    String city = input.nextLine();

                    System.out.print("Enter Age: ");
                    int age = Integer.parseInt(input.nextLine());

                    System.out.print("Enter Medical History: ");
                    String medicalHistory = input.nextLine();

                    patient p = new patient(id, name, mobile, email, city, medicalHistory, age);
                    patientList.add(p);
                    savePatients(patientList); // Save immediately

                    System.out.println("Patient added successfully!");
                    System.out.print("Add another patient? (yes/no): ");
                    String addMore = input.nextLine().trim();
                    if (!addMore.equalsIgnoreCase("yes")) {
                        break;
                    }
                }
            }

            // VIEW ALL PATIENTS
            else if (choice == 2) {
                loadPatients(patientList); // Refresh from file
                if (patientList.isEmpty()) {
                    System.out.println("No patients available.");
                } else {
                    System.out.println("=== ALL PATIENTS ===");
                    for (patient p : patientList) {
                        p.display();
                    }
                }
            }

            // EDIT PATIENT
            else if (choice == 3) {
                System.out.print("Enter Patient ID to Edit: ");
                int editID = Integer.parseInt(input.nextLine());
                boolean found = false;

                for (patient p : patientList) {
                    if (p.patientID == editID) {
                        found = true;
                        System.out.println("Editing patient: " + p.name);

                        System.out.println("Select field to edit:");
                        System.out.println("1. Name\t\t2. Contact No\t3. Email");
                        System.out.println("4. City\t\t5. Age\t\t6. Medical History");
                        System.out.print("Choice: ");
                        int field = Integer.parseInt(input.nextLine());

                        switch (field) {
                            case 1 -> { System.out.print("New Name: "); p.name = input.nextLine(); }
                            case 2 -> { System.out.print("New Contact: "); p.mobileNumber = input.nextLine(); }
                            case 3 -> { System.out.print("New Email: "); p.email = input.nextLine(); }
                            case 4 -> { System.out.print("New City: "); p.city = input.nextLine(); }
                            case 5 -> { System.out.print("New Age: "); p.age = Integer.parseInt(input.nextLine()); }
                            case 6 -> { System.out.print("New Medical History: "); p.medicalHistory = input.nextLine(); }
                            default -> System.out.println("Invalid field!");
                        }

                        savePatients(patientList);
                        System.out.println("Patient updated and saved!");
                        break;
                    }
                }
                if (!found) System.out.println("Patient ID not found!");
            }

            // DELETE PATIENT
            else if (choice == 4) {
                System.out.print("Enter Patient ID to Delete: ");
                int deleteID = Integer.parseInt(input.nextLine());
                boolean removed = patientList.removeIf(p -> p.patientID == deleteID);

                if (removed) {
                    savePatients(patientList);
                    System.out.println("Patient deleted successfully!");
                } else {
                    System.out.println("Patient ID not found!");
                }
            }

            // EXIT
            else if (choice == 5) {
                System.out.println("Returning to main menu...\\n");
                break;
            }

            else {
                System.out.println("Invalid choice! Please try again.");
            }
        }
        
    }
}