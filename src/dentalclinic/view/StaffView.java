package dentalclinic.view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

// Shows the list of clinic staff with search, add, edit and delete
public class StaffView {

    private VBox root;
    private TextField searchField;
    private Button addStaffBtn;
    private TableView<String> staffTable;

    // The controller sets these. They run when a row button is clicked.
    private Consumer<String> onEditAction;
    private Consumer<String> onDeleteAction;

    public StaffView() {
        root = UiStyle.page();
        buildStaffView();
    }

    private void buildStaffView() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = UiStyle.title("Clinic Staff");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        addStaffBtn = UiStyle.primaryButton("Add Staff");

        header.getChildren().addAll(title, headerSpacer, addStaffBtn);

        searchField = UiStyle.searchField("Search staff");

        staffTable = new TableView<>();
        staffTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        staffTable.setPlaceholder(new Label("No staff found."));
        VBox.setVgrow(staffTable, Priority.ALWAYS);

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

        // Each row looks like: ID | Full Name | Sex | Date of Birth | Contact | Email | Role | Hire Date
        staffTable.getColumns().addAll(
                UiStyle.pipeColumn("ID", 0),
                UiStyle.pipeColumn("Full Name", 1),
                UiStyle.pipeColumn("Sex", 2),
                UiStyle.pipeColumn("Date of Birth", 3),
                UiStyle.pipeColumn("Contact Number", 4),
                UiStyle.pipeColumn("Email", 5),
                UiStyle.pipeColumn("Role", 6),
                UiStyle.pipeColumn("Hire Date", 7),
                actionsCol
        );

        root.getChildren().addAll(header, searchField, staffTable);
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

    public Button getAddStaffBtn() {
        return addStaffBtn;
    }

    public TableView<String> getStaffTable() {
        return staffTable;
    }
}