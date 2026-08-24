package com.mycompany.hospital_admission_system;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Feature 5: Unit Testing.
 * Covers patient CRUD operations, bed allocation/release, duplicate/boundary
 * validation, and sorting, as required by the assignment brief.
 */
public class HospitalServiceTest {

    private HospitalService service;

    @BeforeEach
    void setUp() {
        service = new HospitalService();
    }

    // ----- Operation Tests -----

    @Test
    void testRegisterPatient() {
        Patient p = new Patient("P001", "Thabo", "Zulu", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        boolean result = service.registerPatient(p);
        assertTrue(result);
        assertEquals(1, service.getPatients().size());
    }

    @Test
    void testSearchPatient() {
        Patient p = new Patient("P002", "Nomvula", "Khumalo", 40, "Female", "Diabetes", PatientCategory.OUTPATIENT);
        service.registerPatient(p);
        Patient found = service.searchPatient("P002");
        assertNotNull(found);
        assertEquals("Khumalo", found.getLastName());
    }

    @Test
    void testUpdatePatient() {
        Patient p = new Patient("P003", "Lindiwe", "Ndlovu", 22, "Female", "Asthma", PatientCategory.OUTPATIENT);
        service.registerPatient(p);
        boolean result = service.updatePatient("P003", "Lindiwe", "Ndlovu", 23, "Female", "Controlled Asthma");
        assertTrue(result);
        assertEquals(23, service.searchPatient("P003").getAge());
        assertEquals("Controlled Asthma", service.searchPatient("P003").getMedicalCondition());
    }

    @Test
    void testDeletePatient() {
        Patient p = new Patient("P004", "Sibusiso", "Mokoena", 50, "Male", "Hypertension", PatientCategory.OUTPATIENT);
        service.registerPatient(p);
        boolean result = service.deletePatient("P004");
        assertTrue(result);
        assertNull(service.searchPatient("P004"));
    }

    @Test
    void testDeletingInpatientReleasesTheirBed() {
        Inpatient inpatient = new Inpatient("P040", "Bongani", "Radebe", 29, "Male", "Fracture", null, null);
        service.registerPatient(inpatient);
        service.allocateBed("P040", "B05");
        assertFalse(service.getWard().isBedAvailable("B05"));

        service.deletePatient("P040");
        assertTrue(service.getWard().isBedAvailable("B05"));
    }

    // ----- Bed Management Tests -----

    @Test
    void testAllocateBedToInpatient() {
        Inpatient inpatient = new Inpatient("P005", "Zanele", "Mahlangu", 35, "Female", "Pneumonia", null, null);
        service.registerPatient(inpatient);
        boolean result = service.allocateBed("P005", "B01");
        assertTrue(result);
        assertEquals("B01", inpatient.getBedNumber());
        assertFalse(service.getWard().isBedAvailable("B01"));
    }

    @Test
    void testReleaseBed() {
        Inpatient inpatient = new Inpatient("P009", "Karabo", "Modise", 60, "Male", "Stroke Recovery", null, null);
        service.registerPatient(inpatient);
        service.allocateBed("P009", "B04");
        boolean result = service.releaseBed("P009");
        assertTrue(result);
        assertNull(inpatient.getBedNumber());
        assertTrue(service.getWard().isBedAvailable("B04"));
    }

    // ----- Validation and Boundary Tests -----

    @Test
    void testPreventDuplicatePatientId() {
        Patient p1 = new Patient("P001", "Thabo", "Zulu", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        Patient p2 = new Patient("P001", "Sipho", "Dube", 25, "Male", "Cold", PatientCategory.EMERGENCY);
        service.registerPatient(p1);
        boolean result = service.registerPatient(p2);
        assertFalse(result);
        assertEquals(1, service.getPatients().size());
    }

    @Test
    void testCannotAllocateBedToNonInpatient() {
        Patient p = new Patient("P006", "Andile", "Cele", 28, "Male", "Checkup", PatientCategory.OUTPATIENT);
        service.registerPatient(p);
        boolean result = service.allocateBed("P006", "B02");
        assertFalse(result);
    }

    @Test
    void testPreventAllocatingOccupiedBed() {
        Inpatient p1 = new Inpatient("P007", "Jabu", "Nkosi", 45, "Male", "Surgery Recovery", null, null);
        Inpatient p2 = new Inpatient("P008", "Precious", "Sithole", 33, "Female", "Malaria", null, null);
        service.registerPatient(p1);
        service.registerPatient(p2);
        service.allocateBed("P007", "B03");
        boolean result = service.allocateBed("P008", "B03");
        assertFalse(result);
    }

    @Test
    void testPreventBedAllocationWhenAllBedsOccupied() {
        for (int i = 1; i <= 20; i++) {
            String id = "P1" + String.format("%02d", i);
            Inpatient inpatient = new Inpatient(id, "First" + i, "Last" + i, 20 + i, "Male", "Condition", null, null);
            service.registerPatient(inpatient);
            String bedNumber = String.format("B%02d", i);
            service.allocateBed(id, bedNumber);
        }
        assertFalse(service.getWard().hasAvailableBed());

        Inpatient extraPatient = new Inpatient("P199", "Extra", "Patient", 40, "Female", "Condition", null, null);
        service.registerPatient(extraPatient);
        boolean result = service.allocateBed("P199", "B01");
        assertFalse(result);
    }

    @Test
    void testOccupancyPercentage() {
        Inpatient inpatient = new Inpatient("P030", "Test", "Patient", 30, "Male", "Cond", null, null);
        service.registerPatient(inpatient);
        service.allocateBed("P030", "B01");
        double percentage = service.getWard().getOccupancyPercentage();
        assertEquals(5.0, percentage, 0.01); 
    }

    // ----- Sorting Tests -----

    @Test
    void testSortPatientsBySurname() {
        service.registerPatient(new Patient("P010", "A", "Zulu", 20, "Male", "Cond", PatientCategory.OUTPATIENT));
        service.registerPatient(new Patient("P011", "B", "Adams", 21, "Female", "Cond", PatientCategory.OUTPATIENT));
        service.registerPatient(new Patient("P012", "C", "Mokoena", 22, "Male", "Cond", PatientCategory.OUTPATIENT));

        List<Patient> sorted = service.getPatientsSortedBySurname();
        assertEquals("Adams", sorted.get(0).getLastName());
        assertEquals("Mokoena", sorted.get(1).getLastName());
        assertEquals("Zulu", sorted.get(2).getLastName());
    }

    @Test
    void testSortPatientsById() {
        service.registerPatient(new Patient("P020", "A", "Zulu", 20, "Male", "Cond", PatientCategory.OUTPATIENT));
        service.registerPatient(new Patient("P015", "B", "Adams", 21, "Female", "Cond", PatientCategory.OUTPATIENT));
        service.registerPatient(new Patient("P018", "C", "Mokoena", 22, "Male", "Cond", PatientCategory.OUTPATIENT));

        List<Patient> sorted = service.getPatientsSortedById();
        assertEquals("P015", sorted.get(0).getPatientId());
        assertEquals("P018", sorted.get(1).getPatientId());
        assertEquals("P020", sorted.get(2).getPatientId());
    }
}