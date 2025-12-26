package courseenroll.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import courseenroll.service.UserService;
import courseenroll.util.NavigationUtil;
import courseenroll.model.User;

/*
    Controller class for the signup
    Handles the signup process and the redirection to the login
*/
public class SignupController
{
    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final UserService userService;

    public SignupController(UserService userService)
    {
        this.userService = userService;
    }

    @FXML
    public void onSignup(ActionEvent event)
    {
        String fullName = fullNameField.getText();
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();

        String validation = userService.validateSignup(fullName, username, email, password);
        if (validation != null)
        {
            messageLabel.setText(validation);
            return;
        }

        User created = userService.signup(fullName, username, email, password);
        if (created == null)
        {
            messageLabel.setText("Signup failed: username/email taken or DB error");
            return;
        }
        
        messageLabel.setText("Account created! Please login.");
        NavigationUtil.navigateTo("/view/login.fxml", usernameField.getScene());
    }

    @FXML
    public void goToLogin(ActionEvent event)
    {
        NavigationUtil.navigateTo("/view/login.fxml", usernameField.getScene());
    }
}


