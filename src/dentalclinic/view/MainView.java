package dentalclinic.view;

import dentalclinic.controller.AppointmentController;
import dentalclinic.controller.BillingController;
import dentalclinic.controller.DentalRecordController;
import dentalclinic.controller.DentistController;
import dentalclinic.controller.PatientController;
import dentalclinic.controller.ReportController;
import dentalclinic.controller.StaffController;
import dentalclinic.controller.TreatmentController;

import dentalclinic.database.AppointmentDAO;
import dentalclinic.database.ClinicStaffDAO;
import dentalclinic.database.DentalRecordDAO;
import dentalclinic.database.DentistDAO;
import dentalclinic.database.InvoiceDAO;
import dentalclinic.database.PatientDAO;
import dentalclinic.database.PaymentDAO;
import dentalclinic.database.TreatmentDAO;
import dentalclinic.model.actors.ClinicStaff;
import dentalclinic.model.actors.Dentist;
import dentalclinic.model.actors.Patient;
import dentalclinic.model.clinical.DentalRecord;
import dentalclinic.model.enums.AppointmentStatus;
import dentalclinic.model.transactions.Appointment;
import dentalclinic.model.transactions.Invoice;
import dentalclinic.model.transactions.Payment;
import dentalclinic.repository.ClinicRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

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

    // Defines the style applied to sidebar navigation buttons
    private static final String NAV_STYLE =
            "-fx-background-color: transparent; -fx-text-fill: #D7E6E4; -fx-background-radius: 6;";

    // Defines the style applied to the currently selected sidebar navigation button
    private static final String NAV_ACTIVE_STYLE =
            "-fx-background-color: #2A9D8F; -fx-text-fill: #FFFFFF; -fx-background-radius: 6;";

    // Creates a shared repository to store and manage the clinic's data
    private final ClinicRepository repository = new ClinicRepository();

    private BorderPane root;
    private Label pageTitle;

    // Sidebar navigation buttons
    private Button btnDashboard;
    private Button btnPatients;
    private Button btnDentists;
    private Button btnStaff;
    private Button btnAppointments;
    private Button btnRecords;
    private Button btnTreatments;
    private Button btnPayments;
    private Button btnReports;

    @Override
    public void start(Stage stage) {
        // Read everything from MySQL into the repository before any page is shown
        loadRepository();

        // Creates the main layout container of the application
        // Top: Navigation Bar
        // Left: Sidebar
        // Center: Dashboard, Patients, Dentist, Clinic Staff, Appointments, and etc
        root = new BorderPane();
        root.setStyle("-fx-background-color: #F6F4EF;"); // background of main layout

        root.setLeft(buildSidebar()); // Adds the sidebar to the left side of the main layout
        root.setTop(buildTopBar()); // Adds the topbar to the top side of the main layout

        // Displays the dashboard when the application starts
        openPage("Dashboard", btnDashboard, this::createDashboardPage);

        Scene scene = new Scene(root, 1280, 780);
        stage.setTitle("BrightSmile Dental Clinic Management System");
        stage.setScene(scene);
        stage.show();
    }

    // Builds and returns the sidebar button which follows a vertical layout
    private VBox buildSidebar() {

        // Sets the spacing between the components
        VBox sidebar = new VBox(6);
        sidebar.setPrefWidth(210);
        sidebar.setPadding(new Insets(16, 10, 16, 10));
        sidebar.setStyle("-fx-background-color: #12343B;");

        // Creates and styles the clinic name
        Label brand = new Label("BrightSmile");
        brand.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        brand.setTextFill(Color.WHITE);

        // Creates and styles the clinic subtitle
        Label subBrand = new Label("Dental Clinic");
        subBrand.setFont(Font.font("Arial", 12));
        subBrand.setTextFill(Color.web("#8FBFB8"));

        // Groups the clinic name and subtitle together
        VBox brandBox = new VBox(2, brand, subBrand);
        brandBox.setPadding(new Insets(0, 0, 14, 6));

        // Creates the navigation sidebar buttons
        btnDashboard = createNavButton("Dashboard");
        btnPatients = createNavButton("Patients & History");
        btnDentists = createNavButton("Dentists");
        btnStaff = createNavButton("Clinic Staff");
        btnAppointments = createNavButton("Appointments");
        btnRecords = createNavButton("Dental Records & Chart");
        btnTreatments = createNavButton("Treatments & Procedures");
        btnPayments = createNavButton("Payments");
        btnReports = createNavButton("Reports");

        // Sets the action to display when a navigation button is clicked
        btnDashboard.setOnAction(e -> openPage("Dashboard", btnDashboard, this::createDashboardPage));
        btnPatients.setOnAction(e -> openPage("Patients & History", btnPatients, this::createPatientsPage));
        btnDentists.setOnAction(e -> openPage("Dentists", btnDentists, this::createDentistsPage));
        btnStaff.setOnAction(e -> openPage("Clinic Staff", btnStaff, this::createStaffPage));
        btnAppointments.setOnAction(e -> openPage("Appointments", btnAppointments, this::createAppointmentsPage));
        btnRecords.setOnAction(e -> openPage("Dental Records & Chart", btnRecords, this::createRecordsPage));
        btnTreatments.setOnAction(e -> openPage("Treatments & Procedures", btnTreatments, this::createTreatmentsPage));
        btnPayments.setOnAction(e -> openPage("Payments", btnPayments, this::createPaymentsPage));
        btnReports.setOnAction(e -> openPage("Reports", btnReports, this::createReportsPage));

        // Adds the clinic branding names and sidebar navigation buttons to the sidebar
        sidebar.getChildren().addAll(
                brandBox,
                btnDashboard, btnPatients, btnDentists, btnStaff, btnAppointments,
                btnRecords, btnTreatments, btnPayments, btnReports
        );
        return sidebar;
    }

    // Creates and returns a style navigation button with the specified text
    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(9, 12, 9, 12));
        btn.setFont(Font.font("Arial", 13));
        btn.setStyle(NAV_STYLE); // Applies the default navigation button style
        return btn;
    }

    // Creates the top navigation bar containing the page title, searchField, and user profile
    private HBox buildTopBar() {

        // Creates the top bar and sets the spacing between its components
        HBox topBar = new HBox(16);
        topBar.setPadding(new Insets(10, 16, 10, 16));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #FFFFFF;");

        // Creates and styles the label displaying the current page title
        pageTitle = new Label("Pages > Dashboard");
        pageTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        pageTitle.setTextFill(Color.web("#12343B"));

        // Creates an empty space that automatically pushes the other components to the right
        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);

        // Creates & style the searchField where the users can type in and filter records
        TextField searchField = new TextField();
        searchField.setPromptText("Search patients, teeth, procedures");
        searchField.setPrefWidth(320);
        searchField.setStyle("-fx-background-color: #F6F4EF; -fx-background-radius: 6; -fx-padding: 7 12;");

        // Creates an empty space that automatically pushes the other components to the right
        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        // Creates and styles the user's name
        Label userName = new Label("Dr. Ana Mapolon");
        userName.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        userName.setTextFill(Color.web("#12343B"));

        // Creates and styles the user's role
        Label userRole = new Label("Lead Dentist");
        userRole.setFont(Font.font("Arial", 11));
        userRole.setTextFill(Color.web("#6B7C80"));

        // Group together the user's name and role in a vertical layout
        VBox profileBox = new VBox(1, userName, userRole);
        profileBox.setAlignment(Pos.CENTER_RIGHT);

        // Adds the pageTitle, spacers, searchField, and profileBox to the topbar
        topBar.getChildren().addAll(pageTitle, leftSpacer, searchField, rightSpacer, profileBox);
        return topBar;
    }

    // Creates and styles a reusable archive button (the row is hidden, not removed from MySQL)
    public static Button createArchiveButton() {
        Button btn = createDeleteButton();
        btn.setText("Archive");
        return btn;
    }

    // Creates and styles a reusable delete button (still used for dentists and clinic staff)
    public static Button createDeleteButton() {
        Button btn = new Button("Delete");
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        btn.setPadding(new Insets(5, 10, 5, 10)); // Spacing between buttons text and its edges
        btn.setStyle("-fx-background-color: #F8DEDA; -fx-text-fill: #A63A2E; -fx-background-radius: 5;"); // background color, text color, rounded corners

        return btn;
    }

    // Reads every list from its DAO and hands it to the repository
    private void loadRepository() {
        try {
            // Retrieves all actors and records data from MySQL and store it in an ArrayList
            ArrayList<Patient> patients = new PatientDAO().getAllPatients();
            ArrayList<Dentist> dentists = new DentistDAO().getAllDentists();
            ArrayList<ClinicStaff> staff = new ClinicStaffDAO().getAllStaff();
            ArrayList<Appointment> appointments = new AppointmentDAO().getAllAppointments(patients, dentists, staff);
            ArrayList<DentalRecord> dentalRecords = new DentalRecordDAO().getAllDentalRecords();

            // Transfer the retrieved objects from our local ArrayLists into our ClinicRepository
            // which acts as the systems in memory storage
            repository.loadPatients(patients);
            repository.loadDentists(dentists);
            repository.loadStaff(staff);

            // Transfer the retrieved appointment objects from MySQL in our ClinicRepository
            repository.loadAppointments(appointments);
            repository.loadDentalRecords(dentalRecords);

            // Treatments are in their own table, so give each record its treatments
            TreatmentDAO treatmentDAO = new TreatmentDAO();
            for (DentalRecord record : repository.getDentalRecords()) {
                record.setTreatments(treatmentDAO.getTreatmentsByRecordId(record.getRecordID()));
            }

            ArrayList<Invoice> invoices = new InvoiceDAO().getAllInvoices();
            repository.loadInvoices(invoices);

            PaymentDAO paymentDAO = new PaymentDAO();
            ArrayList<Payment> payments = new ArrayList<>();
            for (Invoice invoice : invoices) {
                payments.addAll(paymentDAO.getPaymentsByInvoice(invoice));
            }
            repository.loadPayments(payments);

            System.out.println("Repository loaded: "
                    + repository.getPatients().size() + " patients, "
                    + repository.getDentists().size() + " dentists, "
                    + repository.getAppointments().size() + " appointments, "
                    + repository.getDentalRecords().size() + " records, "
                    + repository.getInvoices().size() + " invoices, "
                    + repository.getPayments().size() + " payments");

        } catch (SQLException e) { // used to catch database errors
            e.printStackTrace(); // error details

            new Alert(Alert.AlertType.ERROR,
                    "Unable to load the clinic data from the database: " + e.getMessage() //  Creates an error message box
            ).showAndWait(); // Displays the error message box and waits until the user closes it
        }
    }

    // Builds the dashboard page and connects its buttons
    private javafx.scene.Node createDashboardPage() {

        // Creates the dashboard view and put data on it
        DashboardView dashboardView = new DashboardView(); // Summary card values are still placeholders (0)
        fillDashboard(dashboardView); // Updates the actual summary card values

        // Delete on a dashboard row removes the appointment from MySQL and the repository
        // row - the text of the table row where delete was clicked
        // Example: 5 | Bernard Mapolon | Dr. Negrida | Assigned | 09:00 - 10:00 | Checkup | SCHEDULED
        // Use of lambda expression
        dashboardView.setOnDeleteAction(row -> {
            try {
                // Retrieves the appointmentID of the Appointment we are trying to delete
                int appointmentID = Integer.parseInt(row.split(" \\| ")[0].trim());

                // Finds the appointment in our repository based on the given appointmentID
                Appointment appointment = repository.findAppointmentById(appointmentID);

                if (appointment != null) {
                    new AppointmentDAO().delete(appointmentID); // delete the appointment from MySQL
                    repository.removeAppointment(appointment); // delete appointment from our repository
                    fillDashboard(dashboardView);
                }

            } catch (NumberFormatException | SQLException ex) {
                ex.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Unable to delete the appointment.").showAndWait();
            }
        });

        // fire() - to trigger a button's ActionEvent
        dashboardView.getNewApptBtn().setOnAction(e -> btnAppointments.fire()); // Defines what happens when 'New Appointment' button is clicked on MainView

        // setOnMouseClicked -> defines what happens when a user clicks a component (label, layout containers like VBox and HBox)
        dashboardView.getAppointmentsCard().setOnMouseClicked(e -> btnAppointments.fire()); // Defineswhat happens when
        dashboardView.getViewAllLabel().setOnMouseClicked(e -> btnAppointments.fire());
        dashboardView.getPatientsCard().setOnMouseClicked(e -> btnPatients.fire());

        return dashboardView.getView();
    }

    // Fills the summary cards and today's appointments table from the repository
    private void fillDashboard(DashboardView view) {
        // Find all appointments scheduled for today and store it into an ArrayList
        ArrayList<Appointment> today = repository.findAppointments(LocalDate.now());

        int completed = 0; // # of Completed Appointments for today
        int pending = 0; // # of Pending Appointments for today
        ArrayList<String> rows = new ArrayList<>(); // stores the appointment details that will appear in the dashboard table

        // Loops through today's appointments and count the completed and pending appointments
        for (Appointment appointment : today) {
            if (appointment.getAppointmentStatus() == AppointmentStatus.COMPLETED) {
                completed++;
            } else if (appointment.getAppointmentStatus() == AppointmentStatus.SCHEDULED) {
                pending++;
            }

            // Gets the staff name assigned to the appointment
            String staffName = appointment.getStaff() == null
                    ? "Unassigned"
                    : appointment.getStaff().getFirstName() + " "
                    + appointment.getStaff().getLastName();

            // Store appointment information in rows
            rows.add(appointment.getAppointmentID()
                    + " | " + appointment.getPatient().getFirstName()
                    + " " + appointment.getPatient().getLastName()
                    + " | " + appointment.getDentist().getFirstName()
                    + " " + appointment.getDentist().getLastName()
                    + " | " + staffName
                    + " | " + appointment.getStartTime() + " - " + appointment.getEndTime()
                    + " | " + appointment.getReasonForVisit()
                    + " | " + appointment.getAppointmentStatus());
        }

        view.setSummary(repository.countPatients(), today.size(), completed, pending); // Updates the Dashboard Summary card values
        view.getAppointmentsTable().getItems().setAll(rows); // Responsible for adding the String values into our Appointments table
    }

    // Creates and returns the Patients Page by initializing its view and connecting it to its controller
    private javafx.scene.Node createPatientsPage() {
        PatientsView view = new PatientsView();
        new PatientController(view, repository); // Connects the controller with its respective view and the clinic data
        return view.getView();
    }

    // Creates and returns the Dentists Page by initializing its view and connecting it to its controller
    private javafx.scene.Node createDentistsPage() {
        DentistsView view = new DentistsView();
        new DentistController(view, repository);
        return view.getView();
    }

    // Creates and returns the Clinic Staff Page by initializing its view and connecting it to its controller
    private javafx.scene.Node createStaffPage() {
        StaffView view = new StaffView();
        new StaffController(view, repository);
        return view.getView();
    }

    // Creates and returns the Appointments Page by initializing its view and connecting it to its controller
    private javafx.scene.Node createAppointmentsPage() {
        AppointmentsView view = new AppointmentsView();
        new AppointmentController(view, repository);
        return view.getView();
    }

    // Creates and returns the Dental Records Page by initializing its view and connecting it to its controller
    private javafx.scene.Node createRecordsPage() {
        DentalRecordsView view = new DentalRecordsView();
        new DentalRecordController(view, repository);
        return view.getView();
    }

    // Creates and returns the Treatments Page by initializing its view and connecting it to its controller
    private javafx.scene.Node createTreatmentsPage() {
        TreatmentsView view = new TreatmentsView();
        new TreatmentController(view, repository);
        return view.getView();
    }

    // Creates and returns the Payments Page by initializing its view and connecting it to its controller
    private javafx.scene.Node createPaymentsPage() {
        PaymentsView view = new PaymentsView();
        new BillingController(view, repository);
        return view.getView();
    }

    // Creates and returns the Reports Page by initializing its view and connecting it to its controller
    private javafx.scene.Node createReportsPage() {
        ReportsView view = new ReportsView();
        new ReportController(view, repository);
        return view.getView();
    }

    // Responsible for displaying a page whenever the user navigates to another section (Patients, Dentists, Appointments, etc)
    private void openPage(String pageName, Button activeButton, java.util.function.Supplier<javafx.scene.Node> pageMaker) {
        repository.clearChangeListeners();
        showPage(pageName, activeButton, pageMaker.get()); // .get() returns the Java FX layout that pageMaker returns
    }

    // Displays the selected page in the center and updates the active navigation button's style
    private void showPage(String pageName, Button activeButton, javafx.scene.Node viewContent) {
        pageTitle.setText("Pages > " + pageName);
        root.setCenter(viewContent);

        Button[] allButtons = {btnDashboard, btnPatients, btnDentists, btnStaff, btnAppointments, btnRecords, btnTreatments, btnPayments, btnReports};

        // Sets all button to their default style
        for (Button b : allButtons) {
            b.setStyle(NAV_STYLE);
        }

        activeButton.setStyle(NAV_ACTIVE_STYLE); // the button that is currently selected has a different style
    }

    // Launches the JavaFX connection
    public static void main(String[] args) {
        launch(args);
    }
}