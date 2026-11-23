package dentalclinic.view;

import javafx.application.Application;
import javafx.geometry.Insets; // Used to add spacing around components
import javafx.geometry.Pos; // Controls alignment of components
import javafx.scene.Scene; // Holds everything displayed our application window
import javafx.scene.control.*;
import javafx.scene.layout.*; // Imports layout containers
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle; // We will use this to create the circular profile avatar
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight; // Controls whether text is normal, bold, etc
import javafx.stage.Stage;

public class MainView extends Application {

    private BorderPane root; // Divides your window into 5 areas : top, bottom, left, right, center

    // Label - used to display text that the user can read but does not directly edit.
    private Label breadcrumbLabel; // This will display the current page location (e.g. Pages > Dashboard)

    // Navigation button variables
    private Button btnDashboard;
    private Button btnPatients;
    private Button btnAppointments;
    private Button btnRecords;
    private Button btnTreatments;
    private Button btnPayments;

    @Override
    public void start(Stage stage) {
        root = new BorderPane(); // layout container
        root.setStyle("-fx-background-color: #F1F5F9;"); // bg color of main container

        root.setLeft(buildSidebar()); // create the sidebar and put it on the left of the BorderPane
        root.setTop(buildTopBar()); // create a topbar and put it on the top of the BorderPane

        // Switch center screen to Dashboard, update breadcrumb to "Pages > Dashboard", and highlight btnDashboard in blue
        showPage("Dashboard", btnDashboard, new DashboardView().getView());

        Scene scene = new Scene(root, 1280, 780);
        stage.setTitle("BrightSmile Dental Clinic Management System");
        stage.setScene(scene);
        stage.show();
    }


    // Creates the Sidebar amd returns a VBox layout
    private VBox buildSidebar() {
        VBox sidebar = new VBox(8); // #8 represents the spacing between its children, in pixels
        sidebar.setPrefWidth(220); // Sets the preferred width of the sidebar
        sidebar.setPadding(new Insets(22, 14, 22, 14)); // Top, Right, Bottom, Left
        sidebar.setStyle("-fx-background-color: #0F172A;"); // Sets the sidebar bg color to dark navy

        // Brand Header
        // Displays BrightSmile
        Label brand = new Label("BrightSmile");
        brand.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        brand.setTextFill(Color.WHITE); // Pre-defined JavaFX color

        // SubBrand
        // // Displays DENTAL CLINIC
        Label subBrand = new Label("DENTAL CLINIC");
        subBrand.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        subBrand.setTextFill(Color.web("#94A3B8")); // Creates a color using hexadecimal code

        // Group the Brand Labels
        VBox brandBox = new VBox(2, brand, subBrand);
        brandBox.setPadding(new Insets(0, 0, 18, 6));

        // Workspace Section Label
        Label sectionLabel = new Label("WORKSPACE");
        sectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        sectionLabel.setTextFill(Color.web("#64748B"));
        sectionLabel.setPadding(new Insets(0, 0, 4, 6));
        sectionLabel.setPadding(new Insets(0, 0, 4, 6));

        // Creates the Sidebar buttons
        btnDashboard = createNavButton("Dashboard");
        btnPatients = createNavButton("Patients & History");
        btnAppointments = createNavButton("Appointments");
        btnRecords = createNavButton("Dental Records & Chart");
        btnTreatments = createNavButton("Treatments & Procedures");
        btnPayments = createNavButton("Payments");


        // Assigns an action when button is clicked
        btnDashboard.setOnAction(e -> showPage("Dashboard", btnDashboard, new DashboardView().getView()));
        btnPatients.setOnAction(e -> showPage("Patients & History", btnPatients, new PatientsView().getView()));
        btnAppointments.setOnAction(e -> showPage("Appointments", btnAppointments, new AppointmentsView().getView()));
        btnRecords.setOnAction(e -> showPage("Dental Records & Chart", btnRecords, new DentalRecordsView().getView()));
        btnTreatments.setOnAction(e -> showPage("Treatments & Procedures", btnTreatments, new TreatmentsView().getView()));
        btnPayments.setOnAction(e -> showPage("Payments", btnPayments, new PaymentsView().getView()));

        // Spacer that pushes the Quick Guide to bottom
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS); // Spacer can grow vertically and consume any avaiable extra space

