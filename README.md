# Plainsight

Project Repo for The Javasaurs

Plainsight is a JavaFX desktop chat application built by **The Javasaurs** for UTSA CS3443: Application Programming. Users can create local accounts, organize conversations into servers and channels, manage friends, send direct messages, and change their settings.

## Contributors

- Mason Johnson
- Brandon Ibarra
- Santiago Lara Vasquez

## Requirements

- IntelliJ IDEA
- JDK 21
- Internet access on the first run so IntelliJ can download Maven dependencies
- Write access to the project folder so the application can save its data

## How to Run in IntelliJ IDEA

1. On GitHub, select **Code → Download ZIP** and extract the ZIP.
2. In IntelliJ IDEA, select **File → Open**. Choose the `pom.xml` file in the extracted folder and select **Open as Project**. Wait for Maven to finish importing.
3. Go to **File → Project Structure → Project** and set the **Project SDK** to **JDK 21**. If it isn't installed, select **Download JDK** and choose version 21.
4. Open **View → Tool Windows → Maven**.
5. Click **Execute Maven Goal** in the Maven panel. In the popup, enter `mvn clean javafx:run` and press **Enter**.
6. When Plainsight opens, create a local account and sign in. To try direct messages, create a second local account in the same project and switch between the two accounts.

If Maven reports `release version 21 not supported`, open **Settings → Build, Execution, Deployment → Build Tools → Maven → Runner**, set **JRE** to **JDK 21**, and run the Maven goal again.

## Project Structure

- **Model and services:** Java classes represent application data and handle operations such as loading channels and saving messages.
- **View:** FXML and CSS files in `src/main/resources` define the screens and styles.
- **Controller:** Java controllers in `src/main/java` respond to user actions and call the application services.
- **Local storage:** The application uses files under `data/`, including CSV files, to save accounts, channels, and messages between runs.

## Known Issues and Limitations

- Accounts and messages are stored locally. Direct messages do not sync across computers.
- Use test credentials and sample messages when trying the app. Keep personal accounts and messages out of the repository.
