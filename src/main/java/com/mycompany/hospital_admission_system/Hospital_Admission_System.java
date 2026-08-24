package com.mycompany.hospital_admission_system;
import java.util.List;
import java.util.Scanner;

public class Hospital_Admission_System {
    private static HospitalService service = new HospitalService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    patientManagementMenu();
                    break;
                case "2":
                    bedManagementMenu();
                    break;
                case "3":
                    reportsMenu();
                    break;
                case "0":
                    running = false;
                    System.out.println("You have sucessfully loaded all details, Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n========================================");
        System.out.println(" MediCare Hospital Admission System");
        System.out.println("=========================================");
        System.out.println("1. Patient Management");
        System.out.println("2. Bed Management");
        System.out.println("3. Reports");
        System.out.println("0. Exit");
        System.out.print("Select an option: ");
    }

    // ===================== Patient Management =====================

    private static void patientManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n***** Patient Management *****");
            System.out.println("1. Register Patient");
            System.out.println("2. Search Patient");
            System.out.println("3. Update Patient");
            System.out.println("4. Delete Patient");
            System.out.println("5. Display All Patients");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    registerPatient();
                    break;
                case "2":
                    searchPatientMenu();
                    break;
                case "3":
                    updatePatientMenu();
                    break;
                case "4":
                    deletePatientMenu();
                    break;
                case "5":
                    service.displayAllPatients();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void registerPatient() {
        System.out.println("\n***** Register New Patient *****");
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine().trim();

        if (service.isDuplicatePatientId(id)) {
            System.out.println("Error: A patient with this ID already exists.");
            return;
        }

        System.out.print("Enter First Name: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Enter Last Name: ");
        String lastName = scanner.nextLine().trim();

        int age = readInt("Enter Age: ");

        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine().trim();
        System.out.print("Enter Medical Condition: ");
        String condition = scanner.nextLine().trim();

        PatientCategory category = readCategory();

        Patient patient;
        if (category == PatientCategory.INPATIENT) {
            patient = new Inpatient(id, firstName, lastName, age, gender, condition, null, null);
        } else {
            patient = new Patient(id, firstName, lastName, age, gender, condition, category);
        }

        boolean success = service.registerPatient(patient);
        System.out.println(success ? "Patient registered successfully."
                : "Error: Could not register patient (duplicate ID).");
    }

    private static PatientCategory readCategory() {
        PatientCategory[] categories = PatientCategory.values();
        while (true) {
            System.out.println("Select Patient Category:");
            for (int i = 0; i < categories.length; i++) {
                System.out.println((i + 1) + ". " + categories[i].name());
            }
            System.out.print("Choice: ");
            String choice = scanner.nextLine().trim();
            try {
                int index = Integer.parseInt(choice) - 1;
                if (index >= 0 && index < categories.length) {
                    return categories[index];
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("Invalid choice, try again.");
        }
    }

    private static void searchPatientMenu() {
        System.out.print("\nEnter Patient ID to search: ");
        String id = scanner.nextLine().trim();
        Patient p = service.searchPatient(id);
        if (p == null) {
            System.out.println("Patient not found.");
        } else {
            p.displayDetails();
        }
    }

    private static void updatePatientMenu() {
        System.out.print("\nEnter Patient ID to update: ");
        String id = scanner.nextLine().trim();
        Patient p = service.searchPatient(id);
        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }
        System.out.println("Leave a field blank to keep its current value.");

        System.out.print("First Name [" + p.getFirstName() + "]: ");
        String firstName = scanner.nextLine().trim();
        if (firstName.isEmpty()) firstName = p.getFirstName();

        System.out.print("Last Name [" + p.getLastName() + "]: ");
        String lastName = scanner.nextLine().trim();
        if (lastName.isEmpty()) lastName = p.getLastName();

        System.out.print("Age [" + p.getAge() + "]: ");
        String ageStr = scanner.nextLine().trim();
        int age;
        try {
            age = ageStr.isEmpty() ? p.getAge() : Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            System.out.println("Invalid age entered, keeping previous value.");
            age = p.getAge();
        }

        System.out.print("Gender [" + p.getGender() + "]: ");
        String gender = scanner.nextLine().trim();
        if (gender.isEmpty()) gender = p.getGender();

        System.out.print("Medical Condition [" + p.getMedicalCondition() + "]: ");
        String condition = scanner.nextLine().trim();
        if (condition.isEmpty()) condition = p.getMedicalCondition();

        service.updatePatient(id, firstName, lastName, age, gender, condition);
        System.out.println("Patient updated successfully.");
    }

    private static void deletePatientMenu() {
        System.out.print("\nEnter Patient ID to delete: ");
        String id = scanner.nextLine().trim();
        boolean success = service.deletePatient(id);
        System.out.println(success ? "Patient deleted successfully." : "Patient not found.");
    }

    // ===================== Bed Management =====================

    private static void bedManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n***** Bed Management *****");
            System.out.println("1. Allocate Bed to Inpatient");
            System.out.println("2. Release Bed (Discharge Patient)");
            System.out.println("3. Display Ward Layout");
            System.out.println("4. Display Available Beds");
            System.out.println("5. Display Occupied Beds");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    allocateBedMenu();
                    break;
                case "2":
                    releaseBedMenu();
                    break;
                case "3":
                    service.getWard().displayWardLayout();
                    break;
                case "4":
                    service.getWard().displayAvailableBeds();
                    break;
                case "5":
                    service.getWard().displayOccupiedBeds();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void allocateBedMenu() {
        if (!service.getWard().hasAvailableBed()) {
            System.out.println("No beds available. Cannot allocate.");
            return;
        }
        System.out.print("\nEnter Patient ID: ");
        String id = scanner.nextLine().trim();
        Patient p = service.searchPatient(id);
        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }
        if (!(p instanceof Inpatient)) {
            System.out.println("Error: Only Inpatients may be allocated a bed.");
            return;
        }

        service.getWard().displayAvailableBeds();
        System.out.print("Enter Bed Number to allocate (e.g. B01): ");
        String bedNumber = scanner.nextLine().trim().toUpperCase();

        if (!service.getWard().bedExists(bedNumber)) {
            System.out.println("Error: Bed does not exist.");
            return;
        }
        if (!service.getWard().isBedAvailable(bedNumber)) {
            System.out.println("Error: Bed is already occupied.");
            return;
        }

        boolean success = service.allocateBed(id, bedNumber);
        System.out.println(success ? "Bed allocated successfully." : "Error: Could not allocate bed.");
    }

    private static void releaseBedMenu() {
        System.out.print("\nEnter Patient ID being discharged: ");
        String id = scanner.nextLine().trim();
        boolean success = service.releaseBed(id);
        System.out.println(success ? "Bed released successfully."
                : "Error: Could not release bed (patient not found or has no bed).");
    }

    // ===================== Reports =====================

    private static void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n***** Reports *****");
            System.out.println("1. Display All Registered Patients");
            System.out.println("2. Display All Available Beds");
            System.out.println("3. Display All Occupied Beds");
            System.out.println("4. Display Summary (totals & occupancy %)");
            System.out.println("5. Display Patients Sorted by Surname");
            System.out.println("6. Display Patients Sorted by Patient ID");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    service.displayAllPatients();
                    break;
                case "2":
                    service.getWard().displayAvailableBeds();
                    break;
                case "3":
                    service.getWard().displayOccupiedBeds();
                    break;
                case "4":
                    service.displayReportSummary();
                    break;
                case "5":
                    displaySortedPatients(service.getPatientsSortedBySurname());
                    break;
                case "6":
                    displaySortedPatients(service.getPatientsSortedById());
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void displaySortedPatients(List<Patient> sortedList) {
        if (sortedList.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        for (Patient p : sortedList) {
            p.displayDetails();
        }
    }

    // ===================== Helper =====================

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }
}
