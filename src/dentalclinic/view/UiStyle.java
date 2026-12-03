package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

// Shared colors, styles and small builders used by every view and dialog
// Change a color here and every screen follows
public final class UiStyle {

    // Prevents other objects from creating new objects of UiStyle
    private UiStyle() { }

    public static final String TEXT = "#12343B"; // Used for headings and labels
    public static final String MUTED = "#6B7C80"; // Used for descriptions and small helper text
    public static final String ACCENT = "#2A9D8F"; // Used for highlights
    public static final String BORDER = "#D7E6E4"; // Used for the border of Summary cards

    public static final String PAGE =
            "-fx-background-color: #F6F4EF;"; // Used for the beige background of every page

    public static final String CARD =
            "-fx-background-color: white; -fx-background-radius: 8;"; // Used for white boxes that group content like the dashboard cards

    public static final String FIELD =
            "-fx-background-color: white; -fx-background-radius: 6; -fx-padding: 7 10; -fx-font-size: 13px;"; // Used for text fields and dropdowns

    public static final String PRIMARY =
            "-fx-background-color: #2A9D8F; -fx-text-fill: white; -fx-font-weight: bold;"
                    + "-fx-font-size: 13px; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;";  // Used for the main buttons, like Add Record and Save

    public static final String SECONDARY =
            "-fx-background-color: #DCEDEA; -fx-text-fill: #12343B; -fx-font-weight: bold;"
                    + "-fx-font-size: 13px; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;"; // Used for less important buttons, like Log Finding and Cancel

    public static final String SMALL =
            "-fx-background-color: #DCEDEA; -fx-text-fill: #12343B; -fx-font-weight: bold;"
                    + "-fx-font-size: 11px; -fx-padding: 5 10; -fx-background-radius: 5; -fx-cursor: hand;"; // Used for the small buttons inside tables like Edit

    // Page background for a scrollable screen (removes the grey frame around the content)
    public static final String SCROLL =
            "-fx-background: #F6F4EF; -fx-background-color: #F6F4EF;"; // Used for the scroll area that holds a page

    // One time format for every appointmentscreen, e.g. "09:00 AM"
    public static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    // Root container of a screen
    public static VBox page() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(16, 20, 16, 20));
        box.setStyle(PAGE);
        return box;
    }

    // Builds the big heading of a screen page
    public static Label title(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        label.setTextFill(Color.web(TEXT));
        return label;
    }

    // Builds a smaller heading for one section inside a screen
    public static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(Color.web(TEXT));
        return label;
    }

    // Builds small grey text for secondary information like descriptions
    public static Label secondaryText(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", 12));
        label.setTextFill(Color.web(MUTED));
        return label;
    }

    // Creates primary button used for main actions like Adding records, appointments, patients, etc
    public static Button primaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(PRIMARY);
        return button;
    }

    // Used for less important action buttons like Creating an Invoice and Logging a diagnosis finding
    public static Button secondaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(SECONDARY);
        return button;
    }

    // Creates a button used for actions inside table rows like Edit and Reschedule
    public static Button smallButton(String text) {
        Button button = new Button(text);
        button.setStyle(SMALL);
        return button;
    }

    // Builds the search box at the top of a screen that let users filter the table
    public static TextField searchField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(FIELD);
        return field;
    }

    // Drop-down list where the first item is also the default value e.g. "All patients"
    // ... - also called Var Args, which allows you to accept zero or more arguments of a specified type
    public static ComboBox<String> filterBox(String first, String... others) {
        ComboBox<String> box = new ComboBox<>();
        box.getItems().add(first);
        box.getItems().addAll(others);
        box.setValue(first); // Sets the default selection
        box.setStyle(FIELD);
        return box;
    }

    // ---------- Dialog helpers ----------

    //  Applies consistent styling to a JavaFX dialog and its buttons
    public static void styleDialog(Dialog<?> dialog, ButtonType primary) {
        DialogPane pane = dialog.getDialogPane();
        pane.setStyle(PAGE);

        for (ButtonType type : pane.getButtonTypes()) {
            Button button = (Button) pane.lookupButton(type);
            if (type == primary) {
                button.setStyle(PRIMARY);
            } else {
                button.setStyle(SECONDARY);
            }
        }
    }

    // Creates the grid for dialog forms, with labels in the left column and input boxes in the right column
    // Applied in dialogs like Add Treatment, Log diagnosis, Reschedule, New Appointment, etc
    public static GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.setStyle(PAGE);

        ColumnConstraints labelCol = new ColumnConstraints();
        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labelCol, fieldCol);
        return grid;
    }

    // Adds one row to a form grid
    // with a bold label on the left and its input control (TextField, Dropdown, Date Picker)  on the right
    // Used in the dialogs for adding a treatment, creating an appointment, rescheduling,
    // logging a diagnosis, creating an invoice and recording a payment
    public static void addRow(GridPane grid, int row, String labelText, Node control) {
        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        label.setTextFill(Color.web(TEXT));
        grid.add(label, 0, row);
        grid.add(control, 1, row);
    }

    // ---------- Time helpers ----------

    // Builds a dropdown of appointment times
    // It lists a time every 30 minutes from 8:00 AM to 6:00 PM so the user picks a time instead of typing it
    public static ComboBox<String> timeBox(String prompt) {
        ComboBox<String> box = new ComboBox<>();
        LocalTime time = LocalTime.of(8, 0);
        LocalTime last = LocalTime.of(18, 0);
        while (!time.isAfter(last)) {
            box.getItems().add(time.format(TIME_FORMAT));
            time = time.plusMinutes(30);
        }
        box.setPromptText(prompt);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    // Turns a time text like "09:00 AM" into a LocalTime so it can be compared
    public static LocalTime parseTime(String text) {
        return LocalTime.parse(text.trim().toUpperCase(Locale.ENGLISH), TIME_FORMAT);
    }

    // True only when both times are picked and the end is after the start
    public static boolean isValidTimeRange(String start, String end) {
        if (start == null || end == null) {
            return false;
        }
        try {
            return parseTime(end).isAfter(parseTime(start));
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // ---------- Name helpers ----------
    // Use these everywhere a patient or dentist name goes into a ComboBox or a table cell,
    // so the text always matches exactly

    // Returns the full name of a person by joining the first and last name
    public static String personName(String firstName, String lastName) {
        return firstName + " " + lastName;
    }

    // Returns the full name of a dentist with a professional title in front
    public static String dentistName(String firstName, String lastName) {
        return "Dr. " + personName(firstName, lastName);
    }

    // A table column for tables whose rows are strings like "1 | Ana Cruz | 2025-01-01"
    // The column shows the piece of the row at the given position
    public static javafx.scene.control.TableColumn<String, String> pipeColumn(String heading, int index) {
        javafx.scene.control.TableColumn<String, String> col = new javafx.scene.control.TableColumn<>(heading);
        col.setCellValueFactory(cell -> {
            String[] parts = cell.getValue().split(" \\| ", -1);
            String value = index < parts.length ? parts[index].trim() : "";
            if (value.equals("null")) {
                value = "";
            }
            return new javafx.beans.property.SimpleStringProperty(value);
        });
        return col;
    }
}