package dentalclinic.view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class MainView extends Application {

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
        root.setStyle("-fx-background-color: #F1F5F9;");

        root.setLeft(buildSidebar());
        root.setTop(buildTopBar());

        showPage("Dashboard", btnDashboard, new DashboardView().getView());

        Scene scene = new Scene(root, 1280, 780);
        stage.setTitle("BrightSmile Dental Clinic Management System");
        stage.setScene(scene);
        stage.show();
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(22, 14, 22, 14));
        sidebar.setStyle("-fx-background-color: #0F172A;");

        Label brand = new Label("BrightSmile");
        brand.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        brand.setTextFill(Color.WHITE);

        Label subBrand = new Label("DENTAL CLINIC");
        subBrand.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        subBrand.setTextFill(Color.web("#94A3B8"));

        VBox brandBox = new VBox(2, brand, subBrand);
        brandBox.setPadding(new Insets(0, 0, 18, 6));

        Label sectionLabel = new Label("WORKSPACE");
        sectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        sectionLabel.setTextFill(Color.web("#64748B"));
        sectionLabel.setPadding(new Insets(0, 0, 4, 6));

        btnDashboard = createNavButton("Dashboard");
        btnPatients = createNavButton("Patients & History");
        btnAppointments = createNavButton("Appointments");
        btnRecords = createNavButton("Dental Records & Chart");
        btnTreatments = createNavButton("Treatments & Procedures");
        btnPayments = createNavButton("Payments");

        btnDashboard.setOnAction(e -> showPage("Dashboard", btnDashboard, new DashboardView().getView()));
        btnPatients.setOnAction(e -> showPage("Patients & History", btnPatients, new PatientsView().getView()));
        btnAppointments.setOnAction(e -> showPage("Appointments", btnAppointments, new AppointmentsView().getView()));
        btnRecords.setOnAction(e -> showPage("Dental Records & Chart", btnRecords, new DentalRecordsView().getView()));
        btnTreatments.setOnAction(e -> showPage("Treatments & Procedures", btnTreatments, new TreatmentsView().getView()));
        btnPayments.setOnAction(e -> showPage("Payments", btnPayments, new PaymentsView().getView()));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox guideBox = new VBox(6);
        guideBox.setPadding(new Insets(12, 6, 0, 6));
        guideBox.setStyle("-fx-border-color: #1E293B; -fx-border-width: 1 0 0 0;");

        Label guideTitle = new Label("Quick Guide:");
        guideTitle.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        guideTitle.setTextFill(Color.web("#94A3B8"));

        Label tip1 = createGuideTip("• Type in any search bar to filter live.");
        Label tip2 = createGuideTip("• Click any tooth (1–32) to inspect.");
        Label tip3 = createGuideTip("• Use patient dropdowns to filter views.");
        Label tip4 = createGuideTip("• Use row Delete buttons to remove records.");

        guideBox.getChildren().addAll(guideTitle, tip1, tip2, tip3, tip4);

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

    private Label createGuideTip(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setFont(Font.font("Arial", 11));
        label.setTextFill(Color.web("#94A3B8"));
        return label;
    }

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

        TextField globalSearch = new TextField();
        globalSearch.setPromptText("Global search: type patient name, ID, tooth #, diagnosis, or procedure...");
        globalSearch.setPrefWidth(390);
        globalSearch.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 7 12;");

        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        StackPane avatar = new StackPane();
        Circle circle = new Circle(17, Color.web("#DBEAFE"));
        circle.setStroke(Color.web("#93C5FD"));
        Label initials = new Label("AM");
        initials.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        initials.setTextFill(Color.web("#2563EB"));
        avatar.getChildren().addAll(circle, initials);

        VBox userText = new VBox(1);
        Label userName = new Label("Dr. Ana Mapolon");
        userName.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        userName.setTextFill(Color.web("#0F172A"));

        Label userRole = new Label("Lead Dentist");
        userRole.setFont(Font.font("Arial", 11));
        userRole.setTextFill(Color.web("#64748B"));
        userText.getChildren().addAll(userName, userRole);

        HBox profileBox = new HBox(10, avatar, userText);
        profileBox.setAlignment(Pos.CENTER_RIGHT);

        topBar.getChildren().addAll(breadcrumbLabel, leftSpacer, globalSearch, rightSpacer, profileBox);
        return topBar;
    }

    public static Button createDeleteButton() {
        Button btn = new Button("Delete");
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        btn.setPadding(new Insets(5, 10, 5, 10));
        btn.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #DC2626; -fx-background-radius: 5;");
        return btn;
    }

    private void showPage(String pageName, Button activeButton, javafx.scene.Node viewContent) {
        breadcrumbLabel.setText("Pages > " + pageName);
        root.setCenter(viewContent);

        Button[] allButtons = {btnDashboard, btnPatients, btnAppointments, btnRecords, btnTreatments, btnPayments};
        for (Button b : allButtons) {
            b.setStyle("-fx-background-color: #1E293B; -fx-text-fill: #E2E8F0; -fx-background-radius: 6;");
        }
        activeButton.setStyle("-fx-background-color: #3B82F6; -fx-text-fill: #FFFFFF; -fx-background-radius: 6;");
    }

    public static void main(String[] args) {
        launch(args);
    }
}