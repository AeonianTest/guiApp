package courseenroll.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import courseenroll.model.Course;
import courseenroll.model.Enrollment;
import courseenroll.service.CourseService;
import courseenroll.service.EnrollmentService;
import courseenroll.service.Session;
import courseenroll.util.NavigationUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/*
    Controller class for the cart
    Handles the loading of cart items, and the updating, confirming, and removing of cart items
*/
public class CartController
{
    @FXML private Label welcomeLabel;
    @FXML private TableView<Enrollment> cartTable;
    @FXML private TableColumn<Enrollment, String> courseTitleCol;
    @FXML private TableColumn<Enrollment, String> locationCol;
    @FXML private TableColumn<Enrollment, String> dayCol;
    @FXML private TableColumn<Enrollment, Integer> seatsCol;
    @FXML private TableColumn<Enrollment, Integer> hoursCol;
    @FXML private TableColumn<Enrollment, BigDecimal> totalValueCol;
    @FXML private TableColumn<Enrollment, String> actionCol;
    @FXML private Label messageLabel;

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public CartController(CourseService courseService, EnrollmentService enrollmentService)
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

        // Set up table columns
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
        actionCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("Confirm"));

        loadCartItems();
    }

    private void loadCartItems()
    {
        if (Session.getCurrentUser() != null)
        {
            List<Enrollment> cartItems = enrollmentService.getCartItems(Session.getCurrentUser().getUserId());
            cartTable.setItems(FXCollections.observableArrayList(cartItems));
        }
    }

    @FXML
    public void updateSelectedItem()
    {
        Enrollment selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null)
        {
            messageLabel.setText("Please select an item to update");
            return;
        }

        // Create custom dialog pane for updating seats and hours
        Dialog<UpdateResult> dialog = new Dialog<>();
        dialog.setTitle("Update Enrollment");
        dialog.setHeaderText("Update Seats and Hours");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        // Add input fields
        TextField seatsField = new TextField(String.valueOf(selected.getSeats()));
        TextField hoursField = new TextField(String.valueOf(selected.getHoursPerSession()));

        grid.add(new Label("Number of seats (1-3):"), 0, 0);
        grid.add(seatsField, 1, 0);
        grid.add(new Label("Hours per session (1-3):"), 0, 1);
        grid.add(hoursField, 1, 1);
        dialog.getDialogPane().setContent(grid);

        ButtonType updateButtonType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);

        // Enable/disable update button based on input validation
        Button updateButton = (Button) dialog.getDialogPane().lookupButton(updateButtonType);
        updateButton.setDefaultButton(true);

        // Validate input in real-time
        seatsField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateButton.setDisable(!isValidInput(seatsField.getText(), hoursField.getText()));
        });
        hoursField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateButton.setDisable(!isValidInput(seatsField.getText(), hoursField.getText()));
        });

        // Set initial state
        updateButton.setDisable(!isValidInput(seatsField.getText(), hoursField.getText()));

        // Convert result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButtonType)
            {
                try 
                {
                    int seats = Integer.parseInt(seatsField.getText());
                    int hours = Integer.parseInt(hoursField.getText());
                    return new UpdateResult(seats, hours);
                } 
                catch (NumberFormatException ex) 
                {
                    return null;
                }
            }

            return null;
        });

        Optional<UpdateResult> result = dialog.showAndWait();
        if (result.isPresent()) 
        {
            UpdateResult updateResult = result.get();
            String serviceResult = enrollmentService.updateCartItem(
                selected.getEnrollmentId(), 
                updateResult.seats, 
                updateResult.hours
            );
            
            if (serviceResult == null) 
            {
                messageLabel.setText("Item updated successfully!");
                loadCartItems();
            } 
            else 
            {
                messageLabel.setText("Error: " + serviceResult);
            }
        }
    }

    private boolean isValidInput(String seatsText, String hoursText) 
    {
        try 
        {
            int seats = Integer.parseInt(seatsText);
            int hours = Integer.parseInt(hoursText);

            return seats >= 1 && seats <= 3 && hours >= 1 && hours <= 3;
        } 
        catch (NumberFormatException ex) 
        {
            return false;
        }
    }

    // Internal Helper class for dialog result
    private static class UpdateResult 
    {
        final int seats;
        final int hours;
        
        UpdateResult(int seats, int hours) 
        {
            this.seats = seats;
            this.hours = hours;
        }
    }

    @FXML
    public void confirmSelectedItem()
    {
        Enrollment selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null)
        {
            messageLabel.setText("Please select an item to confirm");
            return;
        }

        // Show confirmation dialog with (arbitrary) 6-digit code input
        TextInputDialog codeDialog = new TextInputDialog();
        codeDialog.setTitle("Confirm Enrollment");
        codeDialog.setHeaderText("Enter Confirmation Code");
        codeDialog.setContentText("Please enter the 6-digit confirmation code:");

        Optional<String> codeResult = codeDialog.showAndWait();
        if (codeResult.isEmpty()) return;

        String confirmationCode = codeResult.get();
        if (!confirmationCode.matches("\\d{6}"))
        {
            messageLabel.setText("Invalid confirmation code. Must be exactly 6 digits.");
            return;
        }

        String result = enrollmentService.confirmEnrollment(selected.getEnrollmentId(), confirmationCode);
        if (result == null)
        {
            messageLabel.setText("Enrollment confirmed! Total value: $" + selected.getTotalValue());
            loadCartItems();
        }
        else
        {
            messageLabel.setText("Error: " + result);
        }
    }

    @FXML
    public void removeSelectedItem()
    {
        Enrollment selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null)
        {
            messageLabel.setText("Please select an item to remove");
            return;
        }

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Remove Item");
        confirmDialog.setHeaderText("Remove from Cart");
        confirmDialog.setContentText("Are you sure you want to remove this item from your cart?");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK)
        {
            boolean success = enrollmentService.removeFromCart(selected.getEnrollmentId());
            if (success)
            {
                messageLabel.setText("Item removed successfully!");
                loadCartItems();
            }
            else
            {
                messageLabel.setText("Failed to remove item");
            }
        }
    }

    @FXML
    public void clearCart()
    {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Clear Cart");
        confirmDialog.setHeaderText("Clear All Items");
        confirmDialog.setContentText("Are you sure you want to remove all items from your cart?");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK)
        {
            boolean success = enrollmentService.clearCart(Session.getCurrentUser().getUserId());
            if (success)
            {
                messageLabel.setText("Cart cleared successfully!");
                loadCartItems();
            }
            else
            {
                messageLabel.setText("Failed to clear cart");
            }
        }
    }

    @FXML
    public void confirmAllItems()
    {
        List<Enrollment> cartItems = enrollmentService.getCartItems(Session.getCurrentUser().getUserId());
        if (cartItems.isEmpty())
        {
            messageLabel.setText("Cart is empty");
            return;
        }

        // Show confirmation dialog with 6-digit code input
        TextInputDialog codeDialog = new TextInputDialog();
        codeDialog.setTitle("Confirm Enrollment");
        codeDialog.setHeaderText("Enter Confirmation Code");
        codeDialog.setContentText("Please enter the 6-digit confirmation code:");

        Optional<String> codeResult = codeDialog.showAndWait();
        if (codeResult.isEmpty()) return;

        String confirmationCode = codeResult.get();
        if (!confirmationCode.matches("\\d{6}"))
        {
            messageLabel.setText("Invalid confirmation code. Must be exactly 6 digits.");
            return;
        }

        // Confirm all items
        int successCount = 0;
        int totalValue = 0;
        
        for (Enrollment item : cartItems)
        {
            String result = enrollmentService.confirmEnrollment(item.getEnrollmentId(), confirmationCode);
            if (result == null)
            {
                successCount++;
                totalValue += item.getTotalValue().intValue();
            }
        }

        if (successCount == cartItems.size())
        {
            messageLabel.setText("All enrollments confirmed! Total value: $" + totalValue);
            loadCartItems();
        }
        else if (successCount > 0)
        {
            messageLabel.setText(successCount + " of " + cartItems.size() + " enrollments confirmed");
            loadCartItems();
        }
        else
        {
            messageLabel.setText("Failed to confirm enrollments. Please check the confirmation code.");
        }
    }

    @FXML
    public void goToDashboard()
    {
        NavigationUtil.navigateTo("/view/dashboard.fxml", cartTable.getScene());
    }

    @FXML
    public void goToProfile()
    {
        NavigationUtil.navigateTo("/view/profile.fxml", cartTable.getScene());
    }

    @FXML
    public void onLogout()
    {
        Session.clear();
        NavigationUtil.navigateTo("/view/login.fxml", cartTable.getScene());
    }
}
