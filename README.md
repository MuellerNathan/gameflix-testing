-- GameFlix Testing --

GameFlix is a Spring Boot prototype for a video game subscription service. This repository contains the application code and the backend tests for my JUnit assignment.

-- What do the tests cover --

GameServiceTest.java uses JUnit 5 and Mockito to check that the service:

- Returns the game catalog.
- Finds an existing game by its ID.
- Reports “not found” when a game ID doesn’t exist.

Mockito replaces the game repository during these tests, so they don’t need MySQL or Docker running.

-- How to run the tests --

Open the project in IntelliJ, right-click GameServiceTest.java under src/test/java, and select **Run GameServiceTest. You should see 3 tests passed.

--- GameFlix Login and Registration API - Implement and Test Login & Registration Endpoints ---

This Spring Boot application allows GameFlix members to register, log in, and view their account information through a protected endpoint.

--- How to Run ---

This project requires Java 21, MySQL, and IntelliJ IDEA.

Run schema.sql in MySQL Workbench to create the gameflix database and users table. The application expects a MySQL user named gameflix_app.

CREATE USER IF NOT EXISTS 'gameflix_app'@'localhost' IDENTIFIED BY 'YOUR_MYSQL_PASSWORD';

GRANT ALL PRIVILEGES ON gameflix.* TO 'gameflix_app'@'localhost';

FLUSH PRIVILEGES;

Copy application.properties.example and rename the copy application-local.properties. Replace the placeholders with your MySQL password and a JWT secret containing at least 32 characters. This local file is excluded from Git because it contains private information.

Open the project in IntelliJ as a Maven project and run GameflixAuthApplication. The service will start at http://localhost:8080.

--- Database Schema ---

CREATE DATABASE IF NOT EXISTS gameflix; USE gameflix;

CREATE TABLE IF NOT EXISTS users ( id BIGINT NOT NULL AUTO_INCREMENT, email VARCHAR(191) NOT NULL, password VARCHAR(255) NOT NULL, first_name VARCHAR(50) NOT NULL, last_name VARCHAR(50) NOT NULL, PRIMARY KEY (id), CONSTRAINT uk_users_email UNIQUE (email) );

The email column is unique to prevent duplicate accounts. The password column is large enough to store the complete encoded password.

--- Password Hashing ---

The application uses BCrypt with strength 10. I chose this setting because it meets the course requirement and provides strong password protection without making login testing too slow. Passwords are encoded before they are stored.

--- DDL Choice ---

spring.jpa.hibernate.ddl-auto=update

I chose update because it keeps registered members in the database after the application restarts. Using create-drop would delete the test data whenever the application stopped.

--- Token Lifetime ---

JWTs remain valid for 60 minutes. This provides enough time for normal testing while limiting how long a stolen token could be used. Passwords are not included in the token.

--- Test Evidence ---

I used Postman to test:

Successful registration - 201 Created
Duplicate email - 409 Conflict
Successful login - 200 OK
Incorrect password - 401 Unauthorized
Protected request with a valid token - 200 OK
Protected request without a valid token - 401 Unauthorized
I also used the following MySQL query to confirm that the password was stored as an encoded value:

SELECT id, email, password FROM users;

The Postman collection is included in the postman folder. Screenshots of the tests are included in the separate Word document.

--- Module 3 Design Change ---

My Module 3 design used a Member Service for accounts and profiles. This project keeps that responsibility but uses the class name User and table name users to match the Module 4 instructions. Login and JWT creation are included in the same service because this assignment uses one small Spring Boot application.

--- AI Use ---

I used ChatGPT while creating and testing this project. I reviewed its suggestions before deciding what to keep or change.

To organize the project, ChatGPT recommended using separate controller, service, repository, and request classes. I kept this structure because it clearly separated the responsibilities of each part of the application.
For Spring Security, the AI provided a lambda-based SecurityFilterChain. This approach was kept because it works with Spring Security 6 and matches the concepts covered in the course materials.
An initial suggestion was to check for an existing email through the application before registering a member. I adjusted this by also adding a unique database constraint, since the database should provide the final protection against duplicate registrations.
The MySQL password and JWT secret needed to be stored outside the main properties file. Following ChatGPT’s recommendation, I placed them in a local properties file and excluded that file from Git to prevent private values from being published.
When working on the README, ChatGPT helped arrange the information into the sections required by the assignment. I kept the suggested headings because they made the setup instructions, security choices, test evidence, and AI-use details easier to locate.
To confirm that I completed all required testing, I requested a checklist of the Postman tests. The checklist was useful because it covered the successful and failed requests for all three endpoints.
During troubleshooting, I shared the application errors with ChatGPT. Its explanations helped identify incorrect MySQL credentials and a JWT secret that was too short. After making the suggested corrections, I reran the application to verify that the errors were resolved.
Some generated blocks of code were difficult for me to understand at first, so I asked for simpler explanations. I then compared those explanations with the course materials, kept code that used covered concepts, and left out anything unfamiliar or unnecessary.
ChatGPT also assisted with the MySQL commands for creating the GameFlix database, users table, and gameflix_app database user. After comparing the SQL with the assignment requirements, I changed the table fields to match the GameFlix design and kept the unique email constraint because duplicate registrations must be prevented at the database level.
application.properties.example contains:

spring.datasource.url=jdbc:mysql://localhost:3306/gameflix spring.datasource.username=gameflix_app spring.datasource.password=YOUR_MYSQL_PASSWORD app.jwt.secret=REPLACE_WITH_A_RANDOM_SECRET_AT_LEAST_32_CHARACTERS_LONG
