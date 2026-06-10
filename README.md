# FirstClub Membership Program Backend

Welcome to the FirstClub Membership Program backend! This project is a Spring Boot application designed to handle subscription-based memberships, tiered benefits, and a seamless integration with the user's shopping journey.

This document will walk you through the architecture, the folder structure, and the core logic behind the project.

---

## 🛠 Technology Stack
- **Java 17**: The core programming language.
- **Spring Boot 3.2.x**: Framework for building the REST APIs, handling Dependency Injection, and running the web server.
- **Spring Data JPA & Hibernate**: For Object-Relational Mapping (ORM). It allows us to map Java classes directly to database tables.
- **H2 Database**: An in-memory database used for easy demonstration. No external database installation is required!
- **Lombok**: A library to automatically generate getters, setters, and constructors, keeping the code clean and readable.

---

## 📁 Folder Structure Explained

The codebase is highly modular, following standard Spring Boot directory conventions. Everything is contained within `src/main/java/com/firstclub/membership/`.

### 1. `entity/` (The Database Models)
Entities are the blueprints for our database tables.
- **`User.java`**: Represents a customer. It tracks their `totalOrders`, `monthlyOrderValue`, and `cohort` to determine what membership tier they qualify for.
- **`MembershipPlan.java`**: Represents the billing cycle (e.g., Monthly, Quarterly, Yearly) and base pricing.
- **`MembershipTier.java`**: Represents the level of membership (e.g., Silver, Gold, Platinum). It contains the *criteria* needed to unlock the tier (like minimum orders or spend).
- **`Benefit.java` & `TierBenefit.java`**: A flexible abstraction that allows us to map configurable perks (like "Free Delivery" or "10% Discount") to specific Tiers dynamically without changing the code.
- **`UserSubscription.java`**: The link between a User, their chosen Plan, and their active Tier. It tracks the start/end dates and status.

### 2. `repository/` (Database Access)
These interfaces extend `JpaRepository`. They handle all the SQL queries behind the scenes. Whenever we need to fetch a user or save a subscription, we call these repositories.
- `UserRepository`, `MembershipPlanRepository`, `MembershipTierRepository`, `UserSubscriptionRepository`.

### 3. `service/` (The Business Logic)
The Service layer contains the "brains" of the application. It acts as a bridge between the Controllers and the Database.
- **`PlanService.java`**: Simply fetches available plans and tiers to display to the user.
- **`TierEvaluationService.java`**: Acts as a **Rules Engine**. It evaluates a user's past shopping data and determines exactly which tier they deserve to be in.
- **`SubscriptionService.java`**: Handles the heavy lifting—subscribing users, upgrading/downgrading their tiers, cancelling memberships, and recording simulated orders.

### 4. `controller/` (The REST APIs)
Controllers are the entry points for the application. They listen for HTTP requests (like GET or POST) from a frontend or mobile app.
- **`PlanController.java`**: Endpoints to get lists of plans and tiers.
- **`SubscriptionController.java`**: Endpoints for users to subscribe, upgrade, cancel, or track their membership (`/api/subscriptions/...`).
- **`UserController.java`**: A demo endpoint that allows us to simulate a user placing orders, which automatically updates their metrics.

### 5. `dto/` (Data Transfer Objects)
DTOs are simple objects used to securely transfer data between the client and the server. They ensure we don't expose sensitive database entity fields directly to the API.
- e.g., `SubscribeRequest.java`, `SubscriptionResponse.java`.

