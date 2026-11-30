package dentalclinic.model.actors;

import dentalclinic.model.clinical.Tooth;
import dentalclinic.model.history.MedicalHistory;
import java.time.LocalDate;
import java.util.ArrayList;
import dentalclinic.model.enums.ToothType;
import dentalclinic.model.interfaces.Discountable;

public class Patient extends Person implements Discountable {

    private String address;
    private String occupation;
    private String city;
    private String province;
    private String zipCode;
    private String bloodType;
    private String emergencyContactName;
    private String emergencyContactNumber;
    private double discountRate;
    private MedicalHistory medicalHistory;
    private ArrayList<Tooth> teeth;

    // Constructor for NEW patients
    public Patient(int personID, String firstName, String middleName, String lastName,
                   String contactNumber, String email, LocalDate dateOfBirth, String sex,
                   String address, String city, String province, String zipCode,
                   String occupation, String bloodType,
                   String emergencyContactName, String emergencyContactNumber) {

        this(personID, firstName, middleName, lastName, contactNumber, email,
                dateOfBirth, sex, address, city, province, zipCode,
                occupation, bloodType, emergencyContactName, emergencyContactNumber,
                0, "", false, false, false, false, false, "", 0.0);
    }

    // Constructor for EXISTING patients loaded from MySQL
    public Patient(int personID, String firstName, String middleName, String lastName,
                   String contactNumber, String email, LocalDate dateOfBirth, String sex,
                   String address, String city, String province, String zipCode,
                   String occupation, String bloodType,
                   String emergencyContactName, String emergencyContactNumber,
                   int medicalHistoryID, String familyMedicalHistory,
                   boolean isSmoking, boolean isDrinkingAlcohol,
                   boolean isPregnant, boolean isNursing, boolean isTakingBirthControl,
                   String additionalNotes, double discountRate) {

        super(personID, firstName, middleName, lastName, contactNumber, email,
                dateOfBirth, sex);

        if (dateOfBirth == null) {
            throw new IllegalArgumentException("Date of birth is required for a patient.");
        }

        setAddress(address);
        setCity(city);
        setProvince(province);
        setZipCode(zipCode);
        setOccupation(occupation);
        setBloodType(bloodType);
        setEmergencyContactName(emergencyContactName);
        setEmergencyContactNumber(emergencyContactNumber);

        // Load the patient's actual discount rate
        setDiscountRate(discountRate);

        this.medicalHistory = new MedicalHistory(
                medicalHistoryID, familyMedicalHistory, isSmoking,
                isDrinkingAlcohol, isPregnant, isNursing, isTakingBirthControl,
                additionalNotes
        );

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

    // SETTERS (validated)

    public void setAddress(String address) {
        this.address = optionalText(address);
    }

    public void setOccupation(String occupation) {
        this.occupation = optionalText(occupation);
    }

    public void setCity(String city) {
        this.city = optionalText(city);
    }

    public void setProvince(String province) {
        this.province = optionalText(province);
    }

    public void setZipCode(String zipCode) {
        String cleanedZipCode = optionalText(zipCode);
        if (!cleanedZipCode.isEmpty() && !cleanedZipCode.matches("^[0-9]{3,10}$")) {
            throw new IllegalArgumentException("Zip code must contain digits only.");
        }
        this.zipCode = cleanedZipCode;
    }

    public void setBloodType(String bloodType) {
        String cleanedBloodType = optionalText(bloodType).toUpperCase();
        if (!cleanedBloodType.isEmpty() && !cleanedBloodType.matches("^(A|B|AB|O)[+-]$")) {
            throw new IllegalArgumentException("Blood type must be A, B, AB or O followed by + or -.");
        }
        this.bloodType = cleanedBloodType;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = optionalText(emergencyContactName);
    }

    public void setEmergencyContactNumber(String emergencyContactNumber) {
        this.emergencyContactNumber = optionalPhone(emergencyContactNumber, "Emergency contact number");
    }

    public void setDiscountRate(double discountRate) {

        if (discountRate < 0 || discountRate > 100) {
            throw new IllegalArgumentException("Discount rate must be between 0 and 100.");
        }

        this.discountRate = discountRate;
    }

    public void setTeeth(ArrayList<Tooth> loadedTeeth) {
        if (loadedTeeth == null || loadedTeeth.size() != 32) {
            throw new IllegalArgumentException("A patient must have exactly 32 teeth.");
        }
        this.teeth = new ArrayList<>(loadedTeeth);
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    @Override
    public String getSummary() {
        String place = city.isEmpty() ? "" : " | " + city;
        return super.getSummary() + place;
    }

    @Override
    public double calculateDiscount(double subtotal, double discountPercentage) {
        return subtotal * (discountPercentage / 100);
    }

    @Override
    public double getDiscountAmount() {
        return getDiscountRate();
    }
}