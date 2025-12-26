package courseenroll.util;

import javafx.fxml.FXMLLoader;
import javafx.util.Callback;
import javafx.scene.Scene;
import javafx.stage.Stage;

/*
    Utility class for navigating between views
    Handles the loading of FXML files and the reuse of controller factories
*/
public final class NavigationUtil
{
    private NavigationUtil() {}

    // Navigate to a new FXML view, replacing the current scene
    public static void navigateTo(String fxmlPath, Scene currentScene)
    {
        try
        {
            Stage stage = (Stage) currentScene.getWindow();
            FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));

            // Reuse controller factory from current scene if set using hacky cast to callback interface
            if (currentScene.getUserData() instanceof Callback)
            {
                loader.setControllerFactory((Callback<Class<?>, Object>) currentScene.getUserData());
            }

            Scene newScene = new Scene(loader.load());
            if (loader.getControllerFactory() != null)
            {
                newScene.setUserData(loader.getControllerFactory());
            }
            
            stage.setScene(newScene);
        }
        catch (Exception ex)
        {
            System.err.println("Navigation error to " + fxmlPath + ": " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
