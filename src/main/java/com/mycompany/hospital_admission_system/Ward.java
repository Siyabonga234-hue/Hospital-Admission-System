package com.mycompany.hospital_admission_system;
public class Ward {

    public static final int ROWS = 4;
    public static final int COLS = 5;
    public static final String WARD_NUMBER = "Ward 1";

    private Bed[][] beds;

    public Ward() {
        beds = new Bed[ROWS][COLS];
        int bedCounter = 1;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                String label = String.format("B%02d", bedCounter);
                beds[r][c] = new Bed(label);
                bedCounter++;
            }
        }
    }

    public String getWardNumber() {
        return WARD_NUMBER;
    }

    private Bed findBed(String bedNumber) {
        if (bedNumber == null) {
            return null;
        }
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (beds[r][c].getBedNumber().equalsIgnoreCase(bedNumber)) {
                    return beds[r][c];
                }
            }
        }
        return null;
    }

    public boolean bedExists(String bedNumber) {
        return findBed(bedNumber) != null;
    }

    public boolean isBedAvailable(String bedNumber) {
        Bed bed = findBed(bedNumber);
        return bed != null && !bed.isOccupied();
    }

    public boolean hasAvailableBed() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (!beds[r][c].isOccupied()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Allocates the given bed to the given patient.
     * Prevents allocation if the bed does not exist or is already occupied.
     */
    public boolean allocateBed(String bedNumber, String patientId) {
        Bed bed = findBed(bedNumber);
        if (bed == null || bed.isOccupied()) {
            return false;
        }
        bed.occupy(patientId);
        return true;
    }

    public boolean releaseBed(String bedNumber) {
        Bed bed = findBed(bedNumber);
        if (bed == null || !bed.isOccupied()) {
            return false;
        }
        bed.release();
        return true;
    }

    /**
     * Releases whichever bed is occupied by the given patient (used on discharge).
     * @return the bed number that was released, or null if the patient had no bed.
     */
    public String releaseBedByPatientId(String patientId) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Bed bed = beds[r][c];
                if (bed.isOccupied() && bed.getPatientId().equals(patientId)) {
                    bed.release();
                    return bed.getBedNumber();
                }
            }
        }
        return null;
    }

    public void displayWardLayout() {
        System.out.println("\n===== Ward Layout (" + WARD_NUMBER + ") =====");
        for (int r = 0; r < ROWS; r++) {
            StringBuilder row = new StringBuilder();
            for (int c = 0; c < COLS; c++) {
                Bed bed = beds[r][c];
                String status = bed.isOccupied()
                        ? "[" + bed.getBedNumber() + " X]"
                        : "[" + bed.getBedNumber() + " O]";
                row.append(status).append(" ");
            }
            System.out.println(row.toString());
        }
        System.out.println("(O = Available, X = Occupied)");
    }

    public void displayAvailableBeds() {
        System.out.println("\n--- Available Beds ---");
        int count = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (!beds[r][c].isOccupied()) {
                    System.out.println(beds[r][c].getBedNumber());
                    count++;
                }
            }
        }
        if (count == 0) {
            System.out.println("No beds available.");
        }
    }

    public void displayOccupiedBeds() {
        System.out.println("\n--- Occupied Beds ---");
        int count = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Bed bed = beds[r][c];
                if (bed.isOccupied()) {
                    System.out.println(bed.getBedNumber() + " - Patient ID: " + bed.getPatientId());
                    count++;
                }
            }
        }
        if (count == 0) {
            System.out.println("No beds occupied.");
        }
    }

    public int getTotalBeds() {
        return ROWS * COLS;
    }

    public int getOccupiedBedCount() {
        int count = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (beds[r][c].isOccupied()) {
                    count++;
                }
            }
        }
        return count;
    }

    public int getAvailableBedCount() {
        return getTotalBeds() - getOccupiedBedCount();
    }

    public double getOccupancyPercentage() {
        return ((double) getOccupiedBedCount() / getTotalBeds()) * 100.0;
    }
}
