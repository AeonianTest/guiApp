package courseenroll.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import courseenroll.service.UserService;
import courseenroll.service.Session;
import courseenroll.model.User;
import courseenroll.util.NavigationUtil;

/*
    Controller class for the login
    Handles the login process and the redirection to the appropriate dashboard
*/
public class LoginController
{
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final UserService userService;

    public LoginController(UserService userService)
    {
        this.userService = userService;
    }

    @FXML
    public void onLogin(ActionEvent event)
    {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username == null || username.isBlank() || password == null || password.isBlank())
        {
            messageLabel.setText("Please enter username and password");
            return;
        }
        
        User user = userService.login(username, password);
        if (user == null)
        {
            messageLabel.setText("Invalid credentials");
            return;
        }
        Session.setCurrentUser(user);
        
        // Handle admin and regular user redirects
        if (user.isAdmin())
        {
            NavigationUtil.navigateTo("/view/admin_dashboard.fxml", usernameField.getScene());
        }
        else
        {
            NavigationUtil.navigateTo("/view/dashboard.fxml", usernameField.getScene());
        }
    }

    @FXML
    public void goToSignup(ActionEvent event)
    {
        NavigationUtil.navigateTo("/view/signup.fxml", usernameField.getScene());
    }
}


