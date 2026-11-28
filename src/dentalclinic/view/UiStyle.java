package dentalclinic.view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

// Shared colors, styles and small builders used by every view.
// Change a color here and every screen follows.
public final class UiStyle {

    private UiStyle() { }

    public static final String TEXT = "#12343B";
    public static final String MUTED = "#6B7C80";
    public static final String ACCENT = "#2A9D8F";

    public static final String PAGE =
            "-fx-background-color: #F6F4EF;";

    public static final String CARD =
            "-fx-background-color: white; -fx-background-radius: 8;";

    public static final String FIELD =
            "-fx-background-color: white; -fx-background-radius: 6; -fx-padding: 7 10; -fx-font-size: 13px;";

    public static final String PRIMARY =
            "-fx-background-color: #2A9D8F; -fx-text-fill: white; -fx-font-weight: bold;"
                    + "-fx-font-size: 13px; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;";

    public static final String SECONDARY =
            "-fx-background-color: #DCEDEA; -fx-text-fill: #12343B; -fx-font-weight: bold;"
                    + "-fx-font-size: 13px; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;";

    public static final String SMALL =
            "-fx-background-color: #DCEDEA; -fx-text-fill: #12343B; -fx-font-weight: bold;"
                    + "-fx-font-size: 11px; -fx-padding: 5 10; -fx-background-radius: 5; -fx-cursor: hand;";

    // Page background for a scrollable screen (removes the grey frame around the content)
    public static final String SCROLL =
            "-fx-background: #F6F4EF; -fx-background-color: #F6F4EF;";

    // Root container of a screen
    public static VBox page() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(16, 20, 16, 20));
        box.setStyle(PAGE);
        return box;
    }

    public static Label title(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        label.setTextFill(Color.web(TEXT));
        return label;
    }

    public static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(Color.web(TEXT));
        return label;
    }

    public static Label muted(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", 12));
        label.setTextFill(Color.web(MUTED));
        return label;
    }

    public static Button primaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(PRIMARY);
        return button;
    }

    public static Button secondaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(SECONDARY);
        return button;
    }

    public static Button smallButton(String text) {
        Button button = new Button(text);
        button.setStyle(SMALL);
        return button;
    }

    public static TextField searchField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(FIELD);
        return field;
    }

    // Drop-down list whose first item is also the default value, e.g. "All patients"
    public static ComboBox<String> filterBox(String first, String... others) {
        ComboBox<String> box = new ComboBox<>();
        box.getItems().add(first);
        box.getItems().addAll(others);
        box.setValue(first);
        box.setStyle(FIELD);
        return box;
    }
}