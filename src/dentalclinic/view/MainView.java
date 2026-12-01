package dentalclinic.view;

import dentalclinic.controller.AppointmentController;
import dentalclinic.controller.BillingController;
import dentalclinic.controller.DentalRecordController;
import dentalclinic.controller.PatientController;
import dentalclinic.controller.TreatmentController;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class MainView extends Application {

    // Colors and styles are kept in one place so they are easy to change
    private static final String NAV_STYLE =
            "-fx-background-color: transparent; -fx-text-fill: #D7E6E4; -fx-background-radius: 6;";
    private static final String NAV_ACTIVE_STYLE =
            "-fx-background-color: #2A9D8F; -fx-text-fill: #FFFFFF; -fx-background-radius: 6;";

    private BorderPane root;
    private Label breadcrumbLabel;

    private Button btnDashboard;
    private Button btnPatients;
    private Button btnAppointments;
    private Button btnRecords;
    private Button btnTreatments;
    private Button btnPayments;

    @Override
    public void start(Stage stage) {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #F6F4EF;");

        root.setLeft(buildSidebar());
        root.setTop(buildTopBar());

        showPage("Dashboard", btnDashboard, new DashboardView().getView());

        Scene scene = new Scene(root, 1280, 780);
        stage.setTitle("BrightSmile Dental Clinic Management System");
        stage.setScene(scene);
        stage.show();
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.setPrefWidth(210);
        sidebar.setPadding(new Insets(16, 10, 16, 10));
        sidebar.setStyle("-fx-background-color: #12343B;");

        Label brand = new Label("BrightSmile");
        brand.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        brand.setTextFill(Color.WHITE);

        Label subBrand = new Label("Dental Clinic");
        subBrand.setFont(Font.font("Arial", 12));
        subBrand.setTextFill(Color.web("#8FBFB8"));

        VBox brandBox = new VBox(2, brand, subBrand);
        brandBox.setPadding(new Insets(0, 0, 14, 6));

        btnDashboard = createNavButton("Dashboard");
        btnPatients = createNavButton("Patients & History");
        btnAppointments = createNavButton("Appointments");
        btnRecords = createNavButton("Dental Records & Chart");
        btnTreatments = createNavButton("Treatments & Procedures");
        btnPayments = createNavButton("Payments");

        btnDashboard.setOnAction(e -> showPage("Dashboard", btnDashboard, new DashboardView().getView()));
        btnPatients.setOnAction(e -> showPage("Patients & History", btnPatients, createPatientsPage()));
        btnAppointments.setOnAction(e -> showPage("Appointments", btnAppointments, createAppointmentsPage()));
        btnRecords.setOnAction(e -> showPage("Dental Records & Chart", btnRecords, createRecordsPage()));
        btnTreatments.setOnAction(e -> showPage("Treatments & Procedures", btnTreatments, createTreatmentsPage()));
        btnPayments.setOnAction(e -> showPage("Payments", btnPayments, createPaymentsPage()));

        sidebar.getChildren().addAll(
                brandBox,
                btnDashboard, btnPatients, btnAppointments,
                btnRecords, btnTreatments, btnPayments
        );
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(9, 12, 9, 12));
        btn.setFont(Font.font("Arial", 13));
        btn.setStyle(NAV_STYLE);
        return btn;
    }

    private HBox buildTopBar() {
        HBox topBar = new HBox(16);
        topBar.setPadding(new Insets(10, 16, 10, 16));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #FFFFFF;");

        breadcrumbLabel = new Label("Pages > Dashboard");
        breadcrumbLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        breadcrumbLabel.setTextFill(Color.web("#12343B"));

        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);

        TextField globalSearch = new TextField();
        globalSearch.setPromptText("Search patients, teeth, procedures");
        globalSearch.setPrefWidth(320);
        globalSearch.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6; -fx-padding: 7 12;");

        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        Label userName = new Label("Dr. Ana Mapolon");
        userName.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        userName.setTextFill(Color.web("#12343B"));

        Label userRole = new Label("Lead Dentist");
        userRole.setFont(Font.font("Arial", 11));
        userRole.setTextFill(Color.web("#6B7C80"));

        VBox profileBox = new VBox(1, userName, userRole);
        profileBox.setAlignment(Pos.CENTER_RIGHT);

        topBar.getChildren().addAll(breadcrumbLabel, leftSpacer, globalSearch, rightSpacer, profileBox);
        return topBar;
    }

    public static Button createDeleteButton() {
        Button btn = new Button("Delete");
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        btn.setPadding(new Insets(5, 10, 5, 10));
        btn.setStyle("-fx-background-color: #F8DEDA; -fx-text-fill: #A63A2E; -fx-background-radius: 5;");
        return btn;
    }

    // Each page: build the view, then attach its controller so the buttons work and data loads
    private javafx.scene.Node createPatientsPage() {
        PatientsView view = new PatientsView();
        new PatientController(view);
        return view.getView();
    }

    private javafx.scene.Node createAppointmentsPage() {
        AppointmentsView view = new AppointmentsView();
        new AppointmentController(view);
        return view.getView();
    }

    private javafx.scene.Node createRecordsPage() {
        DentalRecordsView view = new DentalRecordsView();
        new DentalRecordController(view);
        return view.getView();
    }

    private javafx.scene.Node createTreatmentsPage() {
        TreatmentsView view = new TreatmentsView();
        new TreatmentController(view);
        return view.getView();
    }

    private javafx.scene.Node createPaymentsPage() {
        PaymentsView view = new PaymentsView();
        new BillingController(view);
        return view.getView();
    }

    // Shows the chosen page in the center and highlights its menu button
    private void showPage(String pageName, Button activeButton, javafx.scene.Node viewContent) {
        breadcrumbLabel.setText("Pages > " + pageName);
        root.setCenter(viewContent);

        Button[] allButtons = {btnDashboard, btnPatients, btnAppointments, btnRecords, btnTreatments, btnPayments};

        for (Button b : allButtons) {
            b.setStyle(NAV_STYLE);
        }
        activeButton.setStyle(NAV_ACTIVE_STYLE);
    }

    public static void main(String[] args) {
        launch(args);
    }
}