# Card Management & Transaction API

## Project Overview

This project is a Spring Boot REST API developed as part of an internship task. It manages cardholder information, processes card transactions, and detects suspicious transaction behavior using simple fraud detection rules.

---

## Architecture Diagram
```
Client (Postman / Browser)
        |
        v
Controller Layer (Handles API Requests)
        |
        v
Service Layer (Business Logic, Fraud Detection)
        |
        v
Repository Layer (Database Operations)
        |
        v
PostgreSQL Database (Card & Transaction Data)
```

---

## 🚀 Features

-   **CRUD Operations**: Create, read, update, and delete card details.
-   **Advanced Search**: Search for cards by name, email, city, or country.
-   **Transaction Processing**: Process card transactions using an external dummy API.
-   **Fraud Detection**: Implements rules to identify and decline suspicious transactions.
-   **Logging**: Uses Spring AOP to log API calls and execution times for monitoring.
-   **Database Integration**: Integrated with a PostgreSQL database.

---

## 🕵️‍♂️ Fraud Detection Logic

The system flags transactions as suspicious based on the following rule:
-   If the same card is used for a transaction with the **same amount 5 times within 10 minutes**.
-   The **6th transaction and all subsequent ones** are automatically **DECLINED**.
-   Declined transactions are marked as "Suspicious Activity" in the database.

---

## 🛠️ Technologies Used

-   **Java 17**
-   **Spring Boot**
-   **Spring Data JPA**
-   **PostgreSQL**
-   **Maven**
-   **Spring AOP** for logging
-   **Postman** for API testing

---

## 📋 Prerequisites

Before you begin, ensure you have the following installed:
-   **JDK 17** or newer
-   **Maven**
-   **PostgreSQL Server**

---

## ⚙️ Project Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd tessient-main
```

### 2. Local PostgreSQL Configuration
1.  Ensure your local PostgreSQL server is running.
2.  Create a new database named `carddb`.
3.  Update the `src/main/resources/application.properties` file with your specific database credentials. **Note**: The values below are examples and should be changed to match your local setup.
    ```properties
    spring.datasource.url=jdbc:postgresql://localhost:5432/carddb
    spring.datasource.username=postgres
    spring.datasource.password=your_password
    spring.jpa.hibernate.ddl-auto=update
    ```

### 3. Run the Application
```bash
./mvnw spring-boot:run
```
The application will be available at `http://localhost:8080`.

---

## 🧪 Testing the Application

### Running Automated Tests
This project includes a suite of automated tests. To run them, use the following Maven command:
```bash
./mvnw test
```

### Manually Testing the Fraud Logic
You can test the fraud detection logic manually using an API client like **Postman** or **cURL**.

**Step 1: Create a Card**
Send a `POST` request to `http://localhost:8080/api/cards` with the following body:
```json
{
    "name": "John Doe",
    "city": "New York",
    "pin": "10001",
    "country": "USA",
    "phoneNumber": "1234567890",
    "email": "john.doe@example.com"
}
```
The API will respond with the created card, including its `id`. Note this `id` for the next step.

**Step 2: Simulate a Transaction**
Now, send a `POST` request to `http://localhost:8080/api/cards/transaction`. Use the card `id` from the previous step.
```json
{
    "id": 1,
    "amount": 150.00
}
```

**Step 3: Trigger Fraud Detection**
1.  Send the **exact same request** from Step 2 (same `id` and `amount`) **5 times** in quick succession (all within a 10-minute window). Each of these should return a "SUCCESS" message.
2.  Send the request a **6th time**.
3.  **Expected Response**: You should now receive a message indicating the transaction was declined.
    ```json
    {
        "message": "DECLINED due to suspicious activity"
    }
    ```
This confirms the fraud detection logic is working correctly.

---

## 📡 API Endpoints

### Card APIs
| HTTP Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/cards` | Create a new card. |
| `GET` | `/api/cards` | Retrieve a list of all cards. |
| `GET` | `/api/cards/{id}` | Get a single card by its ID. |
| `PUT` | `/api/cards/{id}` | Update a card's details completely. |
| `PATCH` | `/api/cards/{id}` | Partially update a card's details. |
| `DELETE` | `/api/cards/{id}` | Delete a card by its ID. |
| `GET` | `/api/cards/search` | Search for cards based on criteria. |

### Transaction APIs
| HTTP Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/cards/transaction` | Process a new transaction. |
| `GET` | `/api/cards/transaction` | View all past transactions. |

---

## 📝 Logging & Monitoring

-   **Spring AOP** is configured to log a message every time an API endpoint is called.
-   The execution time for each API call is also logged, which is useful for performance monitoring and debugging.

---

## 🎓 Learning Outcome

This project provided hands-on experience with:
-   Building RESTful APIs with Spring Boot.
-   Implementing a layered architecture (Controller, Service, Repository).
-   Integrating a relational database (PostgreSQL) with Spring Data JPA.
-   Designing and implementing business logic for fraud detection.
-   Integrating with external APIs.
-   Applying Aspect-Oriented Programming (AOP) for cross-cutting concerns like logging.

---

## 🏁 Conclusion

This project serves as a practical demonstration of a well-structured backend application. It incorporates real-world concepts like transaction processing, fraud detection, and database persistence, making it an excellent portfolio piece for an internship-level backend developer.
