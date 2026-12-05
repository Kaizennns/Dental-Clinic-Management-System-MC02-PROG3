package dentalclinic.view;

import dentalclinic.model.enums.ToothCondition;
import dentalclinic.model.enums.ToothType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class DentalRecordsView {

    // Legend colors for the tooth chart
    public static final String COLOR_HIGH = "#D64545";
    public static final String COLOR_TREATED = "#E9A23B";
        public static final String COLOR_HEALTHY = "#B9C9C6";

    // Index 0 is empty because Tooth Position starts at 1
    private static final String[] POSITION_NAMES = {
            "", "Central incisor", "Lateral incisor", "Canine",
            "First premolar", "Second premolar",
            "First molar", "Second molar", "Third molar"
    };

    private ScrollPane scrollPane; // makes the page scrollable
    private VBox contentBox; // stores page content
    private ComboBox<String> patientFilter;
    private Button addRecordBtn;
    private Button logFindingBtn;
    private TextField searchField;
    private TableView<String> recordsTable;

    // Displays the total number of dental records
    private Label numberOfRecords;

    // Key       Values
    // 1        Button 1
    // 2        Button 2
    // 3        Button 3
    // Connects each tooth number to its corresponding button on the tooth chart
    private final Map<Integer, Button> toothButtons = new HashMap<>();
    private int selectedTooth = 1; // Tooth 1 is initially selected

    // Condition of each tooth for the patient currently shown in the chart
    // Key       Values
    // 1        DECAYED
    // 2        HEALTHY
    // 3        FILLED
    // 4        MISSING
    // Connects each tooth number to its current condition
    private final Map<Integer, ToothCondition> toothConditions = new HashMap<>();

    // Inspector labels that change when a tooth is selected
    private Label toothBadge;
    private Label toothName; // tooth position such as Central Incisor or Canine
    private Label toothMeta; // FDI
    private Label notesLabel; // recorded findings
    private Label chartTitle; //
    private Label diagnosisLabel;
    private Label dateLabel;
    private VBox procListBox; // stores the procedures performed on a specific tooth
    private Label procSectionLabel;

    // Accepts an integer representing the selected tooth number
    private Consumer<Integer> onToothSelected;

    // Accepts a String containing the selected dental record's information when the Edit button is clicked
    private Consumer<String> onEditAction;

    // Accepts a String containing the selected dental record's information when the delete button is clicked
    private Consumer<String> onDeleteAction;

    // Initializes the dental records root container and UI components
    public DentalRecordsView() {
        contentBox = UiStyle.page();

        buildDentalRecordsView();
        selectTooth(1);

        scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(UiStyle.SCROLL);
    }

    private void buildDentalRecordsView() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Dental Records");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        patientFilter = UiStyle.filterBox("All patients"); // Creates and styles a dropdown filter box
        addRecordBtn = UiStyle.primaryButton("Add Record"); // Creates and styles an add dental record button

        header.getChildren().addAll(title, headerSpacer, patientFilter, addRecordBtn);

        HBox middleRow = new HBox(12);
        middleRow.setAlignment(Pos.TOP_LEFT);

        VBox odontogramCard = buildOdontogramCard();
        HBox.setHgrow(odontogramCard, Priority.ALWAYS);

        VBox inspectorCard = buildInspectorCard();
        inspectorCard.setPrefWidth(420);
        inspectorCard.setMinWidth(380);

        middleRow.getChildren().addAll(odontogramCard, inspectorCard);

        VBox recordsLog = buildRecordsLogTable();
        contentBox.getChildren().addAll(header, middleRow, recordsLog);
    }

    // Creats the tooth chart
    public VBox buildOdontogramCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.setStyle(UiStyle.CARD);

        HBox cardHeader = new HBox(12);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        chartTitle = UiStyle.sectionTitle("Tooth chart");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox legend = new HBox(12,
                createLegendItem(COLOR_HIGH, "High priority"),
                createLegendItem(COLOR_TREATED, "Treated"),
                createLegendItem(COLOR_HEALTHY, "Healthy")
        );
        legend.setAlignment(Pos.CENTER_RIGHT);
        cardHeader.getChildren().addAll(chartTitle, spacer, legend);

        HBox upperLabels = new HBox();
        Label q1Label = UiStyle.secondaryText("Upper right (1 to 8)");
        Region upperSpacer = new Region();
        HBox.setHgrow(upperSpacer, Priority.ALWAYS);
        Label q2Label = UiStyle.secondaryText("Upper left (9 to 16)");
        upperLabels.getChildren().addAll(q1Label, upperSpacer, q2Label);

        HBox upperArchRow = new HBox(4);
        upperArchRow.setAlignment(Pos.CENTER);
        upperArchRow.setPadding(new Insets(8));
        upperArchRow.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6;");

        for (int i = 1; i <= 16; i++) {
            Button toothBtn = createToothButton(i);
            HBox.setHgrow(toothBtn, Priority.ALWAYS);
            upperArchRow.getChildren().add(toothBtn);
        }

        HBox lowerArchRow = new HBox(4);
        lowerArchRow.setAlignment(Pos.CENTER);
        lowerArchRow.setPadding(new Insets(8));
        lowerArchRow.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6;");

        for (int t = 32; t >= 17; t--) {
            Button toothBtn = createToothButton(t);
            HBox.setHgrow(toothBtn, Priority.ALWAYS);
            lowerArchRow.getChildren().add(toothBtn);
        }

        HBox lowerLabels = new HBox();
        Label q4Label = UiStyle.secondaryText("Lower right (32 to 25)");
        Region lowerSpacer = new Region();
        HBox.setHgrow(lowerSpacer, Priority.ALWAYS);
        Label q3Label = UiStyle.secondaryText("Lower left (24 to 17)");
        lowerLabels.getChildren().addAll(q4Label, lowerSpacer, q3Label);

        card.getChildren().addAll(cardHeader, upperLabels, upperArchRow, lowerArchRow, lowerLabels);
        return card;
    }

    // Creates the inspector card
    public VBox buildInspectorCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.setStyle(UiStyle.CARD);

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox toothTitleBox = new VBox(4);
        HBox badgeRow = new HBox(8);
        badgeRow.setAlignment(Pos.CENTER_LEFT);

        toothBadge = new Label("Tooth 1");
        toothBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        toothBadge.setTextFill(Color.WHITE);
        toothBadge.setPadding(new Insets(3, 9, 3, 9));
        toothBadge.setStyle("-fx-background-color: #2A9D8F; -fx-background-radius: 5;");

        toothName = new Label("Third molar");
        toothName.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        toothName.setTextFill(Color.web(UiStyle.TEXT));
        badgeRow.getChildren().addAll(toothBadge, toothName);

        toothMeta = UiStyle.secondaryText("FDI 18, molar, upper right");

        toothTitleBox.getChildren().addAll(badgeRow, toothMeta);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        logFindingBtn = UiStyle.secondaryButton("Log Finding");

        topRow.getChildren().addAll(toothTitleBox, spacer, logFindingBtn);

        VBox findingBox = new VBox(4);
        findingBox.setPadding(new Insets(10));
        findingBox.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6;");

        HBox findingHeader = new HBox();
        diagnosisLabel = new Label("No recorded diagnosis");
        diagnosisLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        diagnosisLabel.setTextFill(Color.web(UiStyle.TEXT));

        Region findingSpacer = new Region();
        HBox.setHgrow(findingSpacer, Priority.ALWAYS);

        dateLabel = UiStyle.secondaryText("No date");
        findingHeader.getChildren().addAll(diagnosisLabel, findingSpacer, dateLabel);

        notesLabel = UiStyle.secondaryText("No findings logged for tooth 1.");
        notesLabel.setWrapText(true);

        findingBox.getChildren().addAll(findingHeader, notesLabel);

        procSectionLabel = new Label("Procedures on tooth 1");
        procSectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        procSectionLabel.setTextFill(Color.web(UiStyle.TEXT));

        procListBox = new VBox(6);
        procListBox.setPadding(new Insets(10));
        procListBox.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6;");

        Label emptyProcLabel = UiStyle.secondaryText("No procedures recorded.");
        procListBox.getChildren().add(emptyProcLabel);

        card.getChildren().addAll(topRow, findingBox, procSectionLabel, procListBox);
        return card;
    }

    // Creates and styles the Dental Records table
    private VBox buildRecordsLogTable() {
        VBox log = new VBox(8);

        HBox logHeader = new HBox(10);
        logHeader.setAlignment(Pos.CENTER_LEFT);

        numberOfRecords = UiStyle.sectionTitle("Records (0)");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        searchField = UiStyle.searchField("Search records");
        searchField.setPrefWidth(300);

        logHeader.getChildren().addAll(numberOfRecords, spacer, searchField);

        recordsTable = new TableView<>();
        recordsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        recordsTable.setPlaceholder(new Label("No dental records found."));
        recordsTable.setPrefHeight(260);

        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(130);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = UiStyle.smallButton("Edit");
            private final Button deleteBtn = MainView.createDeleteButton();
            private final HBox actionButtons = new HBox(6, editBtn, deleteBtn);

            {
                actionButtons.setAlignment(Pos.CENTER);

                editBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    if (onEditAction != null) {
                        onEditAction.accept(item);
                    }
                });

                deleteBtn.setOnAction(e -> {
                    String item = getTableView().getItems().get(getIndex());
                    if (onDeleteAction != null) {
                        onDeleteAction.accept(item);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionButtons);
            }
        });

        recordsTable.getColumns().addAll(
                UiStyle.pipeColumn("Record ID", 0),
                UiStyle.pipeColumn("Patient", 1),
                UiStyle.pipeColumn("Dentist", 2),
                UiStyle.pipeColumn("Visit type", 3),
                UiStyle.pipeColumn("Blood pressure", 4),
                UiStyle.pipeColumn("Record date", 5),
                UiStyle.pipeColumn("Diagnosis", 6),
                UiStyle.pipeColumn("Notes", 7),
                actionsCol
        );

        log.getChildren().addAll(logHeader, recordsTable);
        return log;
    }

    // --- Tooth chart ---
    // Creates a tooth button to be displayed in our tooth chart
    private Button createToothButton(int toothNumber) {
        // Extracts only the first three characters of a tooth's type
        // For example: MOL, PRE, INC
        String typeCode = toothTypeFor(toothNumber).name().substring(0, 3);

        // Tooth Number
        Label numLabel = new Label(String.valueOf(toothNumber));
        numLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));

        // Tooth Type (3 letters only)
        Label typeLabel = new Label(typeCode);
        typeLabel.setFont(Font.font("Arial", 9));

        // Places the tooth number and tooth type on top of each other and centers them
        VBox content = new VBox(2, numLabel, typeLabel);
        content.setAlignment(Pos.CENTER);

        Button btn = new Button();
        btn.setGraphic(content);
        btn.setPrefSize(38, 48);
        btn.setMinSize(34, 48);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> {
            selectTooth(toothNumber);
            if (onToothSelected != null) {
                onToothSelected.accept(toothNumber);
            }
        });

        // Adds the tooth button we created into our HashMap with its corresponding tooth number
        toothButtons.put(toothNumber, btn);
        applyToothStyle(toothNumber);
        return btn;
    }

    // Selected tooth is teal. Other teeth are colored by condition:
    // decayed = red, filled = orange, healthy = grey, missing = faded
    // To change a tooth's appearance based on its condition and if its currently selected or not
    private void applyToothStyle(int toothNumber) {
        // Gets the tooth button associated with the given tooth number from the toothButtons hashmap
        Button btn = toothButtons.get(toothNumber);

        // Gets the current condition of the tooth from the tooth conditions hashmap
        ToothCondition condition = toothConditions.get(toothNumber);

        // Sets the default background and border colors
        String fill = "white";
        String accent = "transparent";

        // Changes the style of a tooth based on its condition
        if (condition == ToothCondition.DECAYED) {
            fill = "#FBE4E1";
            accent = COLOR_HIGH;
        } else if (condition == ToothCondition.FILLED) {
            fill = "#FCF0DC";
            accent = COLOR_TREATED;
        } else if (condition == ToothCondition.MISSING) {
            fill = "#E4E4E4";
            accent = "#8A8A8A";
        } else if (condition != null) {
            accent = COLOR_HEALTHY;
        }

        // Changes the background color to teal if the tooth is currently selected
        if (toothNumber == selectedTooth) {
            fill = "#2A9D8F"; // teal
        }

        btn.setStyle("-fx-background-color: " + fill + "; -fx-background-radius: 6;"
                + " -fx-border-color: " + accent + "; -fx-border-width: 0 0 4 0;"
                + " -fx-border-radius: 6; -fx-padding: 4 2;");

        // Makes the missing tooth appear faded
        if (condition == ToothCondition.MISSING) {
            btn.setOpacity(0.6);
        } else {
            btn.setOpacity(1.0);
        }

        VBox content = (VBox) btn.getGraphic();

        // Gets the tooth number label and tooth type label from the VBox
        Label numLabel = (Label) content.getChildren().get(0);
        Label typeLabel = (Label) content.getChildren().get(1);

        // Changes both label colors to white if tooth is currently selected
        if (toothNumber == selectedTooth){
            numLabel.setTextFill(Color.WHITE);
            typeLabel.setTextFill(Color.WHITE);
        } else {
            // Default color if not selected
            numLabel.setTextFill(Color.web(UiStyle.TEXT));
            typeLabel.setTextFill(Color.web(UiStyle.MUTED));
        }
    }

    // To select a tooth in the tooth chart and update the information displayed in the inspector panel and applies the appropriate
    // styling based on its selection status
    public void selectTooth(int toothNumber) {
        int previous = selectedTooth; // Remembers the previously selected tooth so we can change it back to its default color
        selectedTooth = toothNumber;

        applyToothStyle(previous); // Sets the previosly selected tooth back to its default color
        applyToothStyle(toothNumber); // Apply teal color to the current selected tooth

        toothBadge.setText("Tooth " + toothNumber);
        toothName.setText(POSITION_NAMES[positionOf(toothNumber)]);
        toothMeta.setText("FDI " + fdiNumber(toothNumber) + ", "
                + toothTypeFor(toothNumber).name().toLowerCase() + ", " + quadrantName(toothNumber));
        procSectionLabel.setText("Procedures on tooth " + toothNumber);
        showToothDetails("No recorded diagnosis", "No date",
                "No findings logged for tooth " + toothNumber + ".", new ArrayList<>());
    }

    // Shows a patient's teeth on the chart, colored by each tooth's condition
    public void showChart(String patientName, Map<Integer, ToothCondition> conditions) {
        chartTitle.setText("Tooth chart: " + patientName);

        toothConditions.clear(); // Removes the previously loaded tooth conditions
        toothConditions.putAll(conditions); // Stores the new patient's tooth conditions in the map
        refreshChartStyles(); // Updates the appearances of all tooth buttons based on the recorded conditions
    }

    // Back to a neutral chart when no patient is selected
    public void clearChart() {
        chartTitle.setText("Tooth chart");
        toothConditions.clear();
        refreshChartStyles(); // Update each tooth's style
        showToothDetails("No recorded diagnosis", "No date",
                "Select a patient to see tooth details.", new ArrayList<>());
    }

    // Refreshes the appearances of all 32 tooth buttons based on their recorded conditions
    private void refreshChartStyles() {
        for (int i = 1; i <= 32; i++) {
            applyToothStyle(i);

            ToothCondition condition = toothConditions.get(i);
            Button btn = toothButtons.get(i);

            if (condition == null) {
                btn.setTooltip(null);
            } else {
                String name = condition.name().charAt(0)
                        + condition.name().substring(1).toLowerCase();
                btn.setTooltip(new Tooltip("Tooth " + i + ": " + name));
            }
        }
    }

    // Fills the inspector on the right with the selected tooth's findings and procedures
    public void showToothDetails(String diagnosis, String date, String notes,
                                 ArrayList<String> procedures) {
        diagnosisLabel.setText(diagnosis);
        dateLabel.setText(date);
        notesLabel.setText(notes);

        procListBox.getChildren().clear();

        if (procedures == null || procedures.isEmpty()) {
            procListBox.getChildren().add(UiStyle.secondaryText("No procedures recorded."));
            return;
        }

        for (String procedure : procedures) {
            Label line = UiStyle.secondaryText(procedure);
            line.setWrapText(true);
            procListBox.getChildren().add(line);
        }
    }

    // Determines the position of a tooth from 1 to 8 based on its Universal tooth number
    private int positionOf(int number) {
        if (number <= 8) {
            return 9 - number;
        } else if (number <= 16) {
            return number - 8;
        } else if (number <= 24) {
            return 25 - number;
        }
        return number - 24;
    }

    // Determines the type of tooth based on its position in the dental chart
    private ToothType toothTypeFor(int number) {
        if (number < 1 || number > 32) {
            throw new IllegalArgumentException("Tooth number must be between 1 and 32");
        }

        // Gets the position of the tooth from the center of the mouth outward
        int position = positionOf(number);

        if (position == 1 || position == 2) {
            return ToothType.INCISOR;
        } else if (position == 3) {
            return ToothType.CANINE;
        } else if (position == 4 || position == 5) {
            return ToothType.PREMOLAR;
        }
        return ToothType.MOLAR;
    }

    // Universal tooth number (1 to 32) to FDI notation
    private int fdiNumber(int number) {
        if (number <= 8) {
            return 19 - number;
        } else if (number <= 16) {
            return number + 12;
        } else if (number <= 24) {
            return 55 - number;
        }
        return number + 16;
    }

    // Determines which quadrant of the mouth a tooth belongs to based on its tooth number
    private String quadrantName(int number) {
        if (number <= 8) {
            return "upper right";
        } else if (number <= 16) {
            return "upper left";
        } else if (number <= 24) {
            return "lower left";
        }
        return "lower right";
    }

    // Creates a legend item containing a colored circle and its corresponding label
    // colorHex - color of the dot
    // text - what the color means, like "Treated" or "Healthy"
    private HBox createLegendItem(String colorHex, String text) {
        Circle dot = new Circle(4, Color.web(colorHex));

        Label label = UiStyle.secondaryText(text);

        HBox item = new HBox(5, dot, label);
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    // Updates the number shown in the "Records" title
    public void setRecordCount(int count) {
        numberOfRecords.setText("Records (" + count + ")");
    }

    // Sets the action that should be performed when a tooth on the chart is clicked
    public void setOnToothSelected(Consumer<Integer> onToothSelected) {
        this.onToothSelected = onToothSelected;
    }

    // Sets the action that should be performed when an Edit button is clicked
    public void setOnEditAction(Consumer<String> onEditAction) {
        this.onEditAction = onEditAction;
    }

    // Sets the action that should be performed when a Delete button is clicked
    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    // Returns the ScrollPane that contains the entire Dental Records UI
    public ScrollPane getView() {
        return scrollPane;
    }

    // Returns the number of the tooth currently selected on the chart
    public int getSelectedTooth() {
        return selectedTooth;
    }

    // Returns the patient filer dropdown box
    public ComboBox<String> getPatientFilter() {
        return patientFilter;
    }

    // Returns the Add Record button
    public Button getAddRecordBtn() {
        return addRecordBtn;
    }

    // Returns the Log Finding button
    public Button getLogFindingBtn() {
        return logFindingBtn;
    }

    // Returns the search field where users can type in
    public TextField getSearchField() {
        return searchField;
    }

    // Returns the Dental Records table
    public TableView<String> getRecordsTable() {
        return recordsTable;
    }
}