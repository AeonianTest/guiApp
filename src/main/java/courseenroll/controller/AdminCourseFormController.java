package courseenroll.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import courseenroll.model.Course;
import courseenroll.service.AdminCourseService;
import courseenroll.service.Session;
import courseenroll.util.NavigationUtil;
import courseenroll.util.AdminValidationUtil;

import java.math.BigDecimal;

/*
    Controller class for the admin course form
    Handles the loading of course data, and the saving and canceling of courses
*/
public class AdminCourseFormController
{
    @FXML private TextField titleField;
    @FXML private TextField locationField;
    @FXML private ComboBox<String> dayComboBox;
    @FXML private TextField courseFeeField;
    @FXML private TextField totalSeatsField;
    @FXML private CheckBox enabledCheckBox;
    @FXML private Label messageLabel;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Label formTitleLabel;

    private final AdminCourseService adminCourseService;
    private Course editingCourse;
    private boolean isEditMode = false;

    public AdminCourseFormController(AdminCourseService adminCourseService)
    {
        this.adminCourseService = adminCourseService;
    }

    @FXML
    public void initialize()
    {
        // Setup day combo box with validation utility
        dayComboBox.getItems().addAll(AdminValidationUtil.getValidDays());
        
        // Set default values
        enabledCheckBox.setSelected(true);
        
        // Check if there's a course to edit from the session
        Course courseToEdit = Session.getEditingCourse();
        if (courseToEdit != null)
        {
            setEditingCourse(courseToEdit);
            Session.setEditingCourse(null);
        }
    }

    public void setEditingCourse(Course course)
    {
        this.editingCourse = course;
        this.isEditMode = true;
        formTitleLabel.setText("Edit Course");
        saveButton.setText("Update Course");
        
        loadCourseData();
    }

    private void loadCourseData()
    {
        if (editingCourse != null)
        {
            titleField.setText(editingCourse.getTitle());
            locationField.setText(editingCourse.getLocation());
            dayComboBox.setValue(editingCourse.getDay());
            courseFeeField.setText(editingCourse.getCourseFee().toString());
            totalSeatsField.setText(String.valueOf(editingCourse.getTotalSeats()));
            enabledCheckBox.setSelected(editingCourse.isEnabled());
        }
    }

    @FXML
    public void onSave()
    {
        // Validate inputs
        String title = titleField.getText().trim();
        String location = locationField.getText().trim();
        String day = dayComboBox.getValue();
        String courseFeeStr = courseFeeField.getText().trim();
        String totalSeatsStr = totalSeatsField.getText().trim();
        boolean enabled = enabledCheckBox.isSelected();

        if (title.isEmpty() || location.isEmpty() || day == null || courseFeeStr.isEmpty() || totalSeatsStr.isEmpty())
        {
            messageLabel.setText("Please fill in all fields");
            return;
        }

        try
        {
            BigDecimal courseFee = new BigDecimal(courseFeeStr);
            int totalSeats = Integer.parseInt(totalSeatsStr);

            String result;
            if (isEditMode && editingCourse != null)
            {
                result = adminCourseService.updateCourse(
                    editingCourse.getId(),
                    title, location, day, courseFee, totalSeats, enabled
                );
            }
            else
            {
                result = adminCourseService.addCourse(title, location, day, courseFee, totalSeats);
            }

            if (result == null)
            {
                messageLabel.setText(isEditMode ? "Course updated successfully!" : "Course added successfully!");
                NavigationUtil.navigateTo("/view/admin_dashboard.fxml", saveButton.getScene());
            }
            else
            {
                messageLabel.setText("Error: " + result);
            }
        }
        catch (NumberFormatException ex)
        {
            messageLabel.setText("Please enter valid numbers for course fee and total seats");
        }
        catch (Exception ex)
        {
            messageLabel.setText("Error: " + ex.getMessage());
        }
    }

    @FXML
    public void onCancel()
    {
        NavigationUtil.navigateTo("/view/admin_dashboard.fxml", cancelButton.getScene());
    }

    @FXML
    public void onClear()
    {
        titleField.clear();
        locationField.clear();
        dayComboBox.setValue(null);
        courseFeeField.clear();
        totalSeatsField.clear();
        enabledCheckBox.setSelected(true);
        messageLabel.setText("");
    }
}

