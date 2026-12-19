<div align="center">

# 🎪 Event Venue and Registration Management System

**One portal for venues, events, speakers, sessions and attendee registrations.**

![Angular](https://img.shields.io/badge/Frontend-Angular-DD0031?logo=angular&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Backend-Spring%20Boot-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/Database-MySQL-4479A1?logo=mysql&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Postman](https://img.shields.io/badge/Tested%20with-Postman-FF6C37?logo=postman&logoColor=white)

[Features](#-features) • [Tech Stack](#-tech-stack) • [Setup](#-getting-started) • [API](#-rest-api) • [Database](#-database-design) • [Testing](#-testing)

</div>

---

## 📖 About

Event organisers usually juggle several spreadsheets, calendars and inboxes. This project replaces them with a single **full stack web application** built for the *Java Full Stack Development (26AM3SDL1A)* course at **B. M. S. College of Engineering**.

The Angular front end calls Spring Boot REST APIs, which validate business rules and store data in MySQL through Spring Data JPA.

> ❌ Out of scope: ticket payment, QR scanning, email campaigns and security/login.

---

## ✨ Features

- 🏛️ **Venue master** with capacity and facilities
- 📅 **Event management** with lifecycle status (planned, ongoing, completed, cancelled)
- 🎤 **Speaker directory** with organisation and expertise
- 🗓️ **Session scheduling** with venue and speaker clash detection
- 📝 **Attendee registration** with capacity validation
- 🚫 **Cancelled registrations** are not counted towards active capacity
- 📆 **Date validation:** sessions must stay within the event dates
- 📊 **Dashboard** with upcoming events and registration totals
- 🔍 **Search and export** on the registration list

---

## 🧰 Tech Stack

| Layer | Technology |
|-------|------------|
| 🎨 Frontend | Angular, TypeScript, HTML5, CSS3, Bootstrap, Angular Router, HttpClient |
| ⚙️ Backend | Java, Spring Boot, Spring Web, Spring Data JPA (Hibernate), Bean Validation |
| 🗄️ Database | MySQL (InnoDB) |
| 🧪 Testing | Postman, browser developer tools, MySQL Workbench |
| 🔧 Build and VCS | Maven, npm, Git, GitHub |

---

## 🏗️ Architecture

```
Angular UI  ──HTTP/JSON──▶  Spring Boot REST API  ──JPA──▶  MySQL
(components,                (controller...
