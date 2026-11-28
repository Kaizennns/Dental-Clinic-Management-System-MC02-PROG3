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

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class DentalRecordsView {

    // Legend colors for the tooth chart
    public static final String COLOR_HIGH = "#D64545";
    public static final String COLOR_TREATED = "#E9A23B";
    public static final String COLOR_HEALTHY = "#B9C9C6";

    private static final String[] POSITION_NAMES = {
            "", "Central incisor", "Lateral incisor", "Canine",
            "First premolar", "Second premolar",
            "First molar", "Second molar", "Third molar"
    };

    private ScrollPane scrollPane;
    private VBox contentBox;
    private ComboBox<String> patientFilter;
    private Button addRecordBtn;
    private Button logFindingBtn;
    private TextField searchField;
    private TableView<String> recordsTable;

    // Tooth chart state
    private final Map<Integer, Button> toothButtons = new HashMap<>();
    private final Map<Integer, String> toothColors = new HashMap<>();
    private int selectedTooth = 1;

    // Inspector labels that change when a tooth is selected
    private Label toothBadge;
    private Label toothName;
    private Label toothMeta;
    private Label notesLabel;
    private Label procSectionLabel;

    private Consumer<Integer> onToothSelected;
    private Consumer<String> onEditAction;
    private Consumer<String> onDeleteAction;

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

        patientFilter = UiStyle.filterBox("All patients");
        addRecordBtn = UiStyle.primaryButton("Add Record");

        header.getChildren().addAll(title, headerSpacer, patientFilter, addRecordBtn);

        HBox middleRow = new HBox(12);
        middleRow.setAlignment(Pos.TOP_LEFT);

        VBox odontogramCard = buildOdontogramCard();
        HBox.setHgrow(odontogramCard, Priority.ALWAYS);

        VBox inspectorCard = buildInspectorCard();
        inspectorCard.setPrefWidth(420);
        inspectorCard.setMinWidth(380);

        middleRow.getChildren().addAll(odontogramCard, inspectorCard);

        VBox recordsLog = buildRecordsLog();
        contentBox.getChildren().addAll(header, middleRow, recordsLog);
    }

    public VBox buildOdontogramCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.setStyle(UiStyle.CARD);

        HBox cardHeader = new HBox(12);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        Label chartTitle = UiStyle.sectionTitle("Tooth chart");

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
        Label q1Label = UiStyle.muted("Upper right (1 to 8)");
        Region upperSpacer = new Region();
        HBox.setHgrow(upperSpacer, Priority.ALWAYS);
        Label q2Label = UiStyle.muted("Upper left (9 to 16)");
        upperLabels.getChildren().addAll(q1Label, upperSpacer, q2Label);

        HBox upperArchRow = new HBox(4);
        upperArchRow.setAlignment(Pos.CENTER);
        upperArchRow.setPadding(new Insets(8));
        upperArchRow.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6;");

        for (int t = 1; t <= 16; t++) {
            Button toothBtn = createToothButton(t);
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
        Label q4Label = UiStyle.muted("Lower right (32 to 25)");
        Region lowerSpacer = new Region();
        HBox.setHgrow(lowerSpacer, Priority.ALWAYS);
        Label q3Label = UiStyle.muted("Lower left (24 to 17)");
        lowerLabels.getChildren().addAll(q4Label, lowerSpacer, q3Label);

        card.getChildren().addAll(cardHeader, upperLabels, upperArchRow, lowerArchRow, lowerLabels);
        return card;
    }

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

        toothMeta = UiStyle.muted("FDI 18, molar, upper right");

        toothTitleBox.getChildren().addAll(badgeRow, toothMeta);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        logFindingBtn = UiStyle.secondaryButton("Log Finding");

        topRow.getChildren().addAll(toothTitleBox, spacer, logFindingBtn);

        VBox findingBox = new VBox(4);
        findingBox.setPadding(new Insets(10));
        findingBox.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6;");

        HBox findingHeader = new HBox();
        Label diagnosisLabel = new Label("No recorded diagnosis");
        diagnosisLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        diagnosisLabel.setTextFill(Color.web(UiStyle.TEXT));

        Region findingSpacer = new Region();
        HBox.setHgrow(findingSpacer, Priority.ALWAYS);

        Label dateLabel = UiStyle.muted("No date");
        findingHeader.getChildren().addAll(diagnosisLabel, findingSpacer, dateLabel);

        notesLabel = UiStyle.muted("No findings logged for tooth 1.");
        notesLabel.setWrapText(true);

        findingBox.getChildren().addAll(findingHeader, notesLabel);

        procSectionLabel = new Label("Procedures on tooth 1");
        procSectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        procSectionLabel.setTextFill(Color.web(UiStyle.TEXT));

        VBox procListBox = new VBox(6);
        procListBox.setPadding(new Insets(10));
        procListBox.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6;");

        Label emptyProcLabel = UiStyle.muted("No procedures recorded.");
        procListBox.getChildren().add(emptyProcLabel);

        card.getChildren().addAll(topRow, findingBox, procSectionLabel, procListBox);
        return card;
    }

    private VBox buildRecordsLog() {
        VBox log = new VBox(8);

        HBox logHeader = new HBox(10);
        logHeader.setAlignment(Pos.CENTER_LEFT);

        Label logTitle = UiStyle.sectionTitle("Records (0)");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        searchField = UiStyle.searchField("Search records");
        searchField.setPrefWidth(300);

        logHeader.getChildren().addAll(logTitle, spacer, searchField);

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
                new TableColumn<>("Record ID"),
                new TableColumn<>("Patient"),
                new TableColumn<>("Dentist"),
                new TableColumn<>("Visit type"),
                new TableColumn<>("Blood pressure"),
                new TableColumn<>("Tooth"),
                new TableColumn<>("Diagnosis"),
                new TableColumn<>("Notes"),
                actionsCol
        );

        log.getChildren().addAll(logHeader, recordsTable);
        return log;
    }

    // ---------- Tooth chart ----------

    private Button createToothButton(int toothNumber) {
        String typeCode = toothTypeFor(toothNumber).name().substring(0, 3);

        Label numLabel = new Label(String.valueOf(toothNumber));
        numLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));

        Label typeLabel = new Label(typeCode);
        typeLabel.setFont(Font.font("Arial", 9));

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

        toothButtons.put(toothNumber, btn);
        toothColors.put(toothNumber, COLOR_HEALTHY);
        applyToothStyle(toothNumber);
        return btn;
    }

    // Selected tooth is teal. Every tooth has a colored bar on its bottom edge for its status.
    private void applyToothStyle(int toothNumber) {
        Button btn = toothButtons.get(toothNumber);
        boolean selected = toothNumber == selectedTooth;

        String background = selected ? UiStyle.ACCENT : "white";
        String statusColor = toothColors.get(toothNumber);

        btn.setStyle("-fx-background-color: " + background + "; -fx-background-radius: 6;"
                + " -fx-padding: 4 2;"
                + " -fx-border-color: " + statusColor + ";"
                + " -fx-border-width: 0 0 4 0; -fx-border-radius: 6;");

        VBox content = (VBox) btn.getGraphic();
        Label numLabel = (Label) content.getChildren().get(0);
        Label typeLabel = (Label) content.getChildren().get(1);
        numLabel.setTextFill(selected ? Color.WHITE : Color.web(UiStyle.TEXT));
        typeLabel.setTextFill(selected ? Color.WHITE : Color.web(UiStyle.MUTED));
    }

    // Highlights a tooth and refreshes the inspector header and placeholder text
    public void selectTooth(int toothNumber) {
        int previous = selectedTooth;
        selectedTooth = toothNumber;

        applyToothStyle(previous);
        applyToothStyle(toothNumber);

        toothBadge.setText("Tooth " + toothNumber);
        toothName.setText(POSITION_NAMES[positionOf(toothNumber)]);
        toothMeta.setText("FDI " + fdiNumber(toothNumber) + ", "
                + toothTypeFor(toothNumber).name().toLowerCase() + ", " + quadrantName(toothNumber));
        notesLabel.setText("No findings logged for tooth " + toothNumber + ".");
        procSectionLabel.setText("Procedures on tooth " + toothNumber);
    }

    // Called by the controller after a finding is saved or loaded.
    // Example: setToothColor(18, DentalRecordsView.COLOR_HIGH)
    public void setToothColor(int toothNumber, String colorHex) {
        toothColors.put(toothNumber, colorHex);
        applyToothStyle(toothNumber);
    }

    public void resetToothColor(int toothNumber) {
        setToothColor(toothNumber, COLOR_HEALTHY);
    }

    public int getSelectedTooth() {
        return selectedTooth;
    }

    // Position from the middle of the mouth outward: 1 = central incisor ... 8 = third molar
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

    private ToothType toothTypeFor(int number) {
        if (number < 1 || number > 32) {
            throw new IllegalArgumentException("Tooth number must be between 1 and 32");
        }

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

    private HBox createLegendItem(String colorHex, String text) {
        Circle dot = new Circle(4, Color.web(colorHex));

        Label label = UiStyle.muted(text);

        HBox item = new HBox(5, dot, label);
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    public void setOnToothSelected(Consumer<Integer> onToothSelected) {
        this.onToothSelected = onToothSelected;
    }

    public void setOnEditAction(Consumer<String> onEditAction) {
        this.onEditAction = onEditAction;
    }

    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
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

    public TextField getSearchField() {
        return searchField;
    }

    public TableView<String> getRecordsTable() {
        return recordsTable;
    }
}