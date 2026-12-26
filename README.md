# Hospital Management Backend

This is the backend of a hospital management app, built with Java and Spring Boot. It stores patients, doctors, appointments and bills in MySQL, and gives a REST API to work with them.

It is a backend only, so there are no web pages. You call it with `curl` or Postman.

## What it does

- **Patients:** create, read, update and delete patients.
- **Doctors:** create, read and delete doctors, with their speciality.
- **Appointments:** book a patient with a doctor on a date and time.
- **Bills:** create a bill for a patient and a doctor, with an amount and a status.
- **Clear errors for patients:** updating a patient who does not exist returns `404`. Deleting a patient who still has bills or appointments returns `409 Conflict` with a message.
- **Pages:** lists of patients, doctors and appointments are returned one page at a time.

**Tech:** Java 26, Spring Boot 4, Spring Data JPA (Hibernate), MySQL 8, Log4j2, Lombok, Gradle, JUnit 5 and Mockito.

## How the code is organised

A request goes through three layers:

```mermaid
flowchart LR
    C[Client] -->|JSON| Controller
    Controller --> Service
    Service --> Repository
    Repository --> MySQL[(MySQL)]
```

| Folder | Job |
|---|---|
| `Controllers` | Receives the HTTP request and sends the response |
| `Services` | Holds the logic, such as finding the patient and doctor for an appointment |
| `Repositories` | Reads and writes the database with Spring Data JPA |
| `Models` | The database tables as Java classes |
| `Dtos` | The JSON that comes in, and some of the JSON that goes out |

This is how the tables are linked:

```mermaid
erDiagram
    PATIENT |o--o{ APPOINTMENT : has
    DOCTOR |o--o{ APPOINTMENT : has
    PATIENT |o--o{ BILL : has
    DOCTOR |o--o{ BILL : has
```

## Run it

You need [Java 26 (JDK)](https://adoptium.net/temurin/releases/?version=26) and [Docker Desktop](https://www.docker.com/products/docker-desktop/). Docker is only used for MySQL.

**1. Get the code**

```
git clone https://github.com/sahil95A/HospitalManagementApp-Backend.git
cd HospitalManagementApp-Backend
```

**2. Start MySQL**

```
docker run --name hospital-mysql -e "MYSQL_ROOT_PASSWORD=sahil#123" -e MYSQL_DATABASE=hospital_db_local -p 3306:3306 -d mysql:8
```

Wait about 30 seconds the first time, while MySQL sets itself up.

**3. Start the app**

On Windows:

```
.\gradlew.bat bootRun
```

On macOS or Linux:

```
sh gradlew bootRun
```

The app is ready when you see `Started HospitalManagementAppApplication`. It runs on `http://localhost:8080` and creates the tables by itself.

- If you already have MySQL on port 3306, skip step 2. Create a database called `hospital_db_local`, and put your own username and password in `src/main/resources/application.yml`.
- To stop the app, press `Ctrl + C`. To delete MySQL and all saved data, run `docker rm -f hospital-mysql`.

## Demo

These commands work in Windows Command Prompt, macOS and Linux. Run them in order, in a new terminal, on an empty database.

### 1. Add a patient and a doctor

```
curl -i -X POST http://localhost:8080/api/v1/patients -H "Content-Type: application/json" -d "{\"name\":\"Asha\",\"age\":30,\"phoneNum\":9999999999}"
curl -i -X POST http://localhost:8080/api/v1/doctors -H "Content-Type: application/json" -d "{\"name\":\"Dr Rao\",\"age\":45,\"gender\":\"M\",\"phoneNum\":8888888888,\"speciality\":\"Cardiology\"}"
```

Both return `200`. The patient and the doctor each get id `1`.

### 2. Book an appointment

```
curl -i -X POST http://localhost:8080/api/v1/appointments -H "Content-Type: application/json" -d "{\"title\":\"Heart check-up\",\"date\":\"2027-01-15\",\"time\":\"10:30:00\",\"pId\":1,\"dId\":1}"
```

Returns `200` with `patientName` `Asha` and `doctorName` `Dr Rao`. `pId` is the patient id and `dId` is the doctor id.

### 3. See the patient with their appointment

```
curl -i http://localhost:8080/api/v1/patients/1
```

Returns `200`. The `appointments` list has the new appointment and its doctor.

### 4. Create a bill

```
curl -i -X POST http://localhost:8080/api/v1/bills -H "Content-Type: application/json" -d "{\"patientId\":1,\"doctorId\":1,\"amount\":500,\"billStatus\":\"PENDING\"}"
```

Returns `200` with the patient name, doctor name, amount and status.

### 5. Try to delete the patient

```
curl -i -X DELETE http://localhost:8080/api/v1/patients/1
```

Returns `409` with this message, and the patient is kept:

```json
{"message":"Patient 1 cannot be deleted because they still have bills or appointments"}
```

### 6. Update the patient

```
curl -i -X PUT http://localhost:8080/api/v1/patients/1 -H "Content-Type: application/json" -d "{\"name\":\"Asha Sharma\",\"age\":31,\"gender\":\"F\",\"phoneNum\":9999999999}"
curl -i -X PUT http://localhost:8080/api/v1/patients/99 -H "Content-Type: application/json" -d "{\"name\":\"Nobody\",\"age\":20}"
```

The first call returns `200` with the new values. The second returns `404`, because patient `99` does not exist.

## API

All addresses start with `http://localhost:8080/api/v1`. Paged lists return 10 items by default. Add `?page=0&size=5` to change this.

| Method | Address | What it does |
|---|---|---|
| GET, POST | `/patients` | List (paged) or create patients |
| GET, PUT, DELETE | `/patients/{id}` | Read, update or delete one patient |
| GET, POST | `/doctors` | List (paged) or create doctors |
| GET, DELETE | `/doctors/{id}` | Read or delete one doctor |
| GET, POST | `/appointments` | List (paged) or create appointments |
| GET, DELETE | `/appointments/{id}` | Read or delete one appointment |
| POST | `/bills` | Create a bill |
| GET, DELETE | `/bills/{id}` | Read or delete one bill |

## How the 409 on patient delete works

Each bill and appointment row stores the id of its patient. This link is a foreign key, so MySQL refuses to delete a patient while another row still points to them.

Spring turns that database error into a `DataIntegrityViolationException`. The controller catches it and returns `409 Conflict` with a clear message, instead of a `500` error.

The database does the check, so it is always correct. If the code first looked for bills and then deleted the patient, someone could add a bill between the two steps.

## Tests

`PatientControllerTest` checks updating and deleting a patient, including the `404` and `409` cases. It uses a fake repository made with Mockito, so it does not need a database:

```
.\gradlew.bat test --tests "*PatientControllerTest"
```

On macOS or Linux, use `sh gradlew` instead of `.\gradlew.bat`. There is one more test, which checks that the app starts. It needs MySQL to be running.

## Known limits

- There is no login, so anyone can call any address.
- Input is not checked. For example, an appointment with a wrong patient id is saved without a patient.
- Gender is not saved when a patient is created. It is saved when the patient is updated.
- Listing all bills, and finding a bill by patient, do not work correctly yet, so they are not in the table above.
- Deleting an appointment or a bill works, but returns `404` instead of `204`.
- Deleting a doctor who still has bills or appointments returns `204`, but the doctor is not deleted.
- Flyway is connected, but it does not run the SQL file in the `migration` folder. Hibernate creates the tables.
- The database password in this repository is for local use only.
