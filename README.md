# Meritly – Quiz Portal

Meritly is a web-based quiz and examination platform that simplifies online assessments. It allows educators to create and manage quizzes, maintain question banks, and generate question papers, while students can log in, access available quizzes, and participate in online assessments.

## Features

### Educator Features
- Create and publish quizzes under different categories.
- Manage quizzes and question banks.
- Generate and download question papers using ready-made templates.

### Student Features
- Register and log in securely.
- Access quizzes through a personalized dashboard.
- Participate in online assessments.
- Each quiz can be attempted only once.

## Tech Stack

- **Frontend:** Angular 17, Angular Material
- **Backend:** Spring Boot
- **Database:** MySQL
- **Authentication:** JWT

## Installation and Setup

### Prerequisites
- Java Development Kit (JDK)
- Node.js and npm
- Angular CLI
- MySQL

### 1. Clone the Repository

```bash
git clone https://github.com/sarthakmahe/Meritly-Quiz-Portal.git
cd Meritly-Quiz-Portal
```

### 2. Backend Setup

Navigate to the Backend directory:

```bash
cd Backend
```

Configure your MySQL database in:

`src/main/resources/application.properties`

Create the required database in MySQL:

```sql
CREATE DATABASE Meritly;
```

Build and run the Spring Boot application:

```bash
./mvnw clean install
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` if needed.

### 3. Frontend Setup

Open another terminal and navigate to the Frontend directory:

```bash
cd Frontend
```

Install dependencies:

```bash
npm install
```

Start the Angular development server:

```bash
ng serve
```

Open your browser at:

`http://localhost:4200`

## Admin Account Setup

An administrator (Educator) account must be created manually before accessing educator features.

You can create an admin account by:
1. Inserting the administrator details into the MySQL database with the appropriate role and encoded password.
2. Implementing administrator account creation using Spring Boot's `CommandLineRunner` and `PasswordEncoder`.

Make sure the account is assigned the appropriate ADMIN role.

## Build

### Backend

```bash
./mvnw clean install
```

### Frontend

```bash
ng build
```

## Contributing

Contributions are welcome!

Feel free to open an issue or submit a pull request to suggest improvements or report bugs.
