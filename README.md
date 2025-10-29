# Employee Organization Analysis Application

This is a Java console application designed to analyze an organization's employee structure based on a CSV input file. It identifies managers whose salaries are outside a specified range relative to their direct subordinates' average salary, and flags employees with excessively long reporting lines to the CEO.

## Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Building the Project](#building-the-project)
  - [Running the Application](#running-the-application)
  - [Running Tests](#running-tests)
- [Configuration](#configuration)
- [Understanding the Analysis Output](#understanding-the-analysis-output)
  - [Low Salary](#low-salary)
  - [High Salary](#high-salary)
  - [Long Reporting Line](#long-reporting-line)
- [Assumptions and Error Handling](#assumptions-and-error-handling)
- [Extending the Application](#extending-the-application)
  - [Adding New Analysis Conditions](#adding-new-analysis-conditions)
  - [Changing Data Source](#changing-data-source)
- [Design Principles](#design-principles)

## Features

*   **Employee Data Loading:** Reads employee information (ID, Name, Salary, Manager ID) from a configurable source (currently CSV).
*   **Manager Salary Analysis:**
    *   Identifies managers earning less than a configurable minimum percentage (default: 20%) more than their direct subordinates' average salary.
    *   Identifies managers earning more than a configurable maximum percentage (default: 50%) more than their direct subordinates' average salary.
*   **Reporting Line Analysis:** Flags employees who have more than 4 managers between themselves and the CEO.
*   **Robust Validation:** Ensures data integrity by validating for:
    *   Exactly one CEO in the organization.
    *   No orphaned employees (employees reporting to non-existent managers).
    *   No circular reporting structures.
*   **Extensible Design:** Utilizes Object-Oriented Design (OOD) principles (SOLID) to allow easy addition of new analysis conditions and data sources without modifying core logic.
*   **Comprehensive Testing:** Includes a thorough suite of unit tests covering core logic, edge cases, and validations.
*   **Console Output:** Prints detailed analysis results to the console using a logging framework.

## Project Structure

The project follows a modular structure:

*   `src/main/java/swissre/codetest/model`: Contains the `Employee` data model.
*   `src/main/java/swissre/codetest/util`: Contains utility classes like `CsvReader` for parsing CSV files.
*   `src/main/java/swissre/codetest/repository`: Defines the `EmployeeRepository` interface and its implementations (e.g., `CsvEmployeeRepository`). This abstracts the data source.
*   `src/main/java/swissre/codetest/service`: Contains `OrganizationService`, which manages the organizational hierarchy and drives the analysis process.
*   `src/main/java/swissre/codetest/condition`: Contains the `EmployeeCondition` interface, `BaseAnalysisResult` abstract class, and concrete implementations for specific analysis conditions (e.g., `SalaryBoundCondition`, `LongReportingLineCondition`) and their respective result types.
*   `src/main/java/swissre/codetest/App.java`: The main application entry point.
*   `src/main/resources/logback.xml`: Logback configuration for console output.
*   `src/test/java/...`: Contains all unit tests for the application components.

## Getting Started

### Prerequisites

*   Java Development Kit (JDK) 11 or higher
*   Apache Maven 3.6.0 or higher

### Building the Project

Navigate to the project root directory and run the following Maven command:

```bash
mvn clean install
```

This will compile the source code, run tests, and package the application into a JAR file.

### Running the Application

1.  **Prepare `employees.csv`:** Ensure you have an `employees.csv` file in the project root directory with the following format:
    ```csv
    EmpId,FirstName,LastName,Salary,ManagerId
    1,John,Doe,100000,
    2,Jane,Smith,150000,1
    ...
    ```
    A sample `employees.csv` is provided in the project root.

2.  **Execute:** From the project root directory, run the application directly using Maven:

```bash
mvn exec:java -Dexec.mainClass="swissre.codetest.App" -Dexec.args="employees.csv"
```

The analysis results will be printed directly to your console.

### Running Tests

To execute all unit tests, navigate to the project root directory and run:

```bash
mvn test
```

## Configuration

*   **CSV File Path:** The path to the `employees.csv` file is provided as a command-line argument.
*   **Salary Analysis Percentages:** The minimum (default 20%) and maximum (default 50%) salary percentages for managers can be configured by providing values to the constructor of `SalaryBoundCondition` in `App.java`.
    ```java
    List<EmployeeCondition> conditions = Arrays.asList(
            new SalaryBoundCondition(15.0, ComparisonType.LOWER_BOUND, "Low Salary"), // Configure for 15% minimum
            new SalaryBoundCondition(40.0, ComparisonType.UPPER_BOUND, "High Salary"), // Configure for 40% maximum
            new LongReportingLineCondition()
    );
    ```

## Understanding the Analysis Output

The application produces a report that highlights employees who meet certain predefined conditions. Here's a breakdown of what the output means:

### Low Salary

This condition identifies managers who earn less than a specified percentage (default: 20%) more than the average salary of their direct subordinates. This can indicate potential salary compression issues where managers are not being compensated appropriately for their responsibilities.

**Example Output:**
```
Condition: Low Salary
- Employee ID: 124, Name: Martin Chekov, Details: Manager Martin Chekov (124) earns less than they should.. Expected: 60000.00, Actual: 45000.00, Difference: 15000.00
```

### High Salary

This condition identifies managers who earn more than a specified percentage (default: 50%) more than the average salary of their direct subordinates. This could indicate potential salary inflation or inconsistencies in the compensation structure.

**Example Output:**
```
Condition: High Salary
- Employee ID: 10, Name: Eve Adams, Details: Manager Eve Adams (10) earns more than they should.. Expected: 75000.00, Actual: 500000.00, Difference: 425000.00
```

### Long Reporting Line

This condition flags employees who have more than a specified number of managers (default: 4) between them and the CEO. Long reporting lines can indicate an overly complex organizational structure, which may lead to communication bottlenecks and reduced agility.

**Example Output:**
```
Condition: Long Reporting Line
- Employee ID: 11, Name: Karen King, Details: Employee Karen King (11) has a reporting line which is too long.. Actual Managers: 6, Max Allowed: 4, Exceeds By: 2
```

## Assumptions and Error Handling

*   **CSV Format:** The application assumes a well-formed CSV file with the headers `EmpId,FirstName,LastName,Salary,ManagerId`.
*   **Data Integrity:** It assumes that `EmpId` is a unique integer and `Salary` is a valid number. Malformed rows will be skipped and logged.
*   **File Existence:** If the specified CSV file is not found, the application will throw a `RuntimeException` and terminate.
*   **Organizational Structure:** The application validates the employee hierarchy for circular dependencies, multiple CEOs, and employees reporting to non-existent managers, and will throw a `RuntimeException` if any of these conditions are found.

## Extending the Application

### Adding New Analysis Conditions

1.  Create a new class that implements the `swissre.codetest.condition.EmployeeCondition` interface.
2.  Optionally, create a new `AnalysisResult` subclass that extends `swissre.codetest.condition.BaseAnalysisResult` if your new condition requires specific result data.
3.  Add an instance of your new condition to the `conditions` list in `App.java`.

### Changing Data Source

1.  Create a new class that implements the `swissre.codetest.repository.EmployeeRepository` interface (e.g., `DatabaseEmployeeRepository`).
2.  Modify `App.java` to instantiate your new repository implementation and pass it to the `OrganizationService` constructor.

## Design Principles

The application is designed with SOLID principles in mind:

*   **Single Responsibility Principle (SRP):** Each class has a single, well-defined responsibility.
*   **Open/Closed Principle (OCP):** The system is open for extension (new conditions, new data sources) but closed for modification of core components.
*   **Liskov Substitution Principle (LSP):** `SalaryAnalysisResult` and `ReportingLineAnalysisResult` can be substituted for `BaseAnalysisResult`.
*   **Interface Segregation Principle (ISP):** `EmployeeCondition` and `EmployeeRepository` are focused interfaces.
*   **Dependency Inversion Principle (DIP):** High-level modules (`App`, `OrganizationService`) depend on abstractions (`EmployeeRepository`, `EmployeeCondition`), not on concrete implementations.