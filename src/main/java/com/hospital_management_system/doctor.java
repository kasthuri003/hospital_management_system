package com.hospital_management_system;

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class doctor {
    int doctorID;
    String name, specialization, availableTimeSlots;
    double consultationFee;
    int maxPatientsPerSlot; // <--- NEW ATTRIBUTE

    private static final String FILE_NAME = "doctors.txt";

    // Constructor updated to include maxPatientsPerSlot
    doctor(int doctorID, String name, String specialization, String availableTimeSlots, double consultationFee, int maxPatientsPerSlot) {
        this.doctorID = doctorID;
        this.name = name;
        this.specialization = specialization;
        this.availableTimeSlots = availableTimeSlots;
        this.consultationFee = consultationFee;
        this.maxPatientsPerSlot = maxPatientsPerSlot;
    }

    // Display doctor details
    void display() {
        System.out.println("Doctor ID: " + doctorID);
        System.out.println("Name: " + name);
        System.out.println("Specialization: " + specialization);
        System.out.println("Available Time Slots: " + availableTimeSlots);
        System.out.println("Consultation Fee: $" + consultationFee);
        System.out.println("Max Patients Per Slot: " + maxPatientsPerSlot); // <--- Displaying new value
        System.out.println("----------------------------");
    }

    // Convert doctor object to file line format (Added maxPatientsPerSlot at the end)
    private String toFileFormat() {
        return doctorID + "|" + name + "|" + specialization + "|" + availableTimeSlots + "|" + consultationFee + "|" + maxPatientsPerSlot;
    }

    // Parse one line from file into Doctor object
    private static doctor fromFileFormat(String line) {
        // Split into 6 parts now
        String[] parts = line.split("\\|", 6);
        if (parts.length < 6) return null;

        try {
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            String spec = parts[2].trim();
            String slots = parts[3].trim();
            double fee = Double.parseDouble(parts[4].trim());
            int maxPatients = Integer.parseInt(parts[5].trim()); // <--- Parse new value

            return new doctor(id, name, spec, slots, fee, maxPatients);
        } catch (Exception e) {
            System.out.println("Error parsing doctor line: " + line);
            return null;
        }
    }

    // Load all doctors from text file
    static void loadDoctors(ArrayList<doctor> doctorList) {
        doctorList.clear();
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No existing doctors file found. Starting fresh.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    doctor d = fromFileFormat(line);
                    if (d != null) {
                        doctorList.add(d);
                    }
                }
            }
            System.out.println("Loaded " + doctorList.size() + " doctors from " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Error reading doctors file: " + e.getMessage());
        }
    }

    // Save all doctors to text file
    static void saveDoctors(ArrayList<doctor> doctorList) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (doctor d : doctorList) {
                bw.write(d.toFileFormat());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving doctors: " + e.getMessage());
        }
    }

    // Helper: get doctor's available slots as array by doctor ID
    public static String[] getSlots(int doctorID) {
        ArrayList<doctor> doctors = new ArrayList<>();
        loadDoctors(doctors);
        for (doctor d : doctors) {
            if (d.doctorID == doctorID) {
                if (d.availableTimeSlots == null || d.availableTimeSlots.trim().isEmpty())
                    return new String[0];
                return d.availableTimeSlots.split(",\\s*");
            }
        }
        return null; // not found
    }

    // Helper: get doctor's name by ID
    public static String getName(int doctorID) {
        ArrayList<doctor> doctors = new ArrayList<>();
        loadDoctors(doctors);
        for (doctor d : doctors) {
            if (d.doctorID == doctorID) return d.name;
        }
        return "Unknown";
    }
    
    // Helper: get max patients by ID (Useful for Appointment Logic later)
    public static int getMaxPatients(int doctorID) {
        ArrayList<doctor> doctors = new ArrayList<>();
        loadDoctors(doctors);
        for (doctor d : doctors) {
            if (d.doctorID == doctorID) return d.maxPatientsPerSlot;
        }
        return 0;
    }

    public static void runDoctorMenu(Scanner scan) {
        Scanner input = new Scanner(System.in);
        ArrayList<doctor> doctorList = new ArrayList<>();

        // Load from file at start
        loadDoctors(doctorList);

        while (true) {
            System.out.println("\n--- DOCTOR MENU ---");
            System.out.println("1. Add Doctor");
            System.out.println("2. View All Doctors");
            System.out.println("3. Edit Doctor");
            System.out.println("4. Delete Doctor");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            if (!input.hasNextInt()) {
                System.out.println("Invalid input! Please enter a number.");
                input.next();
                continue;
            }
            int choice = input.nextInt();
            input.nextLine(); // consume newline

            // ADD DOCTOR
            if (choice == 1) {
                while (true) {
                    System.out.print("Enter Doctor ID: ");
                    int doctorID = Integer.parseInt(input.nextLine());

                    // Prevent duplicate ID
                    boolean exists = doctorList.stream().anyMatch(d -> d.doctorID == doctorID);
                    if (exists) {
                        System.out.println("Doctor ID already exists! Please use a different ID.");
                        continue;
                    }

                    System.out.print("Enter Name: ");
                    String name = input.nextLine();

                    System.out.print("Enter Specialization: ");
                    String specialization = input.nextLine();

                    System.out.println("Enter Available Time Slots (one by one):");
                    ArrayList<String> slots = new ArrayList<>();
                    while (true) {
                        System.out.print("Time slot (e.g., 10AM-12PM) or blank to finish: ");
                        String slot = input.nextLine().trim();
                        if (slot.isEmpty()) break;
                        slots.add(slot);
                    }
                    String timeSlots = String.join(", ", slots);

                    System.out.print("Enter Consultation Fee: ");
                    double fee = Double.parseDouble(input.nextLine());
                    
                    // --- NEW INPUT ---
                    System.out.print("Enter Max Patients allowed per slot: ");
                    int maxPatients = Integer.parseInt(input.nextLine());

                    doctor d = new doctor(doctorID, name, specialization, timeSlots, fee, maxPatients);
                    doctorList.add(d);
                    saveDoctors(doctorList);

                    System.out.println("Doctor added and saved successfully!");

                    System.out.print("\nAdd another doctor? (yes/no): ");
                    if (!input.nextLine().trim().equalsIgnoreCase("yes")) {
                        break;
                    }
                }
            }

            // VIEW ALL DOCTORS
            else if (choice == 2) {
                loadDoctors(doctorList); // refresh
                if (doctorList.isEmpty()) {
                    System.out.println("No doctors available.");
                } else {
                    System.out.println("=== ALL DOCTORS ===");
                    for (doctor d : doctorList) {
                        d.display();
                    }
                }
            }

            // EDIT DOCTOR
            else if (choice == 3) {
                System.out.print("Enter Doctor ID to Edit: ");
                int searchID = Integer.parseInt(input.nextLine());
                boolean found = false;

                for (doctor d : doctorList) {
                    if (d.doctorID == searchID) {
                        found = true;
                        System.out.println("Editing: " + d.name);

                        System.out.println("\nSelect field to edit:");
                        System.out.println("1. Name");
                        System.out.println("2. Specialization");
                        System.out.println("3. Available Time Slots");
                        System.out.println("4. Consultation Fee");
                        System.out.println("5. Max Patients Per Slot"); // Added Option 5
                        System.out.print("Choice: ");
                        int field = Integer.parseInt(input.nextLine());

                        switch (field) {
                            case 1 -> {
                                System.out.print("New Name: ");
                                d.name = input.nextLine();
                            }
                            case 2 -> {
                                System.out.print("New Specialization: ");
                                d.specialization = input.nextLine();
                            }
                            case 3 -> {
                                System.out.println("\n--- Edit Time Slots ---");
                                String[] current = d.availableTimeSlots.split(",\\s*");
                                ArrayList<String> slotList = new ArrayList<>();
                                for (String s : current) if (!s.isEmpty()) slotList.add(s.trim());

                                System.out.println("Current slots:");
                                for (int i = 0; i < slotList.size(); i++) {
                                    System.out.println((i+1) + ". " + slotList.get(i));
                                }

                                System.out.println("\n1. Add new slot\n2. Remove a slot\n3. Replace all slots");
                                int slotOpt = Integer.parseInt(input.nextLine());

                                if (slotOpt == 1) {
                                    System.out.print("New slot: ");
                                    slotList.add(input.nextLine());
                                } else if (slotOpt == 2) {
                                    System.out.print("Enter slot number to remove: ");
                                    int idx = Integer.parseInt(input.nextLine()) - 1;
                                    if (idx >= 0 && idx < slotList.size()) {
                                        slotList.remove(idx);
                                        System.out.println("Slot removed.");
                                    } else {
                                        System.out.println("Invalid number.");
                                    }
                                } else if (slotOpt == 3) {
                                    slotList.clear();
                                    System.out.println("Enter new slots (blank line to finish):");
                                    while (true) {
                                        String s = input.nextLine().trim();
                                        if (s.isEmpty()) break;
                                        slotList.add(s);
                                    }
                                }
                                d.availableTimeSlots = String.join(", ", slotList);
                            }
                            case 4 -> {
                                System.out.print("New Fee: ");
                                d.consultationFee = Double.parseDouble(input.nextLine());
                            }
                            // --- NEW EDIT CASE ---
                            case 5 -> {
                                System.out.print("New Max Patients per Slot: ");
                                d.maxPatientsPerSlot = Integer.parseInt(input.nextLine());
                            }
                            default -> System.out.println("Invalid field!");
                        }

                        saveDoctors(doctorList);
                        System.out.println("Doctor updated and saved!");
                        break;
                    }
                }
                if (!found) System.out.println("Doctor not found!");
            }

            // DELETE DOCTOR
            else if (choice == 4) {
                System.out.print("Enter Doctor ID to Delete: ");
                int deleteID = Integer.parseInt(input.nextLine());

                boolean removed = doctorList.removeIf(d -> d.doctorID == deleteID);
                if (removed) {
                    saveDoctors(doctorList);
                    System.out.println("Doctor deleted successfully!");
                } else {
                    System.out.println("Doctor not found!");
                }
            }

            // EXIT
            else if (choice == 5) {
                System.out.println("Returning to main menu...\\n");
                break;
            }

            else {
                System.out.println("Invalid choice! Try again.");
            }
        }
        
    }
}