# CRM Backend (Spring Boot)

This is the backend of a CRM (Customer Relationship Management) system developed using Spring Boot.  
It provides RESTful APIs for managing users, leads, customers, support tickets, and feedback.

## Tech Stack
- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- REST APIs

## Features
- User authentication and authorization
- Role-based access (Admin / Employee)
- Lead management APIs
- Customer management APIs
- Support ticket handling
- Feedback management
- Secure database integration

## Project Structure
- src/main/java – Controllers, Services, Repositories, Entities
- src/main/resources – Configuration files
- pom.xml – Maven dependencies

## Database
- MySQL
- JPA & Hibernate used for ORM
- Entity relationships mapped using annotations

## How to Run
1. Configure MySQL database in `application.properties`
2. Run the application:
   mvn spring-boot:run
3. Backend runs on:
   http://localhost:8080

## Note
This backend is integrated with a React.js frontend application.
