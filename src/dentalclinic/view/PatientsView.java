package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.control.*;

public class PatientsView {

    private VBox root;

    // CONSTRUCTOR
    public PatientsView(){

        root = new VBox(20);
        root.setPadding(new Insets(24, 28, 24, 28));
        root.setStyle("-fx-background-color: #F1F5F9;");

        buildPatientsView();
    }

    private void buildPatientsView(){

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Patients Directory");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Manage registered patients, medical alerts, and clinical records.");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setTextFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button addPatientBtn = new Button("+ Add New Patient");
        addPatientBtn.setStyle(
                "-fx-background-color: #3B82F6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 7;"
        );

        header.getChildren().addAll(titleBox, headerSpacer, addPatientBtn);

        HBox searchCard = new HBox(12);
        searchCard.setAlignment(Pos.CENTER_LEFT);
        searchCard.setPadding(new Insets(14,18,14,18));
        searchCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        Label findLabel = new Label("Find Patient:");
        findLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        findLabel.setTextFill(Color.web("#334155"));

        TextField searchField = new TextField();
        searchField.setPromptText("Type patient name, ID (e.g. P-2041), allergy (e.g. Penicillin), or medical condition...");
        searchField.setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-border-color: #CBD5E1;" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 8 12;" +
                "-fx-font-size: 13px;"
        );

        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchCard.getChildren().addAll(findLabel, searchField);

        // Patients Table White Card container
        VBox tableCard = new VBox();
        tableCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        VBox.setVgrow(tableCard, Priority.ALWAYS);

        TableView<String> patientsTable = new TableView<>();
        patientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        patientsTable.setPlaceholder(new Label("No patient records found."));
        VBox.setVgrow(patientsTable, Priority.ALWAYS);

        patientsTable.getColumns().addAll(
                new TableColumn<>("ID"),
                new TableColumn<>("Full Name"),
                new TableColumn<>("Age"),
                new TableColumn<>("Contact"),
                new TableColumn<>("Allergies"),
                new TableColumn<>("Medical History"),
                new TableColumn<>("Actions")
        );

        tableCard.getChildren().add(patientsTable);

        root.getChildren().addAll(header, searchCard, tableCard);
    }

    public VBox getView(){
        return root;
    }
}
