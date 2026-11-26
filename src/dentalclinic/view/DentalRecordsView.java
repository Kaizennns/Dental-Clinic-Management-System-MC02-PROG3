package dentalclinic.view;

import dentalclinic.model.enums.ToothType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class DentalRecordsView {

    private ScrollPane scrollPane;
    private VBox contentBox;
    private ComboBox<String> patientFilter;
    private Button addRecordBtn;
    private Button logFindingBtn;
    private TableView<String> recordsTable;

    public DentalRecordsView() {
        contentBox = new VBox(20);
        contentBox.setPadding(new Insets(24, 28, 28, 28));
        contentBox.setStyle("-fx-background-color: #F1F5F9;");

        buildDentalRecordsView();

        scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    }

    private void buildDentalRecordsView() {
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Dental Records & Interactive Tooth Chart");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Click any tooth (1–32) to inspect its anatomy, condition, diagnoses, and treatments.");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setTextFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        patientFilter = new ComboBox<>();
        patientFilter.getItems().addAll("All Patients (Clinic-Wide Chart)");
        patientFilter.setValue("All Patients (Clinic-Wide Chart)");
        patientFilter.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #CBD5E1;" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 6 10;" +
                        "-fx-font-size: 13px;"
        );

        addRecordBtn = new Button("+ Add Dental Record");
        addRecordBtn.setStyle(
                "-fx-background-color: #3B82F6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 7;"
        );

        header.getChildren().addAll(titleBox, headerSpacer, patientFilter, addRecordBtn);

        HBox middleRow = new HBox(18);
        middleRow.setAlignment(Pos.TOP_LEFT);

        VBox odontogramCard = buildOdontogramCard();
        HBox.setHgrow(odontogramCard, Priority.ALWAYS);

        VBox inspectorCard = buildInspectorCard();
        inspectorCard.setPrefWidth(460);
        inspectorCard.setMinWidth(420);

        middleRow.getChildren().addAll(odontogramCard, inspectorCard);

        VBox recordsLogCard = buildRecordsLogCard();
        contentBox.getChildren().addAll(header, middleRow, recordsLogCard);
    }

    public VBox buildOdontogramCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        HBox cardHeader = new HBox(12);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        Label chartTitle = new Label("UNIVERSAL ADULT ODONTOGRAM (1–32)");
        chartTitle.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        chartTitle.setTextFill(Color.web("#334155"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox legend = new HBox(14,
                createLegendItem("#EF4444", "High Priority"),
                createLegendItem("#F59E0B", "Recorded / Treated"),
                createLegendItem("#CBD5E1", "Healthy")
        );
        legend.setAlignment(Pos.CENTER_RIGHT);
        cardHeader.getChildren().addAll(chartTitle, spacer, legend);

        HBox upperLabels = new HBox();
        Label q1Label = new Label("UPPER RIGHT (Q1: #1–#8)");
        q1Label.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        q1Label.setTextFill(Color.web("#94A3B8"));

        Region upperSpacer = new Region();
        HBox.setHgrow(upperSpacer, Priority.ALWAYS);

        Label q2Label = new Label("UPPER LEFT (Q2: #9–#16)");
        q2Label.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        q2Label.setTextFill(Color.web("#94A3B8"));
        upperLabels.getChildren().addAll(q1Label, upperSpacer, q2Label);

        // Upper arch container displaying teeth #1–#16 from left to right
        HBox upperArchRow = new HBox(5);
        upperArchRow.setAlignment(Pos.CENTER);
        upperArchRow.setPadding(new Insets(10, 8, 10, 8));
        upperArchRow.setStyle(
                "-fx-background-color: #F8FAFC;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        // Populate upper teeth buttons
        for (int t = 1; t <= 16; t++) {
            Button toothBtn = createToothButton(t, t == 1);
            HBox.setHgrow(toothBtn, Priority.ALWAYS);
            upperArchRow.getChildren().add(toothBtn);
        }
        // Lower arch container displaying teeth #32–#17 from left to right
        HBox lowerArchRow = new HBox(5);
        lowerArchRow.setAlignment(Pos.CENTER);
        lowerArchRow.setPadding(new Insets(10, 8, 10, 8));
        lowerArchRow.setStyle(
                "-fx-background-color: #F8FAFC;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        // Populate lower teeth buttons
        for (int t = 32; t >= 17; t--) {
            Button toothBtn = createToothButton(t, false);
            HBox.setHgrow(toothBtn, Priority.ALWAYS);
            lowerArchRow.getChildren().add(toothBtn);
        }

        // Labels for lower teeth
        HBox lowerLabels = new HBox();
        Label q4Label = new Label("LOWER RIGHT (Q4: #32–#25)");
        q4Label.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        q4Label.setTextFill(Color.web("#94A3B8"));

        Region lowerSpacer = new Region();
        HBox.setHgrow(lowerSpacer, Priority.ALWAYS);

        Label q3Label = new Label("LOWER LEFT (Q3: #24–#17)");
        q3Label.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        q3Label.setTextFill(Color.web("#94A3B8"));
        lowerLabels.getChildren().addAll(q4Label, lowerSpacer, q3Label);

        card.getChildren().addAll(cardHeader, upperLabels, upperArchRow, lowerArchRow, lowerLabels);
        return card;
    }


    // Builds the right-hand Tooth Inspector panel
    public VBox buildInspectorCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        // Top header row containing tooth identification, anatomical metadata, and the "+ Log Finding" action button
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox toothTitleBox = new VBox(4);
        HBox badgeRow = new HBox(8);
        badgeRow.setAlignment(Pos.CENTER_LEFT);

        Label toothBadge = new Label("Tooth #1");
        toothBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        toothBadge.setTextFill(Color.WHITE);
        toothBadge.setPadding(new Insets(4, 10, 4, 10));
        toothBadge.setStyle("-fx-background-color: #2563EB; -fx-background-radius: 6;");

        Label toothName = new Label("Third Molar (Wisdom)");
        toothName.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        toothName.setTextFill(Color.web("#0F172A"));
        badgeRow.getChildren().addAll(toothBadge, toothName);

        // FDI notation, tooth classification, quadrant, and current clinical condition
        Label toothMeta = new Label("FDI #18 • Molar • Upper Right (Q1) • Condition: Healthy");
        toothMeta.setFont(Font.font("Arial", 12));
        toothMeta.setTextFill(Color.web("#64748B"));

        toothTitleBox.getChildren().addAll(badgeRow, toothMeta);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        logFindingBtn = new Button("+ Log Finding");
        logFindingBtn.setStyle(
                "-fx-background-color: #EFF6FF;" +
                        "-fx-text-fill: #2563EB;" +
                        "-fx-border-color: #BFDBFE;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 6 12;"
        );
        // Assemble the inspector header with the tooth title on the left and + Log Finding button on the right
        topRow.getChildren().addAll(toothTitleBox, spacer, logFindingBtn);

        // Card container for the tooth's latest clinical diagnosis and observation notes
        VBox findingBox = new VBox(6);
        findingBox.setPadding(new Insets(12));
        findingBox.setStyle(
                "-fx-background-color: #F8FAFC;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        // Diagnosis title and recorded date row (defaulting to healthy/no pathology)
        HBox findingHeader = new HBox();
        Label diagnosisLabel = new Label("Healthy / No Recorded Pathology");
        diagnosisLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        diagnosisLabel.setTextFill(Color.web("#0F172A"));

        Region findingSpacer = new Region();
        HBox.setHgrow(findingSpacer, Priority.ALWAYS);

        Label dateLabel = new Label("—");
        dateLabel.setFont(Font.font("Arial", 11));
        dateLabel.setTextFill(Color.web("#64748B"));
        findingHeader.getChildren().addAll(diagnosisLabel, findingSpacer, dateLabel);

        Label notesLabel = new Label("No clinical diagnoses or findings have been logged for Tooth #1 under the current filter.");
        notesLabel.setWrapText(true);
        notesLabel.setFont(Font.font("Arial", 12));
        notesLabel.setTextFill(Color.web("#475569"));

        findingBox.getChildren().addAll(findingHeader, notesLabel);

        // Section header for procedures linked to the selected tooth
        Label procSectionLabel = new Label("PROCEDURES ON TOOTH #1");
        procSectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        procSectionLabel.setTextFill(Color.web("#64748B"));

        // Container displaying treatments/procedures performed on the selected tooth
        VBox procListBox = new VBox(8);
        procListBox.setPadding(new Insets(12));
        procListBox.setStyle(
                "-fx-background-color: #F8FAFC;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        // Placeholder text shown when no treatments exist for this tooth
        Label emptyProcLabel = new Label("No procedures recorded for Tooth #1.");
        emptyProcLabel.setFont(Font.font("Arial", 12));
        emptyProcLabel.setTextFill(Color.web("#64748B"));
        procListBox.getChildren().add(emptyProcLabel);

        // Combine all inspector sections into the main card and return it
        card.getChildren().addAll(topRow, findingBox, procSectionLabel, procListBox);
        return card;
    }

    // Builds the bottom card containing the searchable clinical dental records table
    public VBox buildRecordsLogCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        // Header bar with log title on the left and live search box on the right
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        Label logTitle = new Label("Clinical Dental Records Log (0)");
        logTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        logTitle.setTextFill(Color.web("#0F172A"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField searchField = new TextField();
        searchField.setPromptText("Search records by diagnosis, notes, tooth #, visit type, or patient...");
        searchField.setPrefWidth(340);
        searchField.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-border-color: #CBD5E1;" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 7 12;" +
                        "-fx-font-size: 12px;"
        );

        header.getChildren().addAll(logTitle, spacer, searchField);

        // Table displaying clinical visit records
        recordsTable = new TableView<>();
        recordsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        recordsTable.setPlaceholder(new Label("No clinical dental records found."));
        recordsTable.setPrefHeight(280);

        // Custom Actions column with a Delete button for each populated row
        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = MainView.createDeleteButton();
            {
                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    getTableView().getItems().remove(item);
                });
            }

            // Show the delete button only on populated rows and leave empty rows blank
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });

        // Register all 9 columns in left-to-right order
        recordsTable.getColumns().addAll(
                new TableColumn<>("Record ID"),
                new TableColumn<>("Patient"),
                new TableColumn<>("Dentist"),
                new TableColumn<>("Visit Type"),
                new TableColumn<>("Blood Pressure"),
                new TableColumn<>("Tooth #"),
                new TableColumn<>("Diagnosis"),
                new TableColumn<>("Clinical Notes"),
                actionsCol
        );

        card.getChildren().addAll(header, recordsTable);
        return card;
    }

    // Creates an interactive odontogram button displaying the tooth number and 3-letter type code
    private Button createToothButton(int toothNumber, boolean isSelected) {
        // Extract the 3-letter abbreviation (e.g., INC, CAN, PRE, MOL) from the ToothType enum
        String typeCode = toothTypeFor(toothNumber).name().substring(0, 3);

        // Tooth number label (1–32), highlighted in blue when selected
        Label numLabel = new Label(String.valueOf(toothNumber));
        numLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        numLabel.setTextFill(isSelected ? Color.web("#2563EB") : Color.web("#334155"));

        // Tooth classification sub-label
        Label typeLabel = new Label(typeCode);
        typeLabel.setFont(Font.font("Arial", 9));
        typeLabel.setTextFill(isSelected ? Color.web("#2563EB") : Color.web("#64748B"));

        // Stack tooth number and type vertically inside the button
        VBox content = new VBox(2, numLabel, typeLabel);
        content.setAlignment(Pos.CENTER);

        Button btn = new Button();
        btn.setGraphic(content);
        btn.setPrefSize(38, 48);
        btn.setMinSize(34, 48);
        btn.setMaxWidth(Double.MAX_VALUE);

        // Apply active blue highlight or default neutral card styling based on selection state
        if (isSelected) {
            btn.setStyle(
                    "-fx-background-color: #EFF6FF;" +
                            "-fx-border-color: #3B82F6;" +
                            "-fx-border-width: 1.5;" +
                            "-fx-border-radius: 6;" +
                            "-fx-background-radius: 6;" +
                            "-fx-padding: 4 2;"
            );
        } else {
            btn.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-border-color: #CBD5E1;" +
                            "-fx-border-radius: 6;" +
                            "-fx-background-radius: 6;" +
                            "-fx-padding: 4 2;"
            );
        }
        return btn;
    }

    // Determines the ToothType classification for a given tooth number (1–32)
    private ToothType toothTypeFor(int number) {
        // Validate that the tooth number falls within the Universal adult dentition range
        if (number < 1 || number > 32) {
            throw new IllegalArgumentException("Tooth number must be between 1 and 32");
        }

        // Normalize the tooth number into a 1–8 midline-to-posterior quadrant position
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

        // Map the quadrant position (1 = central incisor up to 8 = third molar) to its ToothType
        if (position == 1 || position == 2) {
            return ToothType.INCISOR;
        } else if (position == 3) {
            return ToothType.CANINE;
        } else if (position == 4 || position == 5) {
            return ToothType.PREMOLAR;
        }
        return ToothType.MOLAR;
    }

    private HBox createLegendItem(String colorHex, String text) {
        Circle dot = new Circle(4, Color.TRANSPARENT);
        dot.setStroke(Color.web(colorHex));
        dot.setStrokeWidth(1.5);

        Label label = new Label(text);
        label.setFont(Font.font("Arial", 11));
        label.setTextFill(Color.web("#64748B"));

        HBox item = new HBox(5, dot, label);
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    public ScrollPane getView() {
        return scrollPane;
    }

    public ComboBox<String> getPatientFilter() {
        return patientFilter;
    }

    public Button getAddRecordBtn() {
        return addRecordBtn;
    }

    public Button getLogFindingBtn() {
        return logFindingBtn;
    }

    public TableView<String> getRecordsTable() {
        return recordsTable;
    }
}