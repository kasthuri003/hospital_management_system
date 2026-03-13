package com.hospital_management_system;

import java.util.ArrayList;
import java.util.Scanner;

public class Hospital_management_system {
    
    // Single shared Scanner - NEVER close it!
    private static final Scanner scan = new Scanner(System.in);
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        System.out.println("========================================");
        System.out.println("       HOSPITAL MANAGEMENT SYSTEM       ");
        System.out.println("========================================");
        
        
        while (true) {
            System.out.println("\n           MAIN MENU");
            System.out.println("----------------------------------");
            System.out.println("1. Patient Management");
            System.out.println("2. Doctor Management");
            System.out.println("3. Appointment Booking System");
            System.out.println("4. Search Available Doctors");
            System.out.println("5. Exit Application");
            System.out.println("----------------------------------");
            System.out.print("Please select an option (1-5): ");
            
            String choice = sc.nextLine().trim();
            
            switch (choice) {
                case "1":
                    launchPatientModule();
                    break;
                    
                case "2":
                    launchDoctorModule();
                    break;
                    
                case "3":
                    launchBookingModule();
                    break;
                    
                case "4": searchAvailableDoctors(); break;
                
                case "5":
                    System.out.println("\nThank you for using Hospital Management System!");
                    System.out.println("Goodbye! Have a great day! \n");
                    sc.close();
                    return;
                    
                default:
                    System.out.println("Invalid option! Please enter 1-5.");
                    break;
            }
        }
    }
    
    private static void searchAvailableDoctors() {
    System.out.println("SEARCH AVAILABLE DOCTORS");
    
    ArrayList<doctor> doctorList = new ArrayList<>();
    doctor.loadDoctors(doctorList);  // Reuse existing load method

    if (doctorList.isEmpty()) {
        System.out.println("No doctors registered in the system yet.\n");
        return;
    }

    System.out.println("Search by:");
    System.out.println("1. Specialization (e.g., Cardiology)");
    System.out.println("2. Doctor Name");
    System.out.println("3. View All Doctors");
    System.out.print("Choose (1-3): ");
    
    String opt = scan.nextLine().trim();

    System.out.println("\n----------------------------------------");
    System.out.println("            AVAILABLE DOCTORS             ");
    System.out.println("----------------------------------------\n");

    boolean foundAny = false;

    for (doctor d : doctorList) {
        boolean matches = false;

        if (opt.equals("1")) {
            System.out.print("Enter Specialization: ");
            String spec = scan.nextLine().trim();
            if (d.specialization.trim().equalsIgnoreCase(spec)) matches = true;
        } 
        else if (opt.equals("2")) {
            System.out.print("Enter Doctor Name (or part of name): ");
            String name = scan.nextLine().trim().toLowerCase();
            if (d.name.toLowerCase().contains(name)) matches = true;
        } 
        else if (opt.equals("3")) {
            matches = true;  // Show all
        }

        if (matches) {
            foundAny = true;
            d.display();  // Uses your existing beautiful display method
            
            // Bonus: Show how many slots are still available today (optional nice touch)
            String[] slots = d.availableTimeSlots.split(",\\s*");
            System.out.println("   Total Slots Today: " + slots.length);
            System.out.println("   Max Patients per Slot: " + d.maxPatientsPerSlot + "\n");
        }
    }

    if (!foundAny) {
        System.out.println("No doctors found matching your search.\n");
    } else {
        System.out.println("--------------------------------------\n");
    }
}
    
    // Launch Patient Module
    private static void launchPatientModule() {
        System.out.println("\n\n");
        System.out.println("---------------------------------");
        System.out.println("    PATIENT MANAGEMENT MODULE    ");
        System.out.println("---------------------------------");
        patient.runPatientMenu(scan);  // Pass Scanner instead of creating new one
    }
    
    // Launch Doctor Module
    private static void launchDoctorModule() {
        System.out.println("\n\n");
        System.out.println("---------------------------------");
        System.out.println("    DOCTOR MANAGEMENT MODULE     ");
        System.out.println("---------------------------------");
        doctor.runDoctorMenu(scan);    // Pass Scanner
    }
    
    // Launch Booking Module
    private static void launchBookingModule() {
        System.out.println("\n\n");
        System.out.println("----------------------------------");
        System.out.println("    APPOINTMENT BOOKING SYSTEM    ");
        System.out.println("----------------------------------");
        booking.runBookingMenu(scan);  // Pass Scanner
    }
}