# Online Student Course Registration & Management System

## Requirements
- JDK 17 or newer
- Maven 3.8 or newer
- Internet access for Maven dependencies (or a preconfigured Maven cache)

## Run the application

On Windows, double-click `run.bat`, or run:

```powershell
cd C:\Users\Atul\Desktop\internship\CourseRegistrationSystem
mvn clean package
mvn exec:java
```

Open http://localhost:8080/

The project uses an H2 file database stored in `data/course_registration.mv.db`. No separate database server is required for the default run.

Demo administrator:
- Email: `admin@college.edu`
- Password: `admin123`

To use MySQL instead, set environment variables before launching:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/course_registration"
$env:DB_USER="root"
$env:DB_PASSWORD="your_password"
mvn exec:java
```

Before using MySQL, execute `sql/schema.sql` with a MySQL client.

## Deploy to Tomcat

Build `target/CourseRegistrationSystem.war` and copy it into a Tomcat 10.1+ `webapps` directory.

## Screenshots

Screenshots can be captured from the login, course catalog, my courses, and administrator dashboard pages.
