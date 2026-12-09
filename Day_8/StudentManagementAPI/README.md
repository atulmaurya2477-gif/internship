# Student Management REST API

Spring Boot 3 + Spring Data JPA implementation of the Day 8 capstone.

## Run

The easiest option on Windows is to double-click [run.bat](/C:/Users/Atul/Desktop/internship/Day_8/StudentManagementAPI/run.bat).

Or run Maven:

```powershell
cd C:\Users\Atul\Desktop\internship\Day_8\StudentManagementAPI
mvn spring-boot:run
```

Open the browser UI at `http://localhost:8081/`. It provides a campus overview, student and teacher directories, server-side search, department filtering, pagination, CSV exports, and add/edit/delete forms.

The JSON REST API remains available at the same base URL.

Set `SERVER_PORT` in `application.properties` or run with:

```powershell
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

## Endpoints

- `GET /students`
- `GET /students?dept=CSE`
- `GET /students?search=Neha`
- `GET /students?page=0&size=10`
- `GET /students/{id}`
- `POST /students`
- `PUT /students/{id}`
- `DELETE /students/{id}`
- `GET /departments`
- `GET /teachers`
- `GET /teachers?page=0&size=10`
- `POST /teachers`
- `PUT /teachers/{id}`
- `DELETE /teachers/{id}`
