# Quiz Leaderboard System - Internship Assignment

This repository contains the solution for the Quiz Leaderboard System assignment. The application handles fetching quiz event logs across 10 API polls, deduplicating the entries based on `roundId` and `participant`, calculating the scores, generating a leaderboard, and submitting the result to the validator API.

Since the assignment implies a "JAVA Qualifier", a complete Java Maven project is provided. A Python equivalent is also included for convenience.

## Important Note Before Running
**Please edit the code to use your actual Registration Number (`regNo`) before executing it.**
- **Java:** Open `src/main/java/com/quiz/QuizLeaderboard.java` and change `private static final String REG_NO = "2024CS101";` to your registration number.
- **Python:** Open `quiz_leaderboard.py` and change `REG_NO = "2024CS101"` to your registration number.

---

## Option 1: Running the Java Solution

### Prerequisites
- Java 11 or higher
- Maven

### Build and Run
1. Navigate to the root directory where `pom.xml` is located.
2. Compile the code and download dependencies:
   ```bash
   mvn clean compile
   ```
3. Run the application:
   ```bash
   mvn exec:java -Dexec.mainClass="com.quiz.QuizLeaderboard"
   ```

---

## Option 2: Running the Python Solution

### Prerequisites
- Python 3.7+
- `requests` module

### Setup and Run
1. Install the required module:
   ```bash
   pip install requests
   ```
2. Run the application:
   ```bash
   python quiz_leaderboard.py
   ```

---

## Submission Steps
1. Push this entire folder (`QuizLeaderboard`) to a public GitHub repository.
2. Submit the URL of your repository in the Google Form mentioned in the assignment instructions.
