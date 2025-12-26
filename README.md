# Course Enrollment System

CourseEnroll is a mock GUI-based application developed in **Java** using **JavaFX** to manage course enrollments for students. It allows users to browse courses, enroll in seats, confirm enrollment, and track their enrollment history. Additionally the application can be configured through an admin GUI portal.

The primary purpose of developing this application was to improve my OOP skills, and futher my knowledge of basic GUI development with JavaFX.

## Features

This application implements all core requirements for managing students and courses:

### User Management
* **Secure Sign Up:** New students register with a full name, unique username, email, and a password.
    * **Password Policy:** Passwords are at least 8 characters, including letters, numbers, at least 1 uppercase letter, and 1 special character
    * **Secure Storage:** Passwords are encrypted using the **SHA-256** hash function before being stored in the database.
* **Login/Logout:** Students log in with credentials and can log out gracefully in the application.
* **Password Update:** Students can change their password via the GUI.

### Dashboard & Browsing
* **Personalized Dashboard:** Displays a welcome message upon login for the student.
* **Course Listing:** Lists all available courses, reading initial data from the provided `courses.csv`.

### Enrollment & Confirmation
* **Enrollment:** Students can select courses, specify hours per session, and seats.
* **Cart Management:** Students can modify enrollments (remove/update hours) before confirmation.
* **Date Validation:** Students cannot enroll in courses that have already passed in the current week.
* **Confirmation:** Requires a valid 6-digit confirmation code. Total enrollment value upon success.

### History & Persistence
* **Enrollment History:** Students view a history of their enrollments, displayed in **reverse chronological order** (most recent first).
* **Data Persistence:** All course seat availability and student data is saved to the database and reflected upon re-login.

### Admin Features
* **Admin Dashboard:** Accessible through signing in with an Admin user configured in the application
* **Course View:** View all the existing courses available
* **Disable & Enable Courses:** Control the availability of courses
* **Course Creation:** Manage Courses through creation, editing and deletion of courses

## Technology Stack

* **Programming Language:** Java
* **GUI:** JavaFX
* **Data Persistence:** **MySQL** using **JDBC**
* **Build Tool:** Maven

### Database Choice
The application uses **MySQL** as the chosen database for managing all persistent data (users, courses, and enrollments).

### Design Patterns
* **Pattern 1:** Model-View-Controller (MVC)
* **Pattern 2:** Dependency Injection (DI)

##  Setup and Running

1.  **Prerequisites:** Ensure you have **Java 21** (or a compatible version) installed.
2.  **Configure env:** Create a `.env` at project root (or export shell env vars matching these keys):

    ```
    DB_URL=jdbc:mysql://localhost:3306/courseenrolldb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    DB_USER=root
    DB_PASSWORD=YourPasswordHere
    ```

3.  **Set up MySQL Database:**
    ```SQL
    CREATE DATABASE courseenrolldb;
    ```

4.  **Run Application:** Run the application CourseEnroll using the following command, or by targeting in your IDE the `MainApp.java` for startup:

    ```bash
    mvn clean javafx:run
    ```

---

## Project Structure

The project follows a standard Maven and MVC build structure:

| Directory | Content |
| :--- | :--- |
| `src/main/java/courseenroll/controller`| JavaFX Controllers for handling user events. |
| `src/main/java/courseenroll/db` | Manages database access operations. |
| `src/main/java/courseenroll/model` | Domain objects (e.g., `User`, `Course`, `Enrollment`). |
| `src/main/java/courseenroll/service` | Business logic and validation. |
| `src/main/java/courseenroll/util`| Program utilities to perform reusable non-business logic actions. |
| `src/main/resources/view` | FXML files defining the GUI layout (the View). |
| `src/main/resources` | Initial data files (`courses.csv`, `schema.sql`) configuration. |
| `test/java/courseenroll` | Files containing the tests for the application |

---

## Usage

1.  Launch the application and use the **"Sign Up"** screen to create a new student account.
2.  Sign up a Student account through the UI
3.  Log in with confirmed Student details from the sign in page
4.  Select and confirm a course in the dashboard
5.  View, edit and confirm the selections in the cart
6.  Confirm the Items using a 6-digit confirmation code
7.  Export enrollment history through the profile page

## Testing

1.  Navigate in a terminal session to the root of the repository
2.  Execute `mvn test`
