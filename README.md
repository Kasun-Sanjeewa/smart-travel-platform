# Smart Travel Booking Platform

The Smart Travel Booking Platform is a distributed backend system composed of 6 Microservices. It facilitates a complete travel booking workflow including user validation, flight/hotel availability checks, payment processing, and notification delivery.

The system utilizes the Orchestrator Pattern, where the Booking Service coordinates interactions between all other services to fulfill a user request.

---

### 🛠 Tech Stack

- Language: Java 17


- Framework: Spring Boot


- Database: MySQL (XAMPP)


- Communication:

  - Spring Cloud OpenFeign (Declarative REST Client)

  - Spring WebFlux WebClient (Reactive REST Client)


- Build Tool: Maven

---

### 🔄 The Booking Workflow (Step by Step)

**When a user sends a POST request to http://localhost:8080/bookings:**

1. Validation: The Booking Service calls the User Service (via WebClient) to ensure the userId exists.


2. Availability Check:
   - Calls Flight Service (via Feign) to check if the flight exists and is available.
   - Calls Hotel Service (via Feign) to check if the hotel exists and is available.


3. Cost Calculation: Combines flight price + hotel price per night.


4. Pending State: Saves the booking in booking_db with status PENDING.


5. Payment: Calls Payment Service (via WebClient) to process the transaction.
   - If **success**: Proceed.
   - If **failure**: Mark booking as FAILED and stop.
   

6. Confirmation: Updates booking status to CONFIRMED.


7. Notification: Asynchronously triggers Notification Service (via WebClient) to alert the user.

---

### ⚙️ Setup & Running

**1. Clone the project from `https://github.com/Kasun-Sanjeewa/smart-travel-platform.git`**

**2. Database Configuration**
   - Ensure XAMPP MySQL is running

**3. Running the Services**
- This project contains 6 independent Spring Boot applications. You must run them in the following order to ensure dependencies are ready (though independent running is also fine)

        User Service (8081)

        Flight Service (8082)

        Hotel Service (8083)

        Payment Service (8084)

        Notification Service (8085)

        Booking Service (8080) (Run this last)


**4. Testing with Postman**

Endpoint: POST http://localhost:8080/bookings

Body:

        {
        "userId": 1,
        "flightId": 1,
        "hotelId": 1,
        "travelDate": "2026-02-10"
        }
