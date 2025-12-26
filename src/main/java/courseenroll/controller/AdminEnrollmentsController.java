package courseenroll.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import courseenroll.model.Enrollment;
import courseenroll.model.Course;
import courseenroll.model.User;
import courseenroll.service.AdminEnrollmentService;
import courseenroll.service.Session;
import courseenroll.util.NavigationUtil;

import java.util.List;
import java.util.Optional;

/*
    Controller class for the admin enrollments
    Handles the loading of enrollments and statistics, and the viewing of user and course details
*/
public class AdminEnrollmentsController
{
    @FXML private Label welcomeLabel;
    @FXML private TableView<Enrollment> enrollmentsTable;
    @FXML private TableColumn<Enrollment, String> enrollIdCol;
    @FXML private TableColumn<Enrollment, String> usernameCol;
    @FXML private TableColumn<Enrollment, String> courseTitleCol;
    @FXML private TableColumn<Enrollment, String> locationCol;
    @FXML private TableColumn<Enrollment, String> dayCol;
    @FXML private TableColumn<Enrollment, Integer> seatsCol;
    @FXML private TableColumn<Enrollment, Integer> hoursCol;
    @FXML private TableColumn<Enrollment, String> totalValueCol;
    @FXML private TableColumn<Enrollment, String> confirmedAtCol;
    @FXML private Label messageLabel;
    @FXML private Button backButton;
    @FXML private Button refreshButton;
    @FXML private Label statsLabel;

    private final AdminEnrollmentService adminEnrollmentService;

    public AdminEnrollmentsController(AdminEnrollmentService adminEnrollmentService)
    {
        this.adminEnrollmentService = adminEnrollmentService;
    }

    @FXML
    public void initialize()
    {
        if (Session.getCurrentUser() != null)
        {
            welcomeLabel.setText("All User Enrollments - Admin " + Session.getCurrentUser().getUsername());
        }

        // Setup table columns
        enrollIdCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("%04d", cellData.getValue().getEnrollmentId())
            )
        );
        usernameCol.setCellValueFactory(cellData -> {
            Optional<User> user = adminEnrollmentService.getUserForEnrollment(cellData.getValue().getUserId());
            return new javafx.beans.property.SimpleStringProperty(
                user.map(User::getUsername).orElse("Unknown")
            );
        });
        courseTitleCol.setCellValueFactory(cellData -> {
            Optional<Course> course = adminEnrollmentService.getCourseForEnrollment(cellData.getValue().getCourseId());
            return new javafx.beans.property.SimpleStringProperty(
                course.map(Course::getTitle).orElse("Unknown")
            );
        });
        locationCol.setCellValueFactory(cellData -> {
            Optional<Course> course = adminEnrollmentService.getCourseForEnrollment(cellData.getValue().getCourseId());
            return new javafx.beans.property.SimpleStringProperty(
                course.map(Course::getLocation).orElse("Unknown")
            );
        });
        dayCol.setCellValueFactory(cellData -> {
            Optional<Course> course = adminEnrollmentService.getCourseForEnrollment(cellData.getValue().getCourseId());
            return new javafx.beans.property.SimpleStringProperty(
                course.map(Course::getDay).orElse("Unknown")
            );
        });
        seatsCol.setCellValueFactory(new PropertyValueFactory<>("seats"));
        hoursCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleIntegerProperty(
                cellData.getValue().getSeats() * cellData.getValue().getHoursPerSession()
            ).asObject()
        );
        totalValueCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                "$" + cellData.getValue().getTotalValue().toString()
            )
        );
        confirmedAtCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getConfirmedAt() != null ? 
                    cellData.getValue().getConfirmedAt().toString() : "Unknown"
            )
        );

        loadEnrollments();
        loadStatistics();
    }

    private void loadEnrollments()
    {
        List<Enrollment> enrollments = adminEnrollmentService.getAllConfirmedEnrollments();
        enrollmentsTable.setItems(FXCollections.observableArrayList(enrollments));
    }

    private void loadStatistics()
    {
        AdminEnrollmentService.EnrollmentStats stats = adminEnrollmentService.getEnrollmentStats();
        statsLabel.setText(String.format(
            "Total Enrollments: %d | Total Users: %d | Total Value: $%.2f | Total Hours: %d",
            stats.getTotalEnrollments(),
            stats.getTotalUsers(),
            stats.getTotalValue(),
            stats.getTotalHours()
        ));
    }

    @FXML
    public void onRefresh()
    {
        loadEnrollments();
        loadStatistics();
        messageLabel.setText("Data refreshed");
    }

    @FXML
    public void onBack()
    {
        NavigationUtil.navigateTo("/view/admin_dashboard.fxml", backButton.getScene());
    }

    @FXML
    public void onViewUserDetails()
    {
        Enrollment selectedEnrollment = enrollmentsTable.getSelectionModel().getSelectedItem();
        if (selectedEnrollment == null)
        {
            messageLabel.setText("Please select an enrollment to view user details");
            return;
        }

        Optional<User> user = adminEnrollmentService.getUserForEnrollment(selectedEnrollment.getUserId());
        if (user.isPresent())
        {
            User userData = user.get();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("User Details");
            alert.setHeaderText("User Information");
            alert.setContentText(String.format(
                "Username: %s\nFull Name: %s\nEmail: %s\nUser ID: %d\nCreated: %s",
                userData.getUsername(),
                userData.getFullName(),
                userData.getEmail(),
                userData.getUserId(),
                userData.getCreatedAt()
            ));
            alert.showAndWait();
        }
        else
        {
            messageLabel.setText("User details not found");
        }
    }

    @FXML
    public void onViewCourseDetails()
    {
        Enrollment selectedEnrollment = enrollmentsTable.getSelectionModel().getSelectedItem();
        if (selectedEnrollment == null)
        {
            messageLabel.setText("Please select an enrollment to view course details");
            return;
        }

        Optional<Course> course = adminEnrollmentService.getCourseForEnrollment(selectedEnrollment.getCourseId());
        if (course.isPresent())
        {
            Course courseData = course.get();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Course Details");
            alert.setHeaderText("Course Information");
            alert.setContentText(String.format(
                "Title: %s\nLocation: %s\nDay: %s\nCourse Fee: $%s\nEnrolled Seats: %d\nTotal Seats: %d\nStatus: %s",
                courseData.getTitle(),
                courseData.getLocation(),
                courseData.getDay(),
                courseData.getCourseFee(),
                courseData.getEnrolledSeats(),
                courseData.getTotalSeats(),
                courseData.isEnabled() ? "Enabled" : "Disabled"
            ));
            alert.showAndWait();
        }
        else
        {
            messageLabel.setText("Course details not found");
        }
    }
}

