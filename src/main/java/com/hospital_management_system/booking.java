package com.hospital_management_system;

import java.io.*;
import java.util.*;

// --- 1. Appointment Entity ---
class Appointment {
    int patientID;
    int doctorID;
    String date;
    String time;
    String status; // "confirmed", "waiting", "cancelled"
    String patientName;

    Appointment(int patientID, int doctorID, String date, String time, String status, String patientName) {
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.date = date;
        this.time = time;
        this.status = status;
        this.patientName = patientName;
    }

    String toFileFormat() {
        return patientID + "|" + doctorID + "|" + date + "|" + time + "|" + status + "|" + patientName;
    }

    @Override
    public String toString() {
        return String.format("PID: %d (%s) | Dr ID: %d | %s @ %s | [%s]", 
               patientID, patientName, doctorID, date, time, status.toUpperCase());
    }
}



// --- 2. File Handler ---
class AppointmentFileHandler {
    private static final String FILE_NAME = "appointments.txt";

    static void loadAppointments(List<Appointment> list) {
        list.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", 6);
                if (p.length < 6) continue;
                try {
                    list.add(new Appointment(
                        Integer.parseInt(p[0].trim()), // pid
                        Integer.parseInt(p[1].trim()), // did
                        p[2].trim(), // date
                        p[3].trim(), // time
                        p[4].trim(), // status
                        p[5].trim()  // name
                    ));
                } catch (Exception ignored) {}
            }
        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }

    static void appendAppointment(Appointment a) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            bw.write(a.toFileFormat());
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    static void rewriteAll(List<Appointment> all) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Appointment a : all) {
                bw.write(a.toFileFormat());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error rewriting file.");
        }
    }
}

// --- 3. Queue Implementation: Confirmed (Static Array) ---
class ConfirmedQueue {
    private Appointment[] arr;
    private int front, rear, size, capacity;

    // Capacity here is the TOTAL system buffer, not per slot. 
    // Per-slot logic is handled in the BookingSystem class.
    ConfirmedQueue(int globalMaxCapacity) {
        this.capacity = globalMaxCapacity;
        this.arr = new Appointment[capacity];
        this.front = 0;
        this.rear = -1;
        this.size = 0;
    }

    boolean isFull() { return size == capacity; }
    boolean isEmpty() { return size == 0; }

    void enqueue(Appointment a) {
        if (isFull()) {
            System.out.println("System Confirmed Queue is physically full (Buffer Overflow).");
            return;
        }
        rear = (rear + 1) % capacity;
        arr[rear] = a;
        size++;
    }

    // Remove specific appointment (for cancellation/reschedule)
    // Returns true if found and removed
    boolean removeSpecific(int pid, int did, String date, String time) {
        if (isEmpty()) return false;
        int indexToRemove = -1;
        
        // Find index
        for (int i = 0; i < size; i++) {
            int pos = (front + i) % capacity;
            Appointment a = arr[pos];
            if (a.patientID == pid && a.doctorID == did && a.date.equals(date) && a.time.equals(time)) {
                indexToRemove = pos;
                break;
            }
        }

        if (indexToRemove == -1) return false;

        // Shift elements to fill the gap (Linear shift needed to maintain order is usually heavy, 
        // but for array queue typically we just mark null or rebuild. Here we shift).
        // Note: A simpler way in Circular Queue is difficult without rebuilding. 
        // We will use a temporary list to rebuild for simplicity in this specific assignment context.
        
        List<Appointment> temp = new ArrayList<>();
        for(int i=0; i<size; i++) {
            int pos = (front + i) % capacity;
            if (pos != indexToRemove) {
                temp.add(arr[pos]);
            }
        }
        
        // Rebuild queue
        front = 0;
        rear = -1;
        size = 0;
        for(Appointment a : temp) {
            enqueue(a);
        }
        return true;
    }

    List<Appointment> getAll() {
        List<Appointment> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            list.add(arr[(front + i) % capacity]);
        }
        return list;
    }

    void display() {
        System.out.println("\n--- Confirmed Appointments (Static Queue) ---");
        if (isEmpty()) System.out.println("Empty.");
        else {
            for (int i = 0; i < size; i++) {
                System.out.println(arr[(front + i) % capacity]);
            }
        }
    }
}

