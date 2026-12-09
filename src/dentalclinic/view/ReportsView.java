package dentalclinic.view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;

public class ReportsView {

    private VBox root; // Main layout container that holds all report page components
    private ComboBox<String> reportBox;
    private DatePicker asOfPicker;
    private Button runReportBtn;
    private Label purposeLabel;
    private Label summaryLabel;

    // Table that displays the report with each row represented as a String
    private TableView<String> reportTable;

    // Initializes the reports root container and UI components
    public ReportsView() {
        root = UiStyle.page();
        buildReportsView();
    }

    // Creates all the components to be displayed on the reports page
    private void buildReportsView() {

        // Creates the header row that holds the title
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().add(UiStyle.title("Reports"));

        // Creates the dropdown where the user picks which report to show
        reportBox = UiStyle.filterBox(
                "Monthly Revenue Summary",
                "Dentist Revenue Leaderboard",
                "Overdue Invoices Alert");

        // Creates the date picker used by the Overdue Invoices Alert, today by default
        asOfPicker = new DatePicker(LocalDate.now());
        asOfPicker.setStyle(UiStyle.FIELD);

        runReportBtn = UiStyle.primaryButton("Run Report");

        // Puts the controls on one row
        HBox controls = new HBox(10, UiStyle.secondaryText("Report:"), reportBox,
                UiStyle.secondaryText("As of:"), asOfPicker, runReportBtn);
        controls.setAlignment(Pos.CENTER_LEFT);

        // Creates the labels that explain the report and show its total
        purposeLabel = UiStyle.secondaryText("");
        purposeLabel.setWrapText(true);
        summaryLabel = UiStyle.sectionTitle("");

        // Creates the table where each row contains one line of the report
        // The columns are set by the controller, because each report has different columns
        reportTable = new TableView<>();
        reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        reportTable.setPlaceholder(new Label("No results for this report."));
        VBox.setVgrow(reportTable, Priority.ALWAYS);

        // Adds the header row, controls, labels and report table to the root container
        root.getChildren().addAll(header, controls, purposeLabel, summaryLabel, reportTable);
    }

    // Replaces the table columns with the given headings
    // Each row looks like: first piece | second piece | ... so column 0 shows the first piece, and so on
    public void setColumns(String... headings) {
        reportTable.getColumns().clear();
        for (int i = 0; i < headings.length; i++) {
            TableColumn<String, String> col = UiStyle.pipeColumn(headings[i], i);

            col.setResizable(false);
            col.setReorderable(false);
            col.setSortable(false);

            col.prefWidthProperty().bind(reportTable.widthProperty().subtract(18).divide(headings.length));


            reportTable.getColumns().add(col);
        }
    }

    // Returns the root VBox container containing the entire Reports UI
    public VBox getView() {
        return root;
    }

    // Returns the report dropdown
    public ComboBox<String> getReportBox() {
        return reportBox;
    }

    // Returns the "As of" date picker
    public DatePicker getAsOfPicker() {
        return asOfPicker;
    }

    // Returns the Run Report button
    public Button getRunReportBtn() {
        return runReportBtn;
    }

    // Returns the label that explains what the report answers
    public Label getPurposeLabel() {
        return purposeLabel;
    }

    // Returns the label that shows the total of the report
    public Label getSummaryLabel() {
        return summaryLabel;
    }

    // Returns the report table
    public TableView<String> getReportTable() {
        return reportTable;
    }
}