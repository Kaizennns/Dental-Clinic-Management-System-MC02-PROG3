treatmentID  INT NOT NULL,

                                          PRIMARY KEY (toothID, treatmentID),

                                          CONSTRAINT fk_tooth_treatment_tooth
                                              FOREIGN KEY (toothID) REFERENCES tooth (toothID) ON DELETE CASCADE,
                                          CONSTRAINT fk_tooth_treatment_treatment
                                              FOREIGN KEY (treatmentID) REFERENCES treatment (treatmentID) ON DELETE CASCADE
);


-- ---------------------------------------------------------------------
-- 4. Billing
-- ---------------------------------------------------------------------

CREATE TABLE invoice (
                         invoiceID           INT AUTO_INCREMENT PRIMARY KEY,
                         patientID           INT            NOT NULL,
                         recordID            INT            NOT NULL UNIQUE,
                         invoiceDate         DATE           NOT NULL,
                         subtotal            DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
                         discountPercentage  DECIMAL(5,2)   NOT NULL DEFAULT 0.00,
                         discountAmount      DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
                         totalAmount         DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
                         invoiceStatus       VARCHAR(20)    NOT NULL DEFAULT 'UNPAID',
                         dueDate             DATE,

                         CONSTRAINT fk_invoice_patient FOREIGN KEY (patientID) REFERENCES patient (patientID),
                         CONSTRAINT fk_invoice_record  FOREIGN KEY (recordID)  REFERENCES dentalrecord (recordID),
                         CONSTRAINT chk_invoice_amounts CHECK (
                             subtotal >= 0 AND discountAmount >= 0
                                 AND discountPercentage BETWEEN 0 AND 100 AND totalAmount >= 0)
);

CREATE TABLE payment (
                         paymentID        INT AUTO_INCREMENT PRIMARY KEY,
                         invoiceID        INT            NOT NULL,
                         paymentDate      DATE           NOT NULL,
                         amount           DECIMAL(10,2)  NOT NULL,
                         paymentMethod    VARCHAR(30)    NOT NULL,
                         paymentStatus    VARCHAR(20)    NOT NULL DEFAULT 'COMPLETED',
                         referenceNumber  VARCHAR(50),

                         CONSTRAINT fk_payment_invoice FOREIGN KEY (invoiceID) REFERENCES invoice (invoiceID),
                         CONSTRAINT chk_payment_amount CHECK (amount > 0)
);


-- ---------------------------------------------------------------------
-- 5. Medical history (owns ALL the health flags of a patient)
-- ---------------------------------------------------------------------

CREATE TABLE medicalhistory (
                                medicalHistoryID      INT AUTO_INCREMENT PRIMARY KEY,
                                patientID             INT     NOT NULL UNIQUE,   -- one history per patient
                                recordDate            DATE,                      -- optional, PatientDAO does not set it
                                familyMedicalHistory  TEXT,
                                isSmoking             BOOLEAN NOT NULL DEFAULT FALSE,
                                isDrinkingAlcohol     BOOLEAN NOT NULL DEFAULT FALSE,
                                isPregnant            BOOLEAN NOT NULL DEFAULT FALSE,
                                isNursing             BOOLEAN NOT NULL DEFAULT FALSE,
                                isTakingBirthControl  BOOLEAN NOT NULL DEFAULT FALSE,
                                additionalNotes       TEXT,

                                CONSTRAINT fk_history_patient FOREIGN KEY (patientID)
                                    REFERENCES patient (patientID) ON DELETE CASCADE
);

CREATE TABLE allergy (
                         allergyID         INT AUTO_INCREMENT PRIMARY KEY,
                         medicalHistoryID  INT          NOT NULL,
                         allergen          VARCHAR(100) NOT NULL,
                         severity          VARCHAR(30),
                         reaction          VARCHAR(225),
                         dateIdentified    DATE,
                         notes             TEXT,

                         CONSTRAINT fk_allergy_history FOREIGN KEY (medicalHistoryID)
                             REFERENCES medicalhistory (medicalHistoryID) ON DELETE CASCADE
);

CREATE TABLE medicalcondition (
                                  medicalConditionID  INT AUTO_INCREMENT PRIMARY KEY,
                                  medicalHistoryID    INT          NOT NULL,
                                  conditionName       VARCHAR(100) NOT NULL,
                                  diagnosisDate       DATE,
                                  conditionStatus     VARCHAR(30),
                                  notes               TEXT,

                                  CONSTRAINT fk_condition_history FOREIGN KEY (medicalHistoryID)
                                      REFERENCES medicalhistory (medicalHistoryID) ON DELETE CASCADE
);

CREATE TABLE medication (
                            medicationID      INT AUTO_INCREMENT PRIMARY KEY,
                            medicalHistoryID  INT          NOT NULL,
                            medicationName    VARCHAR(100) NOT NULL,
                            dosage            VARCHAR(50),
                            frequency         VARCHAR(100),
                            startDate         DATE,
                            endDate           DATE,
                            medicationStatus  VARCHAR(30),
                            notes             TEXT,

                            CONSTRAINT fk_medication_history FOREIGN KEY (medicalHistoryID)
                                REFERENCES medicalhistory (medicalHistoryID) ON DELETE CASCADE
);

CREATE TABLE patientpastsurgeries (
                                      patientPastSurgeryID  INT AUTO_INCREMENT PRIMARY KEY,
                                      medicalHistoryID      INT          NOT NULL,
                                      surgeryName           VARCHAR(150) NOT NULL,
                                      surgeryDate           DATE,
                                      hospitalName          VARCHAR(150),
                                      notes                 TEXT,

                                      CONSTRAINT fk_surgery_history FOREIGN KEY (medicalHistoryID)
                                          REFERENCES medicalhistory (medicalHistoryID) ON DELETE CASCADE
);