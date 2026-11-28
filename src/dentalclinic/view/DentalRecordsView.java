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

import java.util.function.Consumer;

public class DentalRecordsView {

    private ScrollPane scrollPane;
    private VBox contentBox;
    private ComboBox<String> patientFilter;
    private Button addRecordBtn;
    private Button logFindingBtn;
    private TextField searchField;
    private TableView<String> recordsTable;

    private Consumer<String> onEditAction;
    private Consumer<String> onDeleteAction;

    public DentalRecordsView() {
        contentBox = UiStyle.page();

        buildDentalRecordsView();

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
                createLegendItem("#D64545", "High priority"),
                createLegendItem("#E9A23B", "Treated"),
                createLegendItem("#B9C9C6", "Healthy")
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
            Button toothBtn = createToothButton(t, t == 1);
            HBox.setHgrow(toothBtn, Priority.ALWAYS);
            upperArchRow.getChildren().add(toothBtn);
        }

        HBox lowerArchRow = new HBox(4);
        lowerArchRow.setAlignment(Pos.CENTER);
        lowerArchRow.setPadding(new Insets(8));
        lowerArchRow.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6;");

        for (int t = 32; t >= 17; t--) {
            Button toothBtn = createToothButton(t, false);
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

        Label toothBadge = new Label("Tooth 1");
        toothBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        toothBadge.setTextFill(Color.WHITE);
        toothBadge.setPadding(new Insets(3, 9, 3, 9));
        toothBadge.setStyle("-fx-background-color: #2A9D8F; -fx-background-radius: 5;");

        Label toothName = new Label("Third molar");
        toothName.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        toothName.setTextFill(Color.web(UiStyle.TEXT));
        badgeRow.getChildren().addAll(toothBadge, toothName);

        Label toothMeta = UiStyle.muted("FDI 18, molar, upper right, healthy");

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

        Label notesLabel = UiStyle.muted("No findings logged for tooth 1.");
        notesLabel.setWrapText(true);

        findingBox.getChildren().addAll(findingHeader, notesLabel);

        Label procSectionLabel = new Label("Procedures on tooth 1");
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

    private Button createToothButton(int toothNumber, boolean isSelected) {
        String typeCode = toothTypeFor(toothNumber).name().substring(0, 3);

        Label numLabel = new Label(String.valueOf(toothNumber));
        numLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        numLabel.setTextFill(isSelected ? Color.WHITE : Color.web(UiStyle.TEXT));

        Label typeLabel = new Label(typeCode);
        typeLabel.setFont(Font.font("Arial", 9));
        typeLabel.setTextFill(isSelected ? Color.WHITE : Color.web(UiStyle.MUTED));

        VBox content = new VBox(2, numLabel, typeLabel);
        content.setAlignment(Pos.CENTER);

        Button btn = new Button();
        btn.setGraphic(content);
        btn.setPrefSize(38, 48);
        btn.setMinSize(34, 48);
        btn.setMaxWidth(Double.MAX_VALUE);

        if (isSelected) {
            btn.setStyle("-fx-background-color: #2A9D8F; -fx-background-radius: 6; -fx-padding: 4 2;");
        } else {
            btn.setStyle("-fx-background-color: white; -fx-background-radius: 6; -fx-padding: 4 2;");
        }
        return btn;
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

    private HBox createLegendItem(String colorHex, String text) {
        Circle dot = new Circle(4, Color.web(colorHex));

        Label label = UiStyle.muted(text);

        HBox item = new HBox(5, dot, label);
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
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