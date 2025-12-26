package courseenroll.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import courseenroll.model.Enrollment;
import courseenroll.model.Course;
import courseenroll.service.EnrollmentService;
import courseenroll.service.CourseService;
import courseenroll.service.Session;
import courseenroll.service.UserService;
import courseenroll.util.NavigationUtil;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/*
    Controller class for the profile
    Handles the management of the user's profile and history
*/
public class ProfileController
{
    @FXML private Label usernameLabel;
    @FXML private Label fullNameLabel;
    @FXML private Label emailLabel;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;
    @FXML private TableView<Enrollment> historyTable;
    @FXML private TableColumn<Enrollment, String> enrollIdCol;
    @FXML private TableColumn<Enrollment, String> courseTitleCol;
    @FXML private TableColumn<Enrollment, String> locationCol;
    @FXML private TableColumn<Enrollment, String> dayCol;
    @FXML private TableColumn<Enrollment, Integer> seatsCol;
    @FXML private TableColumn<Enrollment, Integer> hoursCol;
    @FXML private TableColumn<Enrollment, BigDecimal> totalValueCol;
    @FXML private TableColumn<Enrollment, String> confirmedAtCol;

    private final UserService userService;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;

    public ProfileController(UserService userService, EnrollmentService enrollmentService, CourseService courseService)
    {
        this.userService = userService;
        this.enrollmentService = enrollmentService;
        this.courseService = courseService;
    }

    @FXML
    public void initialize()
    {
        if (Session.getCurrentUser() != null)
        {
            usernameLabel.setText(Session.getCurrentUser().getUsername());
            fullNameLabel.setText(Session.getCurrentUser().getFullName());
            emailLabel.setText(Session.getCurrentUser().getEmail());
            
            setupHistoryTable();
            loadEnrollmentHistory();
        }
    }

    private void setupHistoryTable()
    {
        // Format enrollment ID as 4-digit
        enrollIdCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("%04d", cellData.getValue().getEnrollmentId())
            )
        );

        // Get course details for each enrollment using a lambda expression to reflect the course object
        courseTitleCol.setCellValueFactory(cellData -> {
            Enrollment enroll = cellData.getValue();
            Optional<Course> course = courseService.findById(enroll.getCourseId());
            return new javafx.beans.property.SimpleStringProperty(
                course.map(Course::getTitle).orElse("Unknown Course")
            );
        });

        locationCol.setCellValueFactory(cellData -> {
            Enrollment enroll = cellData.getValue();
            Optional<Course> course = courseService.findById(enroll.getCourseId());
            return new javafx.beans.property.SimpleStringProperty(
                course.map(Course::getLocation).orElse("Unknown")
            );
        });

        dayCol.setCellValueFactory(cellData -> {
            Enrollment enroll = cellData.getValue();
            Optional<Course> course = courseService.findById(enroll.getCourseId());
            return new javafx.beans.property.SimpleStringProperty(
                course.map(Course::getDay).orElse("Unknown")
            );
        });

        seatsCol.setCellValueFactory(new PropertyValueFactory<>("seats"));
        hoursCol.setCellValueFactory(new PropertyValueFactory<>("hoursPerSession"));
        totalValueCol.setCellValueFactory(new PropertyValueFactory<>("totalValue"));
        
        // Format the confirmed date
        confirmedAtCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getConfirmedAt() != null ? 
                    cellData.getValue().getConfirmedAt().toString() : "N/A"
            )
        );
    }

    private void loadEnrollmentHistory()
    {
        if (Session.getCurrentUser() != null)
        {
            List<Enrollment> history = enrollmentService.getConfirmedEnrollments(
                Session.getCurrentUser().getUserId()
            );
            historyTable.setItems(FXCollections.observableArrayList(history));
        }
    }

    @FXML
    public void onUpdatePassword(ActionEvent event)
    {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (currentPassword == null || currentPassword.isBlank())
        {
            messageLabel.setText("Please enter current password");
            return;
        }
        if (newPassword == null || newPassword.isBlank())
        {
            messageLabel.setText("Please enter new password");
            return;
        }
        if (!newPassword.equals(confirmPassword))
        {
            messageLabel.setText("New passwords do not match");
            return;
        }

        boolean success = userService.updatePassword(Session.getCurrentUser().getUserId(), currentPassword, newPassword);

        if (success)
        {
            messageLabel.setText("Password updated successfully!");
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
        }
        else
        {
            messageLabel.setText("Password update failed. Please review password requirements.");
        }
    }

    @FXML
    public void exportHistory(ActionEvent event)
    {
        if (Session.getCurrentUser() != null)
        {
            String result = enrollmentService.exportEnrollmentHistory(
                Session.getCurrentUser().getUserId(),
                Session.getCurrentUser().getUsername()
            );
            messageLabel.setText(result);
        }
    }

    @FXML
    public void onLogout(ActionEvent event)
    {
        Session.clear();
        NavigationUtil.navigateTo("/view/login.fxml", usernameLabel.getScene());
    }

    @FXML
    public void goToDashboard(ActionEvent event)
    {
        NavigationUtil.navigateTo("/view/dashboard.fxml", usernameLabel.getScene());
    }
}