### 6. `exception/` (Error Handling)
- **`GlobalExceptionHandler.java`**: Catches errors (like asking for a plan that doesn't exist) and returns clean, readable JSON error messages to the client instead of ugly stack traces.

### 7. `config/` (Configuration & Setup)
- **`DataInitializer.java`**: A script that runs automatically when the server starts. It seeds the in-memory database with a demo user, the Silver/Gold/Platinum tiers, benefits, and membership plans so the app is instantly ready to test.

---

## 🚀 Key Architectural Features

### 1. Data-Driven "Extensible" Tiers
Instead of hardcoding "If user has 5 orders -> give Gold Tier" directly in Java, the `MembershipTier` entity is data-driven. Tiers are defined in the database with specific `minOrders` and `minOrderValue` requirements. This allows admins to add a new "Diamond" tier or modify requirements purely through a database update without needing a new code deployment.

### 2. Configurable Benefits Abstraction
Benefits are mapped using the `TierBenefit` entity, which includes a `configValue`. This allows the system to reuse a base "Discount" benefit, but configure it as "5%" for Gold and "10%" for Platinum.

### 3. Concurrency & Thread Safety (Bonus)
In high-traffic e-commerce apps, users might place orders simultaneously, or try to upgrade their subscription from multiple devices at the exact same millisecond. 
To prevent **Race Conditions**, the project utilizes **JPA Optimistic Locking**:
- The `User` and `UserSubscription` entities have a special `@Version` field. 
- If two concurrent threads attempt to overwrite the same user's order stats, the database will safely process one and reject the other via an `OptimisticLockException`, perfectly preserving data integrity without slowing down the application with heavy pessimistic locks.

---

## 💻 How to Run and Test

### Prerequisites
- **Java 17** or higher installed.
- **Maven** (Optional, as the project includes a `mvnw` wrapper).
- An IDE like **IntelliJ IDEA**, **Eclipse**, or **VS Code**.

### Step 1: Running the Application

**Option A: Using an IDE (Recommended)**
1. Open the `firstclub` folder in your IDE.
2. Allow the IDE to sync and download all Maven dependencies.
3. Locate `src/main/java/com/firstclub/membership/MembershipApplication.java`.
4. Right-click the file and select **Run 'MembershipApplication.main()'**.
5. The server will start on `http://localhost:8080`.

**Option B: Using Command Line (Maven Wrapper)**
1. Open a terminal or PowerShell in the `firstclub` directory.
2. Run the Spring Boot application using the wrapper:
   - On Windows: `.\mvnw spring-boot:run`
   - On Mac/Linux: `./mvnw spring-boot:run`

### Step 2: Testing the Scenarios

We have provided a fully automated PowerShell script to demonstrate the entire user journey (Subscribing -> Failing to Upgrade -> Meeting Criteria -> Successfully Upgrading -> Cancelling).

**Automated Testing (PowerShell):**
1. Keep the Spring Boot server running in your IDE or first terminal.
2. Open a **new** PowerShell window.
3. Navigate to the project directory and execute the test script:
   ```powershell
   cd "C:\Users\RANJAN KUMAR\OneDrive\Desktop\firstclub"
   .\test-scenarios.ps1
   ```

**Manual Testing (cURL):**
If you prefer to test manually, you can run these commands in your terminal:

*1. View available tiers:*
```bash
curl -X GET http://localhost:8080/api/plans/tiers
```

*2. Subscribe a Demo User (ID: 1) to Silver Tier (ID: 1):*
```bash
curl -X POST http://localhost:8080/api/subscriptions/subscribe \
  -H "X-User-Id: 1" -H "Content-Type: application/json" \
  -d '{"planId": 1, "tierId": 1}'
```

*3. Try to Upgrade to Gold (ID: 2) (Will Fail initially):*
```bash
curl -X POST http://localhost:8080/api/subscriptions/upgrade \
  -H "X-User-Id: 1" -H "Content-Type: application/json" \
  -d '{"tierId": 2}'
```

*4. Simulate placing a $150 order to unlock Gold:*
```bash
curl -X POST http://localhost:8080/api/users/1/orders \
  -H "Content-Type: application/json" \
  -d '{"orderValue": 150.0}'
```
*(Run this 5 times to meet the Gold Tier criteria: 5 orders & $500 total value)*

*5. Upgrade to Gold (Will now Succeed!):*
```bash
curl -X POST http://localhost:8080/api/subscriptions/upgrade \
  -H "X-User-Id: 1" -H "Content-Type: application/json" \
  -d '{"tierId": 2}'
```