// --- 4. Queue Implementation: Waiting (Dynamic Linked List) ---
class Node {
    Appointment data;
    Node next;
    Node(Appointment data) { this.data = data; }
}

class WaitingQueue {
    Node front, rear;

    void enqueue(Appointment a) {
        a.status = "waiting";
        Node n = new Node(a);
        if (rear == null) {
            front = rear = n;
        } else {
            rear.next = n;
            rear = n;
        }
        System.out.println("Slot full. Patient added to Waiting List (FIFO): " + a.patientName);
    }

    // Remove the FIRST patient matching specific requirements (for filling vacancy)
    Appointment dequeueSpecificCandidate(int did, String date, String time) {
        Node prev = null;
        Node curr = front;

        while (curr != null) {
            Appointment a = curr.data;
            // Check if this waiting patient wants the slot that just opened up
            if (a.doctorID == did && a.date.equals(date) && a.time.equals(time)) {
                // Found matching candidate
                if (prev == null) front = curr.next;
                else prev.next = curr.next;
                
                if (curr == rear) rear = prev;
                return a;
            }
            prev = curr;
            curr = curr.next;
        }
        return null; // No one waiting for this specific slot
    }
    
    // Remove by Patient ID (if they cancel while waiting)
    boolean removeByPID(int pid) {
        Node prev = null, curr = front;
        while(curr != null) {
            if(curr.data.patientID == pid) {
                if(prev == null) front = curr.next;
                else prev.next = curr.next;
                if(curr == rear) rear = prev;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    List<Appointment> getAll() {
        List<Appointment> list = new ArrayList<>();
        Node temp = front;
        while (temp != null) {
            list.add(temp.data);
            temp = temp.next;
        }
        return list;
    }

    void display() {
        System.out.println("\n--- Waiting List (Dynamic Queue) ---");
        if (front == null) System.out.println("Empty.");
        Node temp = front;
        while (temp != null) {
            System.out.println(temp.data);
            temp = temp.next;
        }
    }
}

class DoctorHelper {
    private static final String DOCTOR_FILE = "doctors.txt";

    public static int getSlotLimit(int doctorID) {
        try (BufferedReader br = new BufferedReader(new FileReader(DOCTOR_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Format: ID | Name | Spec | Slots | Fee | MaxPerSlot
                String[] parts = line.split("\\|");
                
                // CRITICAL FIX: Check length >= 6 and read index 5
                if (parts.length >= 6 && Integer.parseInt(parts[0].trim()) == doctorID) {
                    // Read Index 5 (Capacity), NOT Index 4 (Fee)
                    return Integer.parseInt(parts[5].trim());
                }
            }
        } catch (Exception e) {
            System.out.println("Warning: Could not read limit for Dr " + doctorID + ". Using default 5.");
        }
        return 5; // Default
    }

    public static String[] getDoctorSlots(int doctorID) {
        try (BufferedReader br = new BufferedReader(new FileReader(DOCTOR_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4 && Integer.parseInt(parts[0].trim()) == doctorID) {
                    return parts[3].trim().split(","); 
                }
            }
        } catch (Exception e) {
            System.out.println("Error reading doctors file: " + e.getMessage());
        }
        return null; 
    }
    
    public static String getDoctorName(int doctorID) {
        try (BufferedReader br = new BufferedReader(new FileReader(DOCTOR_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 2 && Integer.parseInt(parts[0].trim()) == doctorID) {
                    return parts[1].trim();
                }
            }
        } catch (Exception e) {}
        return "Unknown Doctor";
    }
}

// --- 6. Main Booking System Logic ---
public class booking {
    private ConfirmedQueue confirmedQueue;
    private WaitingQueue waitingQueue;

    public booking() {
        // Initialize Confirmed Queue with a large physical size (buffer)
        // The LOGICAL limit is controlled per slot.
        confirmedQueue = new ConfirmedQueue(1000); 
        waitingQueue = new WaitingQueue();
        loadSystem();
    }

    private void loadSystem() {
        List<Appointment> all = new ArrayList<>();
        AppointmentFileHandler.loadAppointments(all);
        for (Appointment a : all) {
            if ("confirmed".equalsIgnoreCase(a.status)) {
                confirmedQueue.enqueue(a);
            } else if ("waiting".equalsIgnoreCase(a.status)) {
                waitingQueue.enqueue(a);
            }
        }
    }

    private void saveSystemState() {
        List<Appointment> all = new ArrayList<>();
        all.addAll(confirmedQueue.getAll());
        all.addAll(waitingQueue.getAll());
        AppointmentFileHandler.rewriteAll(all);
    }

    // Helper: Count how many confirmed patients exist for a specific slot
    private int countConfirmedForSlot(int did, String date, String time) {
        int count = 0;
        for (Appointment a : confirmedQueue.getAll()) {
            if (a.doctorID == did && a.date.equals(date) && a.time.equals(time)) {
                count++;
            }
        }
        return count;
    }

    // Core Booking Function
    public void processBooking(int pid, int did, String date, String time, String pname) {
        // 1. Get Max Capacity for this specific Doctor from file
        int maxPerSlot = DoctorHelper.getSlotLimit(did);
        
        // 2. Count current bookings
        int currentBooked = countConfirmedForSlot(did, date, time);

        Appointment newAppt = new Appointment(pid, did, date, time, "pending", pname);

        if (currentBooked < maxPerSlot) {
            newAppt.status = "confirmed";
            confirmedQueue.enqueue(newAppt);
            System.out.println("Success! Appointment Confirmed for " + pname);
        } else {
            // 3. Slot is full -> Go to Waiting Queue
            waitingQueue.enqueue(newAppt);
        }
        saveSystemState();
    }

    public void cancelAppointment(int pid, int did, String date, String time) {
        // Try to remove from Confirmed
        boolean removed = confirmedQueue.removeSpecific(pid, did, date, time);
        
        if (removed) {
            System.out.println("Appointment Cancelled.");
            // Check for Vacancy in Waiting List for THIS specific slot
            Appointment waiter = waitingQueue.dequeueSpecificCandidate(did, date, time);
            if (waiter != null) {
                waiter.status = "confirmed";
                confirmedQueue.enqueue(waiter);
                System.out.println("Vacancy filled! Patient " + waiter.patientName + " moved from Waiting to Confirmed.");
            }
        } else {
            // If not in confirmed, maybe they are in waiting list and want to cancel
            if (waitingQueue.removeByPID(pid)) {
                System.out.println("Removed from Waiting List.");
            } else {
                System.out.println("Appointment not found.");
            }
        }
        saveSystemState();
    }

    // REPLACE THE OLD RESCHEDULE METHOD WITH THIS ONE
    public void reschedule(int pid, int oldDid, String oldDate, String oldTime) {
        Scanner sc = new Scanner(System.in);

        // 1. Verify current appointment exists in Confirmed Queue
        boolean foundConfirmed = false;
        Appointment existing = null;
        
        // We search in the confirmed list to find the appointment to be moved
        for(Appointment a : confirmedQueue.getAll()) {
            if(a.patientID == pid && a.doctorID == oldDid && a.date.equals(oldDate) && a.time.equals(oldTime)) {
                foundConfirmed = true;
                existing = a;
                break;
            }
        }

        if (!foundConfirmed) {
            System.out.println("Error: No confirmed appointment found with these details to reschedule.");
            return;
        }

        System.out.println("--- Reschedule Process ---");
        System.out.println("Current Appointment found for: " + existing.patientName);
        
        // 2. Ask for NEW Doctor ID
        System.out.print("Enter NEW Doctor ID: ");
        int newDid = sc.nextInt(); 
        sc.nextLine(); // Consume newline

        // 3. Fetch and Display Slots for the NEW Doctor
        String[] availableSlots = DoctorHelper.getDoctorSlots(newDid);
        String newDrName = DoctorHelper.getDoctorName(newDid);

        if (availableSlots == null || availableSlots.length == 0) {
            System.out.println("Error: New Doctor ID not found or has no slots. Rescheduling aborted.");
            return;
        }

        System.out.println("\nAvailable Time Slots for " + newDrName + ":");
        for (int i = 0; i < availableSlots.length; i++) {
            System.out.println((i + 1) + ". " + availableSlots[i].trim());
        }

        // 4. Select NEW Slot
        System.out.print("Select new slot number: ");
        int slotIndex = -1;
        try {
            slotIndex = sc.nextInt() - 1;
        } catch (InputMismatchException e) {
            System.out.println("Invalid input.");
            return;
        }
        sc.nextLine(); // Consume newline

        if (slotIndex < 0 || slotIndex >= availableSlots.length) {
            System.out.println("Invalid slot selection. Rescheduling aborted.");
            return;
        }
        
        String newTime = availableSlots[slotIndex].trim();

        // 5. Ask for NEW Date
        System.out.print("Enter NEW Date (YYYY-MM-DD): ");
        String newDate = sc.nextLine();

        // 6. Execute the Reschedule (Cancel Old -> Book New)
        System.out.println("\nProcessing Reschedule...");
        
        // Step A: Cancel the old one
        cancelAppointment(pid, oldDid, oldDate, oldTime);

        // Step B: Book the new one (This will check capacity and auto-assign to Confirmed or Waiting)
        System.out.println("Booking new slot...");
        processBooking(pid, newDid, newDate, newTime, existing.patientName);
    }

    public static void runBookingMenu(Scanner scan) {
        booking system = new booking();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Book Appointment");
            System.out.println("2. Cancel Appointment");
            System.out.println("3. Reschedule Appointment");
            System.out.println("4. View Confirmed");
            System.out.println("5. View Waiting List");
            System.out.println("6. Exit");
            System.out.print("Select: ");
            
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                System.out.println("\n--- NEW BOOKING ---");
                System.out.print("Enter Patient ID: "); 
                int pid = sc.nextInt(); 
                sc.nextLine(); // consume newline

                // 1. Ask for Doctor ID
                System.out.print("Enter Doctor ID: "); 
                int did = sc.nextInt(); 
                sc.nextLine();

                // 2. Fetch Slots using the Helper
                String[] availableSlots = DoctorHelper.getDoctorSlots(did);
                String drName = DoctorHelper.getDoctorName(did);

                if (availableSlots == null || availableSlots.length == 0) {
                    System.out.println("Error: Doctor ID not found or no slots available.");
                    continue; // Go back to main menu
                }

                // 3. Display Slots to User
                System.out.println("\nAvailable Time Slots for " + drName + ":");
                for (int i = 0; i < availableSlots.length; i++) {
                    System.out.println((i + 1) + ". " + availableSlots[i].trim());
                }

                // 4. User selects a slot
                System.out.print("Select a slot number: ");
                int slotIndex = sc.nextInt() - 1;
                sc.nextLine();

                if (slotIndex < 0 || slotIndex >= availableSlots.length) {
                    System.out.println("Invalid slot selection.");
                    continue;
                }

                String selectedTime = availableSlots[slotIndex].trim();

                System.out.print("Enter Appointment Date (YYYY-MM-DD): "); 
                String date = sc.nextLine();

                // 5. Process the booking with the SELECTED time
                // Note: Patient Name is hardcoded here, ideally fetch from patients.txt
                system.processBooking(pid, did, date, selectedTime, "Patient-"+pid);
                        }
            else if (choice == 2) {
                System.out.print("Patient ID: "); int pid = sc.nextInt(); sc.nextLine();
                System.out.print("Doctor ID: "); int did = sc.nextInt(); sc.nextLine();
                System.out.print("Date: "); String date = sc.nextLine();
                System.out.print("Time: "); String time = sc.nextLine();
                system.cancelAppointment(pid, did, date, time);
            }
            else if (choice == 3) {
                System.out.print("Patient ID: "); int pid = sc.nextInt(); sc.nextLine();
                System.out.print("CURRENT Doctor ID: "); int did = sc.nextInt(); sc.nextLine();
                System.out.print("CURRENT Date: "); String date = sc.nextLine();
                System.out.print("CURRENT Time: "); String time = sc.nextLine();
                system.reschedule(pid, did, date, time);
            }
            else if (choice == 4) system.confirmedQueue.display();
            else if (choice == 5) system.waitingQueue.display();
            
            else if (choice == 6) {
            System.out.println("Returning to main menu...\n");
            break;
        }
        }
    }
}