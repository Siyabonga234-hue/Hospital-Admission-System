package com.mycompany.hospital_admission_system;
import java.util.ArrayList;
import java.util.List;

/**
 * Core service layer tying together patient records and the ward.
 * Contains all business rules / validation for the assignment's five features.
 */
public class HospitalService {

    private List<Patient> patients;
    private Ward ward;

    public HospitalService() {
        patients = new ArrayList<>();
        ward = new Ward();
    }

    public Ward getWard() {
        return ward;
    }

    public List<Patient> getPatients() {
        return patients;
    }

    // ===================== Feature 1: Patient Management =====================

    public boolean isDuplicatePatientId(String patientId) {
        for (Patient p : patients) {
            if (p.getPatientId().equalsIgnoreCase(patientId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Registers a new patient. Prevents duplicate Patient IDs.
     */
    public boolean registerPatient(Patient patient) {
        if (isDuplicatePatientId(patient.getPatientId())) {
            return false;
        }
        patients.add(patient);
        return true;
    }

    public Patient searchPatient(String patientId) {
        for (Patient p : patients) {
            if (p.getPatientId().equalsIgnoreCase(patientId)) {
                return p;
            }
        }
        return null;
    }

    public boolean updatePatient(String patientId, String firstName, String lastName,
                                  int age, String gender, String medicalCondition) {
        Patient p = searchPatient(patientId);
        if (p == null) {
            return false;
        }
        p.setFirstName(firstName);
        p.setLastName(lastName);
        p.setAge(age);
        p.setGender(gender);
        p.setMedicalCondition(medicalCondition);
        return true;
    }

    public boolean deletePatient(String patientId) {
        Patient p = searchPatient(patientId);
        if (p == null) {
            return false;
        }
        if (p instanceof Inpatient) {
            ward.releaseBedByPatientId(patientId);
        }
        patients.remove(p);
        return true;
    }

    public void displayAllPatients() {
        if (patients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        System.out.println("\n===== All Registered Patients =====");
        for (Patient p : patients) {
            p.displayDetails();
        }
    }

    // ===================== Feature 2: Bed Management =====================

    /**
     * Allocates a bed to an Inpatient only. Prevents allocation for
     * Outpatients/Emergency patients, occupied beds, or when the ward is full.
     */
    public boolean allocateBed(String patientId, String bedNumber) {
        Patient p = searchPatient(patientId);
        if (p == null || !(p instanceof Inpatient)) {
            return false;
        }
        Inpatient inpatient = (Inpatient) p;
        if (inpatient.getBedNumber() != null) {
            return false;
        }
        if (!ward.hasAvailableBed()) {
            return false;
        }
        boolean allocated = ward.allocateBed(bedNumber, patientId);
        if (allocated) {
            inpatient.setBedNumber(bedNumber);
            inpatient.setWardNumber(ward.getWardNumber());
        }
        return allocated;
    }

    /**
     * Releases the bed occupied by the given patient (i.e. on discharge).
     */
    public boolean releaseBed(String patientId) {
        Patient p = searchPatient(patientId);
        if (p == null || !(p instanceof Inpatient)) {
            return false;
        }
        Inpatient inpatient = (Inpatient) p;
        String released = ward.releaseBedByPatientId(patientId);
        if (released != null) {
            inpatient.setBedNumber(null);
            return true;
        }
        return false;
    }

    // ===================== Feature 3: Reports =====================

    public void displayReportSummary() {
        System.out.println("\n===== Ward Report =====");
        System.out.println("Total Registered Patients : " + patients.size());
        System.out.println("Total Occupied Beds       : " + ward.getOccupiedBedCount());
        System.out.println("Total Available Beds      : " + ward.getAvailableBedCount());
        System.out.printf("Ward Occupancy Percentage : %.2f%%%n", ward.getOccupancyPercentage());
    }

    public List<Patient> getPatientsSortedBySurname() {
        Patient[] patientArray = patients.toArray(new Patient[0]);
        sortBySurname(patientArray);
        return arrayToList(patientArray);
    }

    public List<Patient> getPatientsSortedById() {
        Patient[] patientArray = patients.toArray(new Patient[0]);
        sortById(patientArray);
        return arrayToList(patientArray);
    }

    /**
     * Sorts the given array of patients by surname (bubble sort), demonstrating
     * passing an array to a method and using its length field.
     */
    private void sortBySurname(Patient[] patientArray) {
        for (int i = 0; i < patientArray.length - 1; i++) {
            for (int j = 0; j < patientArray.length - 1 - i; j++) {
                String currentSurname = patientArray[j].getLastName();
                String nextSurname = patientArray[j + 1].getLastName();
                if (currentSurname.compareToIgnoreCase(nextSurname) > 0) {
                    Patient temp = patientArray[j];
                    patientArray[j] = patientArray[j + 1];
                    patientArray[j + 1] = temp;
                }
            }
        }
    }

    /**
     * Sorts the given array of patients by Patient ID (bubble sort).
     */
    private void sortById(Patient[] patientArray) {
        for (int i = 0; i < patientArray.length - 1; i++) {
            for (int j = 0; j < patientArray.length - 1 - i; j++) {
                String currentId = patientArray[j].getPatientId();
                String nextId = patientArray[j + 1].getPatientId();
                if (currentId.compareToIgnoreCase(nextId) > 0) {
                    Patient temp = patientArray[j];
                    patientArray[j] = patientArray[j + 1];
                    patientArray[j + 1] = temp;
                }
            }
        }
    }

    private List<Patient> arrayToList(Patient[] patientArray) {
        List<Patient> list = new ArrayList<>();
        for (Patient p : patientArray) {
            list.add(p);
        }
        return list;
    }
}
