package com.mycompany.hospital_admission_system;
public class Inpatient extends Patient {

    private String wardNumber;
    private String bedNumber;

    public Inpatient(String patientId, String firstName, String lastName, int age,
                      String gender, String medicalCondition, String wardNumber, String bedNumber) {
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = bedNumber;
    }

    public String getWardNumber() {
        return wardNumber;
    }

    public void setWardNumber(String wardNumber) {
        this.wardNumber = wardNumber;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    /**
     * Overrides the superclass method to also display ward and bed information.
     */
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Ward Number      : " + (wardNumber == null ? "Not allocated" : wardNumber));
        System.out.println("Bed Number       : " + (bedNumber == null ? "Not allocated" : bedNumber));
    }
}
