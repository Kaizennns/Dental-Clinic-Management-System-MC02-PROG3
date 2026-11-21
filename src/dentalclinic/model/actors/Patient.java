package dentalclinic.model.actors;

import dentalclinic.model.history.MedicalHistory;
import java.time.LocalDate;

public class Patient extends Person {

    private String address;
    private String occupation;
    private String city;
    private String province;
    private int zipCode;
    private String bloodType;
    private boolean isPregnant;
    private boolean isTakingBirthControl;
    private boolean isNursing;
    private String emergencyContactName;
    private String emergencyContactNumber;
    private double discountRate;
    private MedicalHistory medicalHistory;

    public Patient(int personID, String firstName, String middleName, String lastName,
                  String contactNumber, String email, LocalDate dateOfBirth, String sex,
                  String address, String city, String province, int zipCode,
                  String occupation, String bloodType,
                  String emergencyContactName, String emergencyContactNumber){

        super(personID, firstName, middleName, lastName, contactNumber, email,
                dateOfBirth, sex);

        this.address = address;
        this.city = city;
        this.zipCode = zipCode;
        this.province = province;
        this.occupation = occupation;
        this.bloodType = bloodType;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactNumber = emergencyContactNumber;
        this.discountRate = 0.0;
        this.medicalHistory = new MedicalHistory();   // adjust if your constructor takes arguments
    }


    // GETTERS

    public String getAddress() {
        return address;
    }

    public String getOccupation() {
        return occupation;
    }

    public String getCity() {
        return city;
    }

    public String getProvince() {
        return province;
    }

    public int getZipCode() {
        return zipCode;
    }

    public String getBloodType() {
        return bloodType;
    }

    public boolean isPregnant() {
        return isPregnant;
    }

    public boolean isTakingBirthControl() {
        return isTakingBirthControl;
    }

    public boolean isNursing() {
        return isNursing;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public String getEmergencyContactNumber() {
        return emergencyContactNumber;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public MedicalHistory getMedicalHistory() {
        return medicalHistory;
    }


    // SETTERS

    public void setAddress(String address) {
        this.address = address;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public void setZipCode(int zipCode) {
        this.zipCode = zipCode;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public void setPregnant(boolean pregnant) {
        this.isPregnant = pregnant;
    }

    public void setTakingBirthControl(boolean takingBirthControl) {
        this.isTakingBirthControl = takingBirthControl;
    }

    public void setNursing(boolean nursing) {
        this.isNursing = nursing;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public void setEmergencyContactNumber(String emergencyContactNumber) {
        this.emergencyContactNumber = emergencyContactNumber;
    }

    public void setDiscountRate(double discountRate) {
        this.discountRate = discountRate;
    }

    public void setMedicalHistory(MedicalHistory medicalHistory) {
        this.medicalHistory = medicalHistory;
    }




}
