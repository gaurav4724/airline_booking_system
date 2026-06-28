# ✈ AirBooker Pro — Desktop Application
## Java Swing + MySQL + JDBC

A fully-featured **desktop airline booking system** converted from the original web application.
Identical functionality — Login, Register, Search Flights, Seat Selection, Booking, My Bookings, Cancel Booking, Admin Panel.

---

## 📋 Requirements

| Tool       | Version     |
|------------|-------------|
| Java JDK   | 11 or above |
| MySQL      | 5.7 or above|
| MySQL JDBC | 8.0.33      |

---

## ⚙️ Setup Steps

### Step 1 — Set Up MySQL Database

1. Open MySQL Workbench or terminal
2. Run the SQL script:
   ```sql
   source sql/airbooker_pro.sql
   ```
3. Verify tables were created in `airbooker_pro` database

### Step 2 — Download MySQL JDBC Driver

1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Download `mysql-connector-j-8.0.33.jar`
3. Place it inside the `lib/` folder:
   ```
   AirBookerDesktop/
   └── lib/
       └── mysql-connector-j-8.0.33.jar   ← here
   ```

### Step 3 — Configure DB Password (if needed)

Edit `src/com/airbooker/util/DBConnection.java`:
```java
private static final String PASSWORD = ""; // ← Put your MySQL password here
```

### Step 4 — Compile & Run

**Linux / macOS:**
```bash
chmod +x compile.sh run.sh
./compile.sh
./run.sh
```

**Windows:**
```bat
compile.bat
run.bat
```

---

## 🔑 Default Login Credentials

| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | admin    | admin123  |
| User  | Register via the app |

---

## 🖥️ Features

### User Features
- ✅ **Register / Login** — Secure SHA-256 password hashing
- ✅ **Search Flights** — By source, destination, and date
- ✅ **View All Flights** — Sortable table with prices and seat availability
- ✅ **Visual Seat Map** — Click to select available seats (Economy/Business)
- ✅ **Book Tickets** — Multi-seat booking with passenger details and payment method
- ✅ **My Bookings** — View all past and current bookings with status
- ✅ **Cancel Booking** — Cancel confirmed bookings (seats released back)

### Admin Features
- ✅ **Dashboard** — Today's bookings, today's revenue, total revenue, total users
- ✅ **All Bookings** — View every booking in the system
- ✅ **Manage Flights** — View and delete flights
- ✅ **Add Flight** — Add new flights with full details

---

## 📁 Project Structure

```
AirBookerDesktop/
├── src/
│   └── com/airbooker/
│       ├── Main.java                    ← Entry point
│       ├── model/
│       │   ├── User.java
│       │   ├── Flight.java
│       │   ├── Booking.java
│       │   └── Seat.java
│       ├── dao/
│       │   ├── UserDAO.java
│       │   ├── FlightDAO.java
│       │   ├── BookingDAO.java
│       │   └── SeatDAO.java
│       ├── util/
│       │   ├── DBConnection.java
│       │   ├── PasswordUtil.java
│       │   └── UITheme.java             ← All colors/fonts/styling
│       └── ui/
│           ├── LoginFrame.java
│           ├── RegisterFrame.java
│           ├── MainFrame.java
│           ├── FlightSearchPanel.java
│           ├── SeatSelectionDialog.java
│           ├── MyBookingsPanel.java
│           └── admin/
│               └── AdminDashboard.java
├── sql/
│   ├── airbooker_pro.sql
│   └── insert_seats_fix.sql
├── lib/                                 ← Put MySQL JDBC jar here
├── compile.sh / compile.bat
├── run.sh / run.bat
└── README.md
```

---

## 🏗️ Architecture

- **Swing GUI** — All screens built with Java Swing
- **JDBC** — Direct MySQL queries via DAO pattern
- **Model-DAO-UI** — Clean separation of data, logic, and presentation
- **SwingWorker** — All DB calls run on background threads (no UI freeze)
- **SHA-256** — Passwords hashed before storing
- **Transactions** — Booking uses DB transactions to prevent double-booking

---

*© 2026 AirBooker Pro Desktop*
