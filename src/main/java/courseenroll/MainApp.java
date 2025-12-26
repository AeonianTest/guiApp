package courseenroll;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.util.Callback;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import courseenroll.db.DatabaseInit;
import courseenroll.db.ICourseDAO;
import courseenroll.db.IEnrollmentDAO;
import courseenroll.db.IUserDAO;
import courseenroll.db.CourseDAO;
import courseenroll.db.EnrollmentDAO;
import courseenroll.db.UserDAO;
import courseenroll.service.CourseService;
import courseenroll.service.EnrollmentService;
import courseenroll.service.UserService;
import courseenroll.service.AdminCourseService;
import courseenroll.service.AdminEnrollmentService;
import courseenroll.controller.LoginController;
import courseenroll.controller.SignupController;
import courseenroll.controller.DashboardController;
import courseenroll.controller.ProfileController;
import courseenroll.controller.CartController;
import courseenroll.controller.AdminDashboardController;
import courseenroll.controller.AdminCourseFormController;
import courseenroll.controller.AdminEnrollmentsController;

/*
    Main application entry point
    Controls the flow of the application
    Manages startup of Dependency Injection, Database, and FXML loading
*/
public class MainApp extends Application
{
    @Override
    public void start(Stage primaryStage) throws Exception
    {
        DatabaseInit.run();
        
        // Composition root: Build dependency tree from bottom up
        IUserDAO userDAO = new UserDAO();
        ICourseDAO courseDAO = new CourseDAO();
        IEnrollmentDAO enrollmentDAO = new EnrollmentDAO();
        UserService userService = new UserService(userDAO);
        CourseService courseService = new CourseService(courseDAO);
        EnrollmentService enrollmentService = new EnrollmentService(enrollmentDAO, courseDAO);
        AdminCourseService adminCourseService = new AdminCourseService(courseDAO);
        AdminEnrollmentService adminEnrollmentService = new AdminEnrollmentService(enrollmentDAO, courseDAO, userDAO);

        /* 
            FXMLLoader -> Callback interface -> anonymous controller factory -> controller returned as generic Object
            Slightly convoluted method to achieve DI
        */
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
        loader.setControllerFactory(new Callback<Class<?>, Object>()
        {
            @Override
            public Object call(Class<?> type)
            {
                if (type == LoginController.class) return new LoginController(userService);
                if (type == SignupController.class) return new SignupController(userService);
                if (type == DashboardController.class) return new DashboardController(courseService, enrollmentService);
                if (type == ProfileController.class) return new ProfileController(userService, enrollmentService, courseService);
                if (type == CartController.class) return new CartController(courseService, enrollmentService);
                if (type == AdminDashboardController.class) return new AdminDashboardController(adminCourseService, adminEnrollmentService);
                if (type == AdminCourseFormController.class) return new AdminCourseFormController(adminCourseService);
                if (type == AdminEnrollmentsController.class) return new AdminEnrollmentsController(adminEnrollmentService);
                
                // Hail Mary reflection if no matching controller found
                try
                {
                    return type.getDeclaredConstructor().newInstance();
                }
                catch (Exception ex)
                {
                    throw new RuntimeException(ex);
                }
            }
        });

        Parent root = loader.load();
        Scene scene = new Scene(root, 900, 600);
        scene.setUserData(loader.getControllerFactory());

        primaryStage.setTitle("CourseEnroll");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Core of the application
    public static void main(String[] args)
    {
        launch(args);
    }
}