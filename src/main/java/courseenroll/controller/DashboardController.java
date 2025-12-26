package courseenroll.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import courseenroll.model.Course;
import courseenroll.service.CourseService;
import courseenroll.service.EnrollmentService;
import courseenroll.service.Session;
import courseenroll.util.NavigationUtil;

import java.math.BigDecimal;
import java.util.List;

/*
    Controller class for the dashboard
    Handles the loading of courses, and the addition to the user's cart
*/
public class DashboardController
{
    @FXML private Label welcomeLabel;
    @FXML private TableView<Course> coursesTable;
    @FXML private TableColumn<Course, String> titleCol;
    @FXML private TableColumn<Course, String> locationCol;
    @FXML private TableColumn<Course, String> dayCol;
    @FXML private TableColumn<Course, BigDecimal> feeCol;
    @FXML private TableColumn<Course, Integer> enrolledCol;
    @FXML private TableColumn<Course, Integer> totalCol;
    @FXML private TableColumn<Course, String> actionCol;
    @FXML private Label messageLabel;

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public DashboardController(CourseService courseService, EnrollmentService enrollmentService)
    {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    @FXML
    public void initialize()
    {
        if (Session.getCurrentUser() != null)
        {
            welcomeLabel.setText("Welcome, " + Session.getCurrentUser().getUsername() + "!");
        }
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        dayCol.setCellValueFactory(new PropertyValueFactory<>("day"));
        feeCol.setCellValueFactory(new PropertyValueFactory<>("courseFee"));
        enrolledCol.setCellValueFactory(new PropertyValueFactory<>("enrolledSeats"));
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalSeats"));
        actionCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("Add to Cart"));

        List<Course> courses = courseService.getAllCourses();
        coursesTable.setItems(FXCollections.observableArrayList(courses));
    }

    @FXML
    public void addToCart()
    {
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse == null)
        {
            messageLabel.setText("Please select a course first");
            return;
        }

        // Add with default values (1 seat, 2 hours per session)
        String result = enrollmentService.addToCart(
            Session.getCurrentUser().getUserId(),
            selectedCourse.getId(),
            1, // seats
            2  // hours per session
        );

        if (result == null)
        {
            messageLabel.setText("Added to cart successfully!");
        }
        else
        {
            messageLabel.setText("Error: " + result);
        }
    }

    @FXML
    public void goToCart()
    {
        NavigationUtil.navigateTo("/view/cart.fxml", coursesTable.getScene());
    }

    @FXML
    public void goToProfile()
    {
        NavigationUtil.navigateTo("/view/profile.fxml", coursesTable.getScene());
    }

    @FXML
    public void onLogout()
    {
        Session.clear();
        NavigationUtil.navigateTo("/view/login.fxml", coursesTable.getScene());
    }
}
