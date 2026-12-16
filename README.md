# Urban Wildlife Rescue Coordination System

A Java-based command-line application for managing urban wildlife rescue incidents, coordinating rescue teams, and
monitoring rescue operations.

---

## 1. Project Overview

The Urban Wildlife Rescue Coordination System is designed to support the management and coordination of wildlife rescue
operations.

The system allows wildlife incidents to be recorded and match with a suitable team.

The application uses a CSV for storage. The application loads these records at runtime and saves changes to the
corresponding files.

## 2. Main Features

### Wildlife Incident Management

- Register new wildlife rescue incidents
- Record animal type, condition, number of animals, and location
- Record special details about the incident
- View and search incidents

### Incident Priority Management

- Assess incidents based on their recorded circumstances
- Categorize incidents using priority levels (Critical, High, Medium, Low, Unassessed)
- Support the prioritization of incidents requiring urgent attention.

### Rescue Team Management

- Register rescue teams
- Maintain team members information
- Record supported animal types, rescue skills and available equipment
- Maintain team availability and workload

### Rescue Team Matching and Assignment

- Identify teams that support the relevant animal type
- Track incident status
- Update incidents as rescue operations progress

### Report Generation

- Generate reports for pending incidents and completed incidents
- Include incident information and total incident counts
- Save generated reports in the `reports` directory

## 3. User Roles

The application provides role-based menus for three user categories.

### Reporter

A reporter can:

- Submit a new wildlife incident

### Rescue Coordinator

A rescue coordinator is responsible for managing rescue operations. The coordinator can:

- View and search incidents
- Register rescue teams
- Assign rescue teams to incidents
- Update incident status
- Generate rescue reports

### Rescue Team Member

A rescue team member can:

- View incidents assigned to their rescue team
- Update rescue progress where permitted by the application.

## 4. Technologies and Development Environment

| Component                             | Technology                   |
|---------------------------------------|------------------------------|
| Programming language                  | Java 11 or newer             |
| Application interface                 | Command-Line Interface (CLI) |
| Development IDE                       | IntelliJ IDEA                |
| Operating system used for development | Windows                      |
| Data storage                          | CSV files                    |
| Unit testing                          | JUnit 5                      |
| Version control                       | Git and GitHub               |
| File handling                         | Java I/O and NIO             |
| Data structures                       | Java Collections Framework   |

## 5. Project Structure

The project is organised into packages according to their responsibilities.

```text
UrbanWildlifeRescueSystem/
│
├── src/
│   │
│   ├── model/
│   │
│   ├── parser/
│   │   
│   ├── service/
│   │   
│   ├── data/
│   │   
│   ├── util/
│   │   
│   └── ui/
│       └── helper/
│
├── data/
│
├── reports/
│   
├── test/
│   
└── README.md
```

### Package Responsibilities

| Package     | Responsibility                                                                    |
|-------------|-----------------------------------------------------------------------------------|
| `model`     | Defines the system's main objects, attributes, relationships, and enumerations    |
| `parser`    | Converts CSV data into Java objects and prepares incident objects for CSV storage |
| `service`   | Interact between models and ui                                                    |
| `data`      | Handles low-level CSV file creation, reading, parsing, and saving                 |
| `util`      | Provides supporting functionalities                                               |
| `ui`        | Full CLI guidlines                                                                |
| `ui.helper` | Contains functionalities                                                          |

`Main.java` is the application entry point. It initialises the required components, loads the saved data, creates the
console interface, and starts the application.

## 6. Data Storage and CSV File Structure

The application uses three CSV files located in the `data` directory.

### 6.1 incidents.csv

```csv
incidentId,animalType,animalCategory,animalCondition,numberOfAnimals,location,immediateDanger,specialRequirements,reporterName,reporterContact,recordedByStaffId,recordedByName,recordedByContact,priority,status,assignedTeamId
```

### 6.2 rescue_teams.csv

```csv
teamId,teamName,supportedAnimalTypes,rescueSkills,availableEquipment,status,currentWorkload,maxSimultaneousIncidents
```

### 6.3 team_members.csv

```csv
staffId,name,contactNumber,teamId
```

### 6.5 CSV Data Requirements

Fallow this steps when editing CSV files manually:

- Keep the column order unchanged
- Do not remove required columns
- Use valid enum values for priority and status
- Use `true` or `false` for immediate danger
- Separate multiple list values with `|`
- Leave `assignedTeamId` blank when an incident has not been assigned
- Keep IDs consistent across related files
- Avoid manually changing IDs of existing records unless all related references are updated

## 8. Installation and Setup

### Requirements

Before running the project, ensure that the following are available:

1. Java Development Kit (JDK) 11 or newer
2. Git, if cloning the project from GitHub
3. A compatible JUnit 5 setup for running unit tests

### Clone the Repository

If the project is hosted on GitHub, open a terminal and run:

```bash
git clone <repository-url>
```

Alternatively, download the project as a ZIP file and extract it.

### Open the Project

1. Select **Open**
2. Select the `UrbanWildlifeRescueSystem` project folder
3. Configure the Project SDK using JDK 11 or newer
4. Ensure the source and test directories are configured correctly

## 9. Running the Application

1. Go to the `src` file directory and open a terminal
2. Compile the program using

```bash 
javac Main.java
```

3. After that run the compiled class using

```bash
java Main
```

## 10. Incident and Team Status Values

### Incident Priority

| Value        | Meaning                                        |
|--------------|------------------------------------------------|
| `UNASSESSED` | Priority has not yet been assessed.            |
| `CRITICAL`   | Requires the highest level of attention.       |
| `HIGH`       | Requires urgent attention.                     |
| `MEDIUM`     | Requires attention but is below high priority. |
| `LOW`        | Lower priority relative to other incidents.    |

### Incident Status

| Value                | Meaning                                 |
|----------------------|-----------------------------------------|
| `PENDING_ASSIGNMENT` | No rescue team has been assigned.       |
| `ASSIGNED`           | A rescue team has been assigned.        |
| `IN_PROGRESS`        | Rescue operations are in progress.      |
| `COMPLETED`          | The rescue incident has been completed. |

### Rescue Team Status

| Value         | Meaning                                |
|---------------|----------------------------------------|
| `AVAILABLE`   | The team is available for assignments. |
| `ASSIGNED`    | The team currently has assigned work.  |
| `UNAVAILABLE` | The team cannot accept assignments.    |

## 11. Troubleshooting

| Problem                        | Possible solution                                                                                       |
|--------------------------------|---------------------------------------------------------------------------------------------------------|
| Application does not start     | Check the Project SDK and ensure JDK 11 or newer is configured.                                         |
| CSV file not found             | Confirm that the `data` directory and required CSV files exist.                                         |
| Invalid CSV data               | Check the column count, column order, values, and separators.                                           |
| Duplicate ID error             | Check whether the same incident, team, or staff ID already exists.                                      |
| Rescue team cannot be assigned | Check team availability, supported animal types, and current workload.                                  |
| Reports are not generated      | Check that the application has permission to create or write to the `reports` directory.                |
| JUnit tests do not run         | Check that JUnit 5 is added to the project dependencies and the test directory is configured correctly. |

---