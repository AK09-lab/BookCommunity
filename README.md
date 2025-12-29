# BookCloud Community

BookCloud Community is a simple and intuitive information system for personal library management.
This project was developed as a final academic work,
designed to meet both educational requirements and real-world usability.

The core idea is to provide users with a convenient platform to store,
manage, and interact with their book collection through a clear graphical interface.

 Compliance with Project Requirements

# Technical Stack
* JavaFX: The interface is built using FXML and modern containers. Swing is not used in this project.
* Database: Relational SQLite database. The library.db file is included and requires no additional setup.
* Java Collections Framework: ArrayList, List, and Map are used for data management and logic.

# Functionality
* Multiple Screens: Includes an authorization window, a main library dashboard, and a book viewing window.
* CRUD Logic: Implementation of creating, reading, updating, and deleting library records.

# Code Quality and Organization
* The code is logically divided into packages: controllers, models, and app.
* Application startup includes basic memory monitoring and garbage collector initialization.

 Technologies Used
* Programming Language: Java 25 (OpenJDK)
* Graphical Interface: JavaFX
* Database: SQLite (via JDBC)
* Build System: Maven

 Project Execution
The project can be launched in two ways, depending on whether you are a user or a developer.

# Option 1: Running the Executable (For Users)
Suitable for standard users without a development environment.
1. Navigate to the release folder.
2. Run the **BookCloud.exe** file (or **Run.bat** for console output).
3. Ensure the following files are in the same directory as the executable:
    * library.db
    * BookCommunity-1.0-SNAPSHOT.jar
    * books/ folder

# Option 2: Running via IntelliJ IDEA (For Developers)
Suitable for reviewing code or further development.
1. Open the project in IntelliJ IDEA.
2. Wait for Maven to load all dependencies from pom.xml.
3. Set the Project SDK to JDK 21 or higher (Java 25 recommended).
4. Locate and run the **AppLauncher** or **Main** class in the com.bookapp package.

# Project Structure
* src/main/java — Application source code.
* src/main/resources — FXML files and interface styles.
* library.db — SQLite database file.
* books/ — Storage for book files (PDF / Text).

The project is focused on readability, a clear structure,
and academic compliance without unnecessary architectural complexity.