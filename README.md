# SHG Information Finder

A Mobile-Based Self Help Group (SHG) Information Management and Search Application

SHG Information Finder is an Android application developed to make searching and accessing Self Help Group (SHG) information easier, faster, and more convenient.

The application uses a cloud-hosted Spring Boot backend, a MySQL database, and Google Sheets integration to synchronize SHG records. Users can securely log in and search SHG information using an Account Number or SHG Name from their mobile phones.

---

🚀 Project Overview

The main objective of this project is to provide a simple and centralized platform for finding SHG-related information without manually searching large spreadsheets.

The application retrieves information from a cloud-hosted database that is periodically synchronized with Google Sheets.

It is designed to be accessible from Android devices through the internet.

✨ Key Features

- User Authentication: Secure login system with JWT-based authentication.
- Multiple User Support: Supports multiple user accounts.
- SHG Search: Search records using Account Number or SHG Name.
- Cloud Database: Stores SHG records in a MySQL database.
- Google Sheets Integration: Automatically synchronizes records from Google Sheets.
- Automatic Synchronization: Scheduled synchronization every 15 minutes.
- Record Management: Synchronization handles inserted, updated, and deleted records.
- Internet Accessibility: Access the application from different locations using a cloud-hosted backend.
- REST API Integration: Android application communicates with the backend through REST APIs.

🛠️ Technologies Used

1. Android Application (Frontend)

Technology| Purpose
Java| Main programming language for Android development
XML| Designing application layouts and user interfaces
Android Studio| Android development environment
Android SDK| Building and running the Android application
HTTP/HTTPS| Communication with the backend API
JSON| Sending and receiving API data
SharedPreferences| Storing the login session and authentication information

2. Backend Development

Technology| Purpose
Java| Backend programming language
Spring Boot| Developing the backend application
Spring Web| Creating RESTful APIs
Spring Data JPA| Database operations and ORM
Spring Security| Securing application endpoints
JWT (JSON Web Token)| User authentication and authorization
Maven| Backend dependency management and build automation

3. Database Management

MySQL

MySQL is used as the relational database to store SHG information and application user accounts.

Main database tables:

- "shg_members" – Stores SHG-related information.
- "app_users" – Stores application user details and password hashes.

4. Google Sheets Integration

Google Sheets API

Google Sheets is used as the source of SHG information.

The backend integrates with Google Sheets using Google Service Account authentication.

Synchronization includes:

- Reading records from Google Sheets.
- Inserting new records into MySQL.
- Updating existing records.
- Removing records that have been deleted from the source sheet.

5. Cloud Hosting and Deployment

Platform / Tool| Purpose
Railway| Cloud hosting for the Spring Boot backend and MySQL database
GitHub| Source code management and version control
Git| Tracking and managing project changes
HTTPS| Secure communication between the Android application and backend

🏗️ System Architecture

The application follows a client-server architecture.

       ANDROID MOBILE APPLICATION
       (Java + XML)
                |
                | HTTPS / REST API
                |
                ▼
       SPRING BOOT BACKEND
       (Railway Cloud)
                |
          ┌─────┴─────┐
          |           |
          ▼           ▼
      MySQL       JWT Security
      Database    Authentication
          |
          ▲
          |
    Google Sheets API
          |
          |
    GOOGLE SHEETS
    (SHG Data Source)

How the Application Works

1. The user opens the Android application.
2. The user logs in using their registered credentials.
3. The application sends login details to the Spring Boot backend.
4. The backend validates the credentials and returns a JWT access token.
5. The application stores the authentication information locally.
6. The user searches using an Account Number or SHG Name.
7. The backend verifies the access token and searches the MySQL database.
8. The matching information is returned to the Android application.
9. The backend periodically synchronizes the database with Google Sheets.

🔄 Automatic Data Synchronization

The application uses a scheduled synchronization service in Spring Boot.

Synchronization interval: Every 15 minutes.

The synchronization process checks Google Sheets and updates the MySQL database accordingly.

Operation| Description
Insert| Adds newly available SHG records
Update| Updates existing SHG information
Delete| Removes records deleted from the source sheet
Skip| Skips records that cannot be processed

🔐 Security Features

- JWT-based authentication.
- Protected REST API endpoints.
- Password hashes stored in the database instead of plain-text passwords.
- Authenticated requests using Bearer tokens.
- Google Service Account credentials managed through environment variables in cloud deployment.
- HTTPS communication between the Android application and the hosted backend.

☁️ Deployment

The backend application and MySQL database are hosted on Railway.

Backend API Base URL:

"https://shg-project-production.up.railway.app"

The Android application communicates with this hosted backend, allowing users to access the system over the internet without requiring a local computer or local server.

📂 Project Modules

The project consists of two main parts:

Android Application

- Login screen
- Authentication handling
- SHG search dashboard
- Account Number search
- SHG Name search
- Search result display

Spring Boot Backend

- Authentication and authorization
- SHG search REST APIs
- MySQL database integration
- Google Sheets integration
- Scheduled synchronization
- User account management

🎯 Project Objectives

- Simplify access to SHG-related information.
- Reduce manual searching in large spreadsheets.
- Provide faster access to SHG records.
- Maintain updated information through automatic synchronization.
- Provide secure access through user authentication.
- Make the information accessible through Android mobile devices.

🔮 Future Enhancements

- Advanced search and filtering.
- Export search results to PDF or Excel.
- Improved dashboard and analytics.
- User role and permission management.
- Search history.
- Additional reporting features.

👨‍💻 Development Information

Project Name: SHG Information Finder
Project Type: Android Mobile Application with Cloud Backend
Frontend: Java and XML
Backend: Java and Spring Boot
Database: MySQL
Data Source: Google Sheets API
Authentication: Spring Security and JWT
Cloud Platform: Railway
Version Control: Git and GitHub

---

📜 License

This project is developed for SHG information management and search purposes.

Add an appropriate open-source license if you intend to permit public reuse or modification.

---

SHG Information Finder – Making SHG Information Accessible, Faster and Easier.
