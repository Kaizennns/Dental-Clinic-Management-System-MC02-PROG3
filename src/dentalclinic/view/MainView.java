package dentalclinic.view;

import dentalclinic.controller.AppointmentController;
import dentalclinic.controller.BillingController;
import dentalclinic.controller.DentalRecordController;
import dentalclinic.controller.DentistController;
import dentalclinic.controller.PatientController;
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

    // Colors and styles are kept in one place so they are easy to change
    private static final String NAV_STYLE =
            "-fx-background-color: transparent; -fx-text-fill: #D7E6E4; -fx-background-radius: 6;";
    private static final String NAV_ACTIVE_STYLE =
            "-fx-background-color: #2A9D8F; -fx-text-fill: #FFFFFF; -fx-background-radius: 6;";

    // One repository for the whole program. It is filled from the database once at startup,
    // then handed to every controller so they all work on the same objects.
    private final ClinicRepository repository = new ClinicRepository();

    private BorderPane root;
    private Label breadcrumbLabel;

    private Button btnDashboard;
    private Button btnPatients;
    private Button btnDentists;
    private Button btnStaff;
    private Button btnAppointments;
    private Button btnRecords;
    private Button btnTreatments;
    private Button btnPayments;

    @Override
    public void start(Stage stage) {
        // Read everything from MySQL into the repository before any page is shown
        loadRepository();

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F6F4EF;");

        root.setLeft(buildSidebar());
        root.setTop(buildTopBar());

        showPage("Dashboard", btnDashboard, createDashboardPage());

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
        btnDentists = createNavButton("Dentists");
        btnStaff = createNavButton("Clinic Staff");
        btnAppointments = createNavButton("Appointments");
        btnRecords = createNavButton("Dental Records & Chart");
        btnTreatments = createNavButton("Treatments & Procedures");
        btnPayments = createNavButton("Payments");

        btnDashboard.setOnAction(e -> showPage("Dashboard", btnDashboard, createDashboardPage()));
        btnPatients.setOnAction(e -> showPage("Patients & History", btnPatients, createPatientsPage()));
        btnDentists.setOnAction(e -> showPage("Dentists", btnDentists, createDentistsPage()));
        btnStaff.setOnAction(e -> showPage("Clinic Staff", btnStaff, createStaffPage()));
        btnAppointments.setOnAction(e -> showPage("Appointments", btnAppointments, createAppointmentsPage()));
        btnRecords.setOnAction(e -> showPage("Dental Records & Chart", btnRecords, createRecordsPage()));
        btnTreatments.setOnAction(e -> showPage("Treatments & Procedures", btnTreatments, createTreatmentsPage()));
        btnPayments.setOnAction(e -> showPage("Payments", btnPayments, createPaymentsPage()));

        sidebar.getChildren().addAll(
                brandBox,
                btnDashboard, btnPatients, btnDentists, btnStaff, btnAppointments,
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

    // Reads every list from its DAO and hands it to the repository.
    // The order matters: appointments need the patients, dentists and staff that were loaded first.
    private void loadRepository() {
        try {
            // Retrieves all actors data from MySQL and store it in an ArrayList
            ArrayList<Patient> patients = new PatientDAO().getAllPatients();
            ArrayList<Dentist> dentists = new DentistDAO().getAllDentists();
            ArrayList<ClinicStaff> staff = new ClinicStaffDAO().getAllStaff();

            // Transfer the retrieved objects from our local ArrayLists into our ClinicRepository
            // which acts as the systems in memory storage
            repository.loadPatients(patients);
            repository.loadDentists(dentists);
            repository.loadStaff(staff);

            // Transfer the retrieved appointment objects from MySQL in our ClinicRepository
            repository.loadAppointments(
                    new AppointmentDAO().getAllAppointments(patients, dentists, staff));
            repository.loadDentalRecords(new DentalRecordDAO().getAllDentalRecords());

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

        } catch (SQLException e) {
            e.printStackTrace();

            new Alert(Alert.AlertType.ERROR,
                    "Unable to load the clinic data from the database: " + e.getMessage()
            ).showAndWait();
        }
    }

    // Each page: build the view, then attach its controller (with the shared repository)
    // so the buttons work and the data shows
    // The dashboard has no controller of its own: its numbers come straight from the repository
    private javafx.scene.Node createDashboardPage() {
        DashboardView view = new DashboardView();
        fillDashboard(view);

        // Delete on a dashboard row removes the appointment from MySQL and the repository
        view.setOnDeleteAction(row -> {
            try {
                int appointmentID = Integer.parseInt(row.split(" \\| ")[0].trim());
                Appointment appointment = repository.findAppointmentById(appointmentID);

                if (appointment != null) {
                    new AppointmentDAO().delete(appointmentID);
                    repository.removeAppointment(appointment);
                    fillDashboard(view);
                }

            } catch (NumberFormatException | SQLException ex) {
                ex.printStackTrace();
                new Alert(Alert.AlertType.ERROR,
                        "Unable to delete the appointment.").showAndWait();
            }
        });

        // The shortcuts on the dashboard open the matching page
        view.getNewApptBtn().setOnAction(e -> btnAppointments.fire());
        view.getAppointmentsCard().setOnMouseClicked(e -> btnAppointments.fire());
        view.getViewAllLabel().setOnMouseClicked(e -> btnAppointments.fire());
        view.getPatientsCard().setOnMouseClicked(e -> btnPatients.fire());

        return view.getView();
    }

    // Fills the summary cards and today's appointments table from the repository
    private void fillDashboard(DashboardView view) {
        // Find all appointments scheduled for today and store it into an ArrayList
        ArrayList<Appointment> today = repository.findAppointments(LocalDate.now());

        int completed = 0;
        int pending = 0;
        ArrayList<String> rows = new ArrayList<>();

        for (Appointment appointment : today) {
            if (appointment.getAppointmentStatus() == AppointmentStatus.COMPLETED) {
                completed++;
            } else if (appointment.getAppointmentStatus() == AppointmentStatus.SCHEDULED) {
                pending++;
            }

            String staffName = appointment.getStaff() == null
                    ? "Unassigned"
                    : appointment.getStaff().getFirstName() + " "
                    + appointment.getStaff().getLastName();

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

        view.setSummary(repository.countPatients(), today.size(), completed, pending);
        view.getAppointmentsTable().getItems().setAll(rows);
    }

    private javafx.scene.Node createPatientsPage() {
        PatientsView view = new PatientsView();
        new PatientController(view, repository);
        return view.getView();
    }

    private javafx.scene.Node createDentistsPage() {
        DentistsView view = new DentistsView();
        new DentistController(view, repository);
        return view.getView();
    }

    private javafx.scene.Node createStaffPage() {
        StaffView view = new StaffView();
        new StaffController(view, repository);
        return view.getView();
    }

    private javafx.scene.Node createAppointmentsPage() {
        AppointmentsView view = new AppointmentsView();
        new AppointmentController(view, repository);
        return view.getView();
    }

    private javafx.scene.Node createRecordsPage() {
        DentalRecordsView view = new DentalRecordsView();
        new DentalRecordController(view, repository);
        return view.getView();
    }

    private javafx.scene.Node createTreatmentsPage() {
        TreatmentsView view = new TreatmentsView();
        new TreatmentController(view, repository);
        return view.getView();
    }

    private javafx.scene.Node createPaymentsPage() {
        PaymentsView view = new PaymentsView();
        new BillingController(view, repository);
        return view.getView();
    }

    // Shows the chosen page in the center and highlights its menu button
    private void showPage(String pageName, Button activeButton, javafx.scene.Node viewContent) {
        breadcrumbLabel.setText("Pages > " + pageName);
        root.setCenter(viewContent);

        Button[] allButtons = {btnDashboard, btnPatients, btnDentists, btnStaff, btnAppointments, btnRecords, btnTreatments, btnPayments};

        for (Button b : allButtons) {
            b.setStyle(NAV_STYLE);
        }
        activeButton.setStyle(NAV_ACTIVE_STYLE);
    }

    public static void main(String[] args) {
        launch(args);
    }
}