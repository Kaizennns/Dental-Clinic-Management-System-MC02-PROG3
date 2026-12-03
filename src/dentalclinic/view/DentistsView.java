package dentalclinic.view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

// Shows the list of dentists with search, add, edit and delete
public class DentistsView {

    private VBox root;
    private TextField searchField;
    private Button addDentistBtn;
    private TableView<String> dentistsTable;

    // The controller sets these. They run when a row button is clicked.
    private Consumer<String> onEditAction;
    private Consumer<String> onDeleteAction;

    public DentistsView() {
        root = UiStyle.page();
        buildDentistsView();
    }

    private void buildDentistsView() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Dentists");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        addDentistBtn = UiStyle.primaryButton("Add Dentist");

        header.getChildren().addAll(title, headerSpacer, addDentistBtn);

        searchField = UiStyle.searchField("Search dentists");

        dentistsTable = new TableView<>();
        dentistsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        dentistsTable.setPlaceholder(new Label("No dentists found."));
        VBox.setVgrow(dentistsTable, Priority.ALWAYS);

        TableColumn<String, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(150);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = UiStyle.smallButton("Edit");
            private final Button deleteBtn = MainView.createDeleteButton();
            private final HBox actionButtons = new HBox(6, editBtn, deleteBtn);

            {
                actionButtons.setAlignment(Pos.CENTER);

                editBtn.setOnAction(e -> {
                    String row = getTableView().getItems().get(getIndex());
                    if (onEditAction != null) {
                        onEditAction.accept(row);
                    }
                });

                deleteBtn.setOnAction(e -> {
                    String row = getTableView().getItems().get(getIndex());
                    if (onDeleteAction != null) {
                        onDeleteAction.accept(row);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(actionButtons);
                }
            }
        });

        // Each row looks like: ID | Full Name | Sex | Date of Birth | Contact | Email | License | Specialization
        dentistsTable.getColumns().addAll(
                UiStyle.pipeColumn("ID", 0),
                UiStyle.pipeColumn("Full Name", 1),
                UiStyle.pipeColumn("Sex", 2),
                UiStyle.pipeColumn("Date of Birth", 3),
                UiStyle.pipeColumn("Contact Number", 4),
                UiStyle.pipeColumn("Email", 5),
                UiStyle.pipeColumn("License No.", 6),
                UiStyle.pipeColumn("Specialization", 7),
                actionsCol
        );

        root.getChildren().addAll(header, searchField, dentistsTable);
    }

    public void setOnEditAction(Consumer<String> onEditAction) {
        this.onEditAction = onEditAction;
    }

    public void setOnDeleteAction(Consumer<String> onDeleteAction) {
        this.onDeleteAction = onDeleteAction;
    }

    public VBox getView() {
        return root;
    }

    public TextField getSearchField() {
        return searchField;
    }

    public Button getAddDentistBtn() {
        return addDentistBtn;
    }

    public TableView<String> getDentistsTable() {
        return dentistsTable;
    }
}