# GameFlix prototype

This version builds on the registration, login, and profile API in the original
README. The browser page connects those endpoints to the game catalog and
subscription screens.

## Run in IntelliJ

1. Open this folder as a Maven project with Java 21. Reload Maven.
2. Set up MySQL using the original README and schema.sql. Copy
   src/main/resources/application.properties.example to application-local.properties
   in the same folder and set your own local database password and JWT secret.
   Do not commit that local file.
3. Run GameflixAuthApplication and open http://localhost:8080/.
   Hibernate creates the games and subscriptions tables with the existing
   ddl-auto=update setting. The catalog starts empty.
4. Register and sign in. The account section displays your profile and numeric
   account ID. Choose BASIC, change to PREMIUM, then cancel to check the subscription flow.
5. To enable admin actions, register a trusted account first and note its ID.
   Add app.admin.user-id=YOUR_NUMERIC_ID to application-local.properties and restart
   the app. Sign in as that account to add, update, or remove games.
   Sign in as a different account and confirm that saving a game is denied.
   If the database is recreated, clear or recheck the configured ID before
   enabling admin access again. Admin changes are disabled when no ID is configured.

## Run the JUnit assignment tests

Open src/test/java/com/gameflix/auth/game/GameServiceTest.java and run the class
using the green triangle in IntelliJ. No database or Docker container is needed.
The three tests check listing games, finding an existing game, and returning
404 for a missing game. Use the actual passing result for your screenshot.
Commit and push the test file, then copy its direct GitHub file link.
Do not commit application-local.properties or any credentials.

## What changed

- Added the game package: Game, GameRepository, GameService, and GameController.
- Added the subscription package for viewing plans, selecting or changing a plan,
  checking current status, and canceling. The signed-in user's ID comes from the
  JWT; callers do not supply another user's ID.
- Added GameflixPageController, a Thymeleaf template, and browser JavaScript.
- Added GameServiceTest. The original authentication test was left in place.
- Edited pom.xml to add Thymeleaf and SecurityConfig.java to allow the home page
  and JavaScript to load before sign-in. The existing API security rules remain.
- The original credentials file, IDE settings, build output, and Git history are
  not in this ZIP. The original archive was not changed.

Prototype limits: two fixed plans, no billing or game streaming, and one admin
account assigned through local deployment configuration. Account management here
means registration, sign-in, profile viewing, and browser sign-out.
