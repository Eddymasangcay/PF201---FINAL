# United Transportations System

<div align="center">
  
[![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com)
[![NetBeans](https://img.shields.io/badge/NetBeans-1B6AC6?style=for-the-badge&logo=apachenetbeanside&logoColor=white)](https://netbeans.apache.org)
[![SQLite](https://img.shields.io/badge/SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org)
[![JDBC](https://img.shields.io/badge/JDBC-007396?style=for-the-badge&logo=databricks&logoColor=white)](https://docs.oracle.com/javase/8/docs/technotes/guides/jdbc/)

</div>

---

## 📌 Overview

**United Transportations System** is a console-based academic project developed for **PF201** to manage day-to-day transportation booking operations through a role-based menu system.  
The application is designed to give administrators, staff, and clients a structured way to handle accounts, scheduled rides, seat capacity, payments, and receipts from a single local database.
For clients, the system provides a straightforward way to browse available transportation, reserve a seat, view booking history, and generate receipts.  
For staff and administrators, it provides tools to add and schedule transportation, approve new accounts, monitor bookings, update payment status, and archive completed or unused records.
The project stores all records locally using **SQLite** and is built as a **NetBeans** Java application.  
Overall, United Transportations System serves as a practical foundation for understanding CRUD operations, role-based access, and relational data handling in a transportation booking workflow.

---

## ✨ Features

- 👤 User registration with Admin, Staff, and Client roles  
- ✅ Account approval before login  
- 🚌 Transportation listing with capacity, price, and schedule  
- 📅 Client booking with seat availability checks  
- 💳 Payment status tracking (Pending, Paid, Refunded)  
- 🧾 Automatic receipt generation after booking  
- 🛠️ Admin and staff dashboards for fleet, users, and bookings  
- 🗄️ Archive, restore, and permanently delete transportation records
  
---

## 🧰 Tech Stack
- **Language:** Java 8  
- **IDE:** Apache NetBeans  
- **Database:** SQLite (`services.db`)  
- **Connectivity:** JDBC (`sqlite-jdbc-3.30.1`)  
- **Interface:** Console / command-line menus
  
---

## 🗂️ Entity-Relationship Diagram (ERD)

<div align="center">
### Database Structure Overview  
Design and relationship mapping for the **United Transportations System**
</div>

```mermaid
erDiagram
    tbl_user ||--o{ tbl_booking : makes
    tbl_user ||--o{ tbl_transportation : owns
    tbl_transportation ||--o{ tbl_booking : includes
    tbl_booking ||--o| tbl_receipt : generates
    tbl_user {
        INTEGER u_id PK
        TEXT u_name
        TEXT u_email
        TEXT u_type
        TEXT u_status
        TEXT u_pass
    }
    
    tbl_transportation {
        INTEGER t_id PK
        TEXT t_name
        TEXT t_desc
        INTEGER capacity
        REAL price
        INTEGER staff_owner_id FK
        TEXT schedule_date
        TEXT t_status
        INTEGER archived
    }
    tbl_booking {
        INTEGER b_id PK
        INTEGER u_id FK
        INTEGER t_id FK
        TEXT booking_date
        TEXT status
        TEXT payment_status
    }
    tbl_receipt {
        INTEGER r_id PK
        INTEGER b_id FK
        INTEGER u_id FK
        TEXT u_name
        INTEGER t_id FK
        TEXT t_name
        REAL price
        TEXT booking_date
    }
```

**Roles and status values**
- **User types:** `Admin`, `Staff`, `Client`  
- **Account status:** `Pending`, `Approved`  
- **Transportation status:** `Scheduled`, `Completed`, `Expired`  
- **Payment status:** `Pending`, `Paid`, `Refunded`
  
---

## 🧪 How to Run Locally
### 1) Clone the repository
    git clone https://github.com/Eddymasangcay/PF201---FINAL.git
    cd PF201---FINAL
### 2) Install Java
This project targets **Java 8**. Confirm that Java is installed:
    java -version
### 3) Open the project in NetBeans
1. Open **Apache NetBeans**  
2. Go to **File → Open Project**  
3. Select the `PF201---FINAL` folder  
4. Wait for the project (`UnitedTransportations`) to load  
The SQLite JDBC driver is already included in `src/Config/`.
### 4) Run the application
In NetBeans, run the main class:
- **Main class:** `Main.Main`  
- Shortcut: press **F6**
The database file `services.db` is created or updated automatically in the project root when the program starts.
### 5) Optional: run the built JAR
From the project root (so `services.db` can be found):
    java -jar dist/UnitedTransportations.jar
### 6) First-time use
1. Choose **Register** from the main menu  
2. Create an **Admin** account first  
3. Have an approved Admin account approve new users  
4. Log in and use the role dashboard (Admin, Staff, or Client)  
---
## 👨‍💻 Developers
<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="https://github.githubassets.com/images/modules/logos_page/GitHub-Mark.png" width="90" height="90" />
      <br />
      <strong>Eduardo D. Masangcay (Me)</strong>
      <br />
      <em>Developer</em>
    </td>
  </tr>
