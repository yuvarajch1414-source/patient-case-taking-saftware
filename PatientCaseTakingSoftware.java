import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

class Patient {
    String id;
    String name;
    int age;
    String gender;
    String contact;
    String complaints;
    String duration;
    String medicalHistory;
    String allergies;
    String medications;

    Patient(String id, String name, int age, String gender, String contact,
            String complaints, String duration, String medicalHistory,
            String allergies, String medications) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
        this.complaints = complaints;
        this.duration = duration;
        this.medicalHistory = medicalHistory;
        this.allergies = allergies;
        this.medications = medications;
    }

    void display() {
        System.out.println("\n----------- PATIENT CASE -----------");
        System.out.println("Patient ID       : " + id);
        System.out.println("Name             : " + name);
        System.out.println("Age              : " + age);
        System.out.println("Gender           : " + gender);
        System.out.println("Contact          : " + contact);
        System.out.println("Chief Complaints : " + complaints);
        System.out.println("Duration         : " + duration);
        System.out.println("Medical History  : " + medicalHistory);
        System.out.println("Allergies        : " + allergies);
        System.out.println("Medications      : " + medications);
        System.out.println("------------------------------------");
    }

    // Encode each field so special characters do not break the file format.
    String toFileLine() {
        return encode(id) + "|" + encode(name) + "|" + age + "|" + encode(gender)
                + "|" + encode(contact) + "|" + encode(complaints) + "|"
                + encode(duration) + "|" + encode(medicalHistory) + "|"
                + encode(allergies) + "|" + encode(medications);
    }

    private static String encode(String value) {
        return value.replace("%", "%25").replace("|", "%7C")
                    .replace("\n", "%0A").replace("\r", "%0D");
    }

    private static String decode(String value) {
        return value.replace("%0D", "\r").replace("%0A", "\n")
                    .replace("%7C", "|").replace("%25", "%");
    }

    static Patient fromFileLine(String line) {
        String[] data = line.split("\\|", -1);
        if (data.length != 10) {
            return null;
        }

        try {
            return new Patient(
                    decode(data[0]), decode(data[1]), Integer.parseInt(data[2]),
                    decode(data[3]), decode(data[4]), decode(data[5]),
                    decode(data[6]), decode(data[7]), decode(data[8]),
                    decode(data[9]));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

public class PatientCaseTakingSoftware {
    private static final String FILE_NAME = "patients.txt";
    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Patient> patients = new ArrayList<Patient>();

    public static void main(String[] args) {
        loadPatients();

        int choice;
        do {
            System.out.println("\n==================================");
            System.out.println("   PATIENT CASE TAKING SOFTWARE");
            System.out.println("==================================");
            System.out.println("1. Register Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. Search Patient by ID");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    registerPatient();
                    break;
                case 2:
                    viewAllPatients();
                    break;
                case 3:
                    searchPatient();
                    break;
                case 4:
                    savePatients();
                    System.out.println("Records saved. Exiting program. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please select 1 to 4.");
            }
        } while (choice != 4);

        sc.close();
    }

    private static void registerPatient() {
        System.out.println("\n--- PATIENT REGISTRATION ---");

        System.out.print("Enter patient ID: ");
        String id = sc.nextLine().trim();

        if (id.isEmpty()) {
            System.out.println("Patient ID cannot be empty.");
            return;
        }

        if (findPatient(id) != null) {
            System.out.println("This patient ID already exists.");
            return;
        }

        System.out.print("Enter patient name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.print("Enter age: ");
        int age = readInt();
        if (age < 0 || age > 130) {
            System.out.println("Please enter an age between 0 and 130.");
            return;
        }

        System.out.print("Enter gender: ");
        String gender = sc.nextLine().trim();

        System.out.print("Enter contact number: ");
        String contact = sc.nextLine().trim();

        System.out.print("Enter chief complaints/symptoms: ");
        String complaints = sc.nextLine().trim();
        if (complaints.isEmpty()) {
            System.out.println("Chief complaints cannot be empty.");
            return;
        }

        System.out.print("Enter symptom duration (e.g. 2 days): ");
        String duration = sc.nextLine().trim();

        System.out.print("Enter previous medical history (or None): ");
        String history = sc.nextLine().trim();

        System.out.print("Enter known allergies (or None): ");
        String allergies = sc.nextLine().trim();

        System.out.print("Enter current medications (or None): ");
        String medications = sc.nextLine().trim();

        Patient p = new Patient(id, name, age, gender, contact, complaints,
                duration, history, allergies, medications);
        patients.add(p);

        if (savePatients()) {
            System.out.println("Patient case registered successfully.");
        } else {
            patients.remove(p);
            System.out.println("Could not save the record. Registration was cancelled.");
        }
    }

    private static void viewAllPatients() {
        if (patients.isEmpty()) {
            System.out.println("No patient records found.");
            return;
        }

        System.out.println("\nTotal patient records: " + patients.size());
        for (Patient p : patients) {
            p.display();
        }
    }

    private static void searchPatient() {
        System.out.print("Enter patient ID to search: ");
        String id = sc.nextLine().trim();

        Patient p = findPatient(id);
        if (p == null) {
            System.out.println("Patient not found.");
        } else {
            p.display();
        }
    }

    private static Patient findPatient(String id) {
        for (Patient p : patients) {
            if (p.id.equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    private static int readInt() {
        while (true) {
            String input = sc.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid whole number: ");
            }
        }
    }

    private static boolean savePatients() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Patient p : patients) {
                writer.println(p.toFileLine());
            }
            return true;
        } catch (IOException e) {
            System.out.println("File error while saving records: " + e.getMessage());
            return false;
        }
    }

    private static void loadPatients() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Patient p = Patient.fromFileLine(line);
                if (p != null) {
                    patients.add(p);
                }
            }
            System.out.println("Loaded " + patients.size() + " saved patient record(s).");
        } catch (IOException e) {
            System.out.println("Could not load patient file: " + e.getMessage());
        }
    }
}
