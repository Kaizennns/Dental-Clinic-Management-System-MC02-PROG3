package dentalclinic.model.actors;

import dentalclinic.model.clinical.Tooth;
import dentalclinic.model.history.MedicalHistory;
import java.time.LocalDate;
import java.util.ArrayList;
import dentalclinic.model.enums.ToothType;

public class Patient extends Person {

    private String address;
    private String occupation;
    private String city;
    private String province;
    private String zipCode;
    private String bloodType;
    private boolean isTakingBirthControl;
    private boolean isNursing;
    private String emergencyContactName;
    private String emergencyContactNumber;
    private double discountRate;
    private MedicalHistory medicalHistory;
    private String guardianName;
    private ArrayList<Tooth> teeth;

    public Patient(int personID, String firstName, String middleName, String lastName,
            String contactNumber, String email, LocalDate dateOfBirth, String sex,
            String address, String city, String province, String zipCode,
            String occupation, String bloodType, String guardianName,
            String emergencyContactName, String emergencyContactNumber) {

        super(personID, firstName, middleName, lastName, contactNumber, email,
                dateOfBirth, sex);

        this.address = address;
        this.city = city;
        this.zipCode = zipCode;
        this.province = province;
        this.occupation = occupation;
        this.bloodType = bloodType;
        this.guardianName = guardianName;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactNumber = emergencyContactNumber;
        this.discountRate = 0.0;
        this.medicalHistory = new MedicalHistory();
        this.teeth = new ArrayList<>();
        populateTeeth();
    }

    private void populateTeeth() {
        for (int number = 1; number <= 32; number++) {
            teeth.add(new Tooth(0, number, toothTypeFor(number)));
        }
    }

    private ToothType toothTypeFor(int number) {
        if (number < 1 || number > 32) {
            throw new IllegalArgumentException("Tooth number must be between 1 and 32");
        }

        int position;
        if (number <= 8) {
            position = 9 - number;
        } else if (number <= 16) {
            position = number - 8;
        } else if (number <= 24) {
            position = 25 - number;
        } else {
            position = number - 24;
        }

        if (position == 1 || position == 2) {
            return ToothType.INCISOR;
        } else if (position == 3) {
            return ToothType.CANINE;
        } else if (position == 4 || position == 5) {
            return ToothType.PREMOLAR;
        }

        return ToothType.MOLAR;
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

    public String getZipCode() {
        return zipCode;
    }

    public String getBloodType() {
        return bloodType;
    }

    public String getGuardianName() {
        return guardianName;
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

    public Tooth getTooth(int toothNumber) {
        for (Tooth tooth : teeth) {
            if (tooth.getToothNumber() == toothNumber) {
                return tooth;
            }
        }
        return null;
    }

    public ArrayList<Tooth> getTeeth() {
        return new ArrayList<>(teeth); // returns a copy and not the original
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

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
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

        if (discountRate < 0 || discountRate > 100) {
            throw new IllegalArgumentException("Discount rate must be between 0 and 100.");
        }

        this.discountRate = discountRate;
    }

}
