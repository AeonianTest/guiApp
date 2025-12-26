package courseenroll.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import courseenroll.model.Course;
import courseenroll.service.AdminCourseService;
import courseenroll.service.AdminEnrollmentService;
import courseenroll.service.Session;
import courseenroll.util.NavigationUtil;

import java.util.List;

/*
    Controller class for the admin dashboard
    Handles the loading of courses and statistics, and the management of courses
*/
public class AdminDashboardController
{
    @FXML private Label welcomeLabel;
    @FXML private Label statsLabel;
    @FXML private TableView<Course> coursesTable;
    @FXML private TableColumn<Course, String> titleCol;
    @FXML private TableColumn<Course, String> locationCol;
    @FXML private TableColumn<Course, String> dayCol;
    @FXML private TableColumn<Course, String> feeCol;
    @FXML private TableColumn<Course, Integer> enrolledCol;
    @FXML private TableColumn<Course, Integer> totalCol;
    @FXML private TableColumn<Course, String> statusCol;
    @FXML private TableColumn<Course, String> actionCol;
    @FXML private Label messageLabel;
    @FXML private Button addCourseButton;
    @FXML private Button viewEnrollmentsButton;
    @FXML private Button logoutButton;

    private final AdminCourseService adminCourseService;
    private final AdminEnrollmentService adminEnrollmentService;

    public AdminDashboardController(AdminCourseService adminCourseService, AdminEnrollmentService adminEnrollmentService)
    {
        this.adminCourseService = adminCourseService;
        this.adminEnrollmentService = adminEnrollmentService;
    }

    @FXML
    public void initialize()
    {
        if (Session.getCurrentUser() != null)
        {
            welcomeLabel.setText("Welcome, Admin " + Session.getCurrentUser().getUsername() + "!");
        }

        // Setup table columns
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        dayCol.setCellValueFactory(new PropertyValueFactory<>("day"));
        feeCol.setCellValueFactory(new PropertyValueFactory<>("courseFee"));
        enrolledCol.setCellValueFactory(new PropertyValueFactory<>("enrolledSeats"));
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalSeats"));
        statusCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().isEnabled() ? "Enabled" : "Disabled"
            )
        );
        actionCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty("Manage")
        );

        loadCourses();
        loadStatistics();
    }

    private void loadCourses()
    {
        List<Course> courses = adminCourseService.getAllCoursesForAdmin();
        coursesTable.setItems(FXCollections.observableArrayList(courses));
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
    public void onAddCourse()
    {
        Session.setEditingCourse(null);
        NavigationUtil.navigateTo("/view/admin_course_form.fxml", addCourseButton.getScene());
    }

    @FXML
    public void onEditCourse()
    {
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse == null)
        {
            messageLabel.setText("Please select a course to edit");
            return;
        }

        Session.setEditingCourse(selectedCourse);
        NavigationUtil.navigateTo("/view/admin_course_form.fxml", coursesTable.getScene());
    }

    @FXML
    public void onToggleCourseStatus()
    {
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse == null)
        {
            messageLabel.setText("Please select a course");
            return;
        }

        boolean newStatus = !selectedCourse.isEnabled();
        boolean success = adminCourseService.setCourseEnabled(selectedCourse.getId(), newStatus);
        
        if (success)
        {
            selectedCourse.setEnabled(newStatus);
            coursesTable.refresh();
            messageLabel.setText("Course " + (newStatus ? "enabled" : "disabled") + " successfully");
        }
        else
        {
            messageLabel.setText("Failed to update course status");
        }
    }

    @FXML
    public void onDeleteCourse()
    {
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse == null)
        {
            messageLabel.setText("Please select a course to delete");
            return;
        }

        // Show confirmation dialog
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Course");
        alert.setHeaderText("Delete Course");
        alert.setContentText("Are you sure you want to delete '" + selectedCourse.getTitle() + "'?\nThis action cannot be undone.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK)
            {
                boolean success = adminCourseService.deleteCourse(selectedCourse.getId());
                if (success)
                {
                    loadCourses();
                    messageLabel.setText("Course deleted successfully");
                }
                else
                {
                    messageLabel.setText("Failed to delete course");
                }
            }
        });
    }

    @FXML
    public void onViewEnrollments()
    {
        NavigationUtil.navigateTo("/view/admin_enrollments.fxml", viewEnrollmentsButton.getScene());
    }

    @FXML
    public void onRefresh()
    {
        loadCourses();
        loadStatistics();
        messageLabel.setText("Data refreshed");
    }

    @FXML
    public void onLogout()
    {
        Session.clear();
        NavigationUtil.navigateTo("/view/login.fxml", logoutButton.getScene());
    }
}
