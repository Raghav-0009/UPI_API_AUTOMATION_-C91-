# 🚀 UPI API Automation Framework

Welcome to the API Automation Framework! If you are new to the team or to API automation in general, this document will guide you through how this project is built, why it is structured this way, and how to use it.

## 🛠 Tech Stack
* **Language:** Java 11
* **Build Tool:** Maven (Manages dependencies and runs tests)
* **Core Engine:** REST Assured (Handles HTTP requests and responses)
* **Testing Framework:** TestNG (Manages test execution, order, and assertions)
* **Reporting:** Allure (Generates beautiful HTML visual reports)
* **CI/CD:** GitHub Actions (Runs tests automatically in the cloud)

---

## 🏛 Architecture Overview: Service Object Model (SOM)
This framework uses a design pattern called the **Service Object Model** (similar to the Page Object Model in UI testing).
Instead of writing messy code where API URLs, headers, and test validations are all mixed together, we split them into distinct layers:
1. **Utilities Layer:** Handles configuration and token generation.
2. **Service Layer:** Handles the actual building of the API requests (Headers, Body, Endpoints).
3. **Test Layer:** Handles ONLY the validations (Status code is 200, Token is not null, etc.).

---

## 📂 Detailed File-by-File Breakdown

### 1. Root Directory (Project Configuration)
#### 📄 `pom.xml`
* **What it is:** The Project Object Model file, the "heart" of any Maven project.
* **Code Concept:** When you clone this project, you don't have REST Assured or TestNG on your computer. The `<dependencies>` section tells Maven to automatically download them from the internet. The `<plugins>` section (like `maven-surefire-plugin`) tells Maven *how* to run our TestNG tests and where to save the Allure test results (`target/allure-results`).

#### 📄 `.gitignore`
* **What it is:** A text file that tells Git which files to ignore.
* **Code Concept:** When we run tests, Java compiles code into `.class` files inside the `target/` folder. We don't want to upload these temporary, auto-generated files to GitHub. This file keeps our repository clean.

#### 📄 `github/workflows.yml`
* **What it is:** Our CI/CD (Continuous Integration / Continuous Deployment) pipeline.
* **Code Concept:** Whenever someone pushes code to the `main` branch, GitHub reads this file. It automatically creates a temporary Ubuntu Linux server, installs Java 11, runs `mvn clean test`, and uploads the Allure reports so the team can see the test results without running them locally.

---

### 2. Configuration Layer (`src/test/resources/`)
#### 📄 `config.properties`
* **What it is:** A centralized file to store environment variables (URLs, usernames, passwords).
* **Code Concept:** **Hardcoding is bad.** If we put the QA URL directly into our Java code, and suddenly we need to test the Sandbox (sb) environment, we'd have to change the Java code in 50 places. Here, we just change `target.env="qa"` to `target.env="sb"`, and the entire framework adapts instantly.

---

### 3. Utility Layer (`src/test/java/utils/`)
#### ☕️ `ConfigManager.java`
* **What it is:** A Java helper class that reads the `config.properties` file.
* **Code Concept (Static Block):** It uses a `static { ... }` block. In Java, a static block runs exactly **once** when the class is first loaded into memory. This means it reads the properties file once, saving time, and provides easy methods like `ConfigManager.getBaseUrl()` for the rest of the framework to use.

#### ☕️ `TokenManager.java`
* **What it is:** Automatically logs in to the Card91 API and gets the authentication token.
* **Code Concept (Caching/Singleton pattern):** APIs require a Bearer/Login token for security. If we have 100 test cases, logging in 100 times would make automation incredibly slow. This class stores the token in a `private static String access_token`. When a test asks for a token, it checks: *Do I already have it? If yes, return it. If no, hit the API to generate it.* It extracts the token specifically from the `LOGIN_TOKEN` Response Header.

---

### 4. Service Layer (`src/test/java/api/services/`)
#### ☕️ `UserService.java`
* **What it is:** The class that actually talks to the "Users" endpoints of the API.
* **Code Concept (RequestSpecification):** Notice the `getRequestSpec()` method. It acts as a template. It automatically grabs the Base URL and attaches the `LOGIN_TOKEN` from the `TokenManager`. When we write methods to hit specific endpoints (like `getUser()`), they just inherit this template. This keeps the code extremely DRY (Don't Repeat Yourself).

---

### 5. Test Layer (`src/test/java/api/test/`)
#### ☕️ `UserApiTest.java`
* **What it is:** This is where the actual testing happens!
* **Code Concept (TestNG & Allure Annotations):** * `@Epic` and `@Feature`: These are Allure annotations that categorize the test so the final HTML report looks highly organized.
  * `@BeforeClass`: Runs once before the tests start to initialize our `UserService`.
  * `@Test`: Tells TestNG that this specific method is a test case to execute.
  * `Assert.assertNotNull(token)`: This is the actual verification. If the token is null, TestNG marks the test as **FAILED**. If it has text, it marks it as **PASSED**.

#### ☕️ `AuthToken.java`
* **What it is:** Currently an empty class setup for future use. As the framework grows, tests specifically designed to test login failures (wrong password, expired token) will go here.

---

### 6. Auto-Generated Folders (What you see after running tests)
* **📁 `target/`**: This folder is created automatically by Maven. It holds the compiled `.class` files.
* **📁 `target/surefire-reports/`**: Contains raw XML and HTML test results generated by TestNG.
* **📁 `target/allure-results/`**: Contains raw JSON files generated by Allure. These files are later converted into the beautiful visual dashboard.

---

## 💻 How to Run the Framework Locally

### 1. Run the Tests
Open your terminal (in IntelliJ or Command Prompt), ensure you are in the root directory of the project, and type:
```bash
mvn clean test