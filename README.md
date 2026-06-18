# CSCB525 E-Property Manager

## A console database application utilizing Hibernate and MySQL to handle residential property management operations and financial tracking

This is my university coursework project for the CSCB525 database course at New Bulgarian University. It is a Java console application built with Hibernate (JPA) and MySQL. The system manages property records for management companies. I implemented basic CRUD operations for companies, employees, buildings, apartments, residents, and pets. It also tracks monthly taxes for apartments and logs payments processed by employees. Everything stores directly into a MySQL database. It is developed solely for academic evaluation.

### Project Demonstration
![E-Property Manager CLI](path/to/demo_placeholder.png)

## End-User Guide

I made a simple console menu to interact with the system. To run this app as a user, you need Java installed on your machine. Follow these steps:

1. Make sure you have a local MySQL database server running.
2. Run the executable JAR or compile and run directly via the command line.
3. You will see a text menu in your terminal.
4. Type numbers to navigate between company management, employee tracking, and tax reports.
5. Enter `0` when you want to exit.

The main entry point of the program is [Main.java](file:///Users/apavlov/Downloads/Git%20Projects/CSCB525_E-Property_Manager/src/main/java/com/nbu/Main.java).

## Installation for Contributors

If you want to contribute, test, or review my code, here is how you can set up the workspace on your machine.

### Prerequisites
- Java JDK 25
- Apache Maven 3.9+
- MySQL Server 8.0+

### Step 1: Clone the repository
Get the source code onto your local machine:
```bash
git clone https://github.com/your-username/CSCB525_E-Property_Manager.git
cd CSCB525_E-Property_Manager
```

### Step 2: Configure Database Settings
Before compiling, you must edit the database configuration file. Open the Hibernate properties file:
[hibernate.properties](file:///Users/apavlov/Downloads/Git%20Projects/CSCB525_E-Property_Manager/src/main/resources/hibernate.properties)

Change the username and password to match your local MySQL configuration:
```properties
hibernate.connection.username=your_mysql_username
hibernate.connection.password=your_mysql_password
hibernate.connection.url=jdbc:mysql://localhost:3306/e-propertymanagement?createDatabaseIfNotExist=true&useSSL=true
```
The application automatically creates the database schema on startup. It uses the `hibernate.hbm2ddl.auto=create` setting.

### Step 3: Seed initial data
The first time you run the application, it automatically seeds random but realistic Bulgarian data. This is handled by [DataSeeder.java](file:///Users/apavlov/Downloads/Git%20Projects/CSCB525_E-Property_Manager/src/main/java/com/nbu/configuration/DataSeeder.java). It populates companies, employees, and residents with valid Bulgarian UCN (Unified Civil Number) codes using a custom algorithm. You do not need to insert mock data manually.

### Step 4: Run Unit Tests
I wrote JUnit 5 unit tests for all database access layers (DAOs). To execute these tests, run:
```bash
mvn test
```

### Step 5: Build and Run
To launch the console menu, execute this Maven command:
```bash
mvn compile exec:java -Dexec.mainClass="com.nbu.Main"
```

## Known Issues

My application is well tested, but it is a university project. Because of this, it has some limitations:

- **Hardcoded Credentials:** The default database username and password are saved inside [hibernate.properties](file:///Users/apavlov/Downloads/Git%20Projects/CSCB525_E-Property_Manager/src/main/resources/hibernate.properties). This is not safe for real-world projects.
- **Scanner Bugs:** The keyboard input parser uses the standard Java `Scanner`. Sometimes, if you type random text instead of a number in some deep menus, it could crash or loop.
- **Strict UCN Validator:** The validator for the Bulgarian UCN (EGN) enforces exact rules. The logic is implemented in [ValidUCNValidator.java](file:///Users/apavlov/Downloads/Git%20Projects/CSCB525_E-Property_Manager/src/main/java/com/nbu/validator/ValidUCNValidator.java). It checks the checksum and birth date based on the century. If you add residents manually, you must provide a mathematically correct Bulgarian UCN, or the validation will fail.

## Future Plans

Here is what I plan to add to make this project better:

- I want to build a modern web GUI using Spring Boot and React to replace the boring text menus.
- I will implement a proper login system with password encryption to prevent random users from deleting database records.
- I plan to add a feature that automatically generates PDF invoices for monthly building maintenance fees.
