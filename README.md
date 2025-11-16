# Mini CRM – Spring Boot, JavaFX & PostgresSQL

A small CRM application built with:

- **Spring Boot** (REST API backend)
- **JavaFX** (desktop client)
- **PostgresSQL** running locally in **Docker**
- **Maven** (build tool)
- Authentication with **user registration & HTTP Basic login**

The app manages **users**, **leads**, **customers**, **activities**, and **lead analytics**.

---

## Features

### Core

- User accounts & authentication  
  - Register new users via `POST /api/auth/register` (public endpoint)  
  - Login using HTTP Basic authentication with username and password  
  - Access protected API endpoints as an authenticated user  

- Leads  
  - Create, list, view and delete leads  
  - Change lead status (`NEW`, `CONTACTED`, `QUALIFIED`, `WON`, `LOST`)  
  - Convert a lead into a customer  

- Customers  
  - Basic customer CRUD (create, read, update, delete)

- Activities  
  - Log activities such as `CALL`, `EMAIL`, `MEETING`, `NOTE`  
  - Attach activities to leads or customers  

- Lead Analytics  
  - Simple endpoint that returns number of leads per status  

- JavaFX Desktop Client  
  - UI for interacting with the backend (list leads/customers, etc.)

---

## Tech Stack

- **Backend**: Spring Boot (Java, Maven)  
- **UI**: JavaFX desktop application  
- **Database**: PostgresSQL (via Docker)  
- **Build tool**: Maven  
- **Auth**: User registration endpoint plus HTTP Basic authentication backed by Spring Security and BCrypt password hashing  

---

## How to Run

1. From the **project root**, run:
    docker compose up -d
2. From the **backend**, run:
    mvn spring-boot:run
3. From the **desktop**, run:
    mvn clean javafx:run