        // Quick Guide Footer
        VBox guideBox = new VBox(6); // Spacing between its children is 6 pixels
        guideBox.setPadding(new Insets(12, 6, 0, 6));
        guideBox.setStyle("-fx-border-color: #1E293B; -fx-border-width: 1 0 0 0;");

        Label guideTitle = new Label("Quick Guide:");
        guideTitle.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        guideTitle.setTextFill(Color.web("#94A3B8"));

        Label tip1 = createGuideTip("• Type in any search bar to filter live.");
        Label tip2 = createGuideTip("• Click any tooth (1–32) to inspect.");
        Label tip3 = createGuideTip("• Change statuses directly in tables.");

        // Add all Quick Guide labels to guideBox which follows a VBox layout
        guideBox.getChildren().addAll(guideTitle, tip1, tip2, tip3);

        // Add all
        sidebar.getChildren().addAll(
                brandBox, sectionLabel,
                btnDashboard, btnPatients, btnAppointments,
                btnRecords, btnTreatments, btnPayments,
                spacer, guideBox
        );
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(10, 12, 10, 12));
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        btn.setStyle("-fx-background-color: #1E293B; -fx-text-fill: #E2E8F0; -fx-background-radius: 6;");
        return btn;
    }

    // Creates a small text label
    private Label createGuideTip(String text) {
        Label label = new Label(text);
        label.setWrapText(true); // to automatically move text to the next line when it reaches the available width of its container.
        label.setFont(Font.font("Arial", 11));
        label.setTextFill(Color.web("#94A3B8"));
        return label;
    }

    // Builds the
    private HBox buildTopBar() {
        HBox topBar = new HBox(16);
        topBar.setPadding(new Insets(12, 24, 12, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        breadcrumbLabel = new Label("Pages > Dashboard");
        breadcrumbLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        breadcrumbLabel.setTextFill(Color.web("#334155"));

        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);

        // Centered Global Search Field
        TextField globalSearch = new TextField(); // TextField let users enter and edit a text into our system
        globalSearch.setPromptText("Global search: type patient name, ID, tooth #, diagnosis, or procedure...");
        globalSearch.setPrefWidth(390);
        globalSearch.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 7 12;");

        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        // User Profile with "EC" Circle Badge
        StackPane avatar = new StackPane(); // Layout container that allows you to place multiple components on top of each other
        Circle circle = new Circle(17, Color.web("#DBEAFE"));
        circle.setStroke(Color.web("#93C5FD"));
        Label initials = new Label("EC");
        initials.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        initials.setTextFill(Color.web("#2563EB")); // Sets color to
        avatar.getChildren().addAll(circle, initials);

        VBox userText = new VBox(1);
        Label userName = new Label("Dr. Ana Mapolon");
        userName.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        userName.setTextFill(Color.web("#0F172A"));

        Label userRole = new Label("Lead Dentist");
        userRole.setFont(Font.font("Arial", 11));
        userRole.setTextFill(Color.web("#64748B"));
        userText.getChildren().addAll(userName, userRole); // Adds both Labels to the VBox.

        HBox profileBox = new HBox(10, avatar, userText);
        profileBox.setAlignment(Pos.CENTER_RIGHT);

        // Add all elements
        topBar.getChildren().addAll(breadcrumbLabel, leftSpacer, globalSearch, rightSpacer, profileBox);
        return topBar;
    }

    // Gets triggered everytime you press a button on the left sidebar and switches to that view
    // Page-changing method
    private void showPage(String pageName, Button activeButton, Pane viewContent) {
        breadcrumbLabel.setText("Pages > " + pageName);
        root.setCenter(viewContent);

        // Reset all buttons to dark slate
        Button[] allButtons = {btnDashboard, btnPatients, btnAppointments, btnRecords, btnTreatments, btnPayments};
        for (Button b : allButtons) {
            b.setStyle("-fx-background-color: #1E293B; -fx-text-fill: #E2E8F0; -fx-background-radius: 6;");
        }
        // Highlight selected button in Electric Blue
        activeButton.setStyle("-fx-background-color: #3B82F6; -fx-text-fill: #FFFFFF; -fx-background-radius: 6;");
    }

    public static void main(String[] args) {
        launch(args);
    }
}