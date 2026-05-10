# Expense Management System

A full-stack web application to track personal or team expenses — built with **Java Servlets**, **JDBC**, **MySQL**, and plain **HTML/CSS/JSP**. No Spring, no Hibernate, no magic.

---

## What It Does

| Feature | Detail |
|---|---|
| **Add expense** | Title, amount, category, date, optional description |
| **Edit expense** | Pre-filled form, save changes back to DB |
| **Delete expense** | Confirm dialog → hard delete |
| **List & filter** | Filter by category, keyword (title/description), date range |
| **Summary cards** | Total spend + count of current filtered results |
| **Flash messages** | Success/warning feedback after every mutation |

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Web tier | Jakarta Servlets 6 (annotation-based) |
| View layer | JSP + JSTL 3 |
| Data access | Raw JDBC (no ORM) |
| Database | MySQL 8 |
| Build | Maven 3 |
| Server | Apache Tomcat 10+ |
| Frontend | Vanilla HTML/CSS (no frameworks) |

---

## Project Structure

```
expense-management/
├── pom.xml                          # Maven build config
├── sql/
│   └── schema.sql                   # DB schema + seed data
└── src/main/
    ├── java/com/expense/
    │   ├── model/
    │   │   ├── Expense.java          # POJO → expenses table
    │   │   └── Category.java         # POJO → categories table
    │   ├── dao/
    │   │   ├── ExpenseDAO.java        # All CRUD + filter + summary queries
    │   │   └── CategoryDAO.java       # Read categories for dropdowns
    │   ├── servlet/
    │   │   └── ExpenseServlet.java    # Front-controller, all HTTP routing
    │   └── util/
    │       └── DBConnection.java      # JDBC connection factory
    └── webapp/
        ├── index.jsp                  # Redirects to /expenses
        ├── css/
        │   └── style.css              # All styles (dark, monospace aesthetic)
        └── WEB-INF/
            ├── web.xml                # Servlet deployment descriptor
            ├── list.jsp               # Expense list view
            └── form.jsp               # Add/Edit shared form
```

---

## Prerequisites

Before you run anything, make sure you have:

- **Java 17+** — `java -version`
- **Maven 3.8+** — `mvn -version`
- **MySQL 8+** running locally — `mysql --version`
- A MySQL user with CREATE/INSERT/UPDATE/DELETE permissions

---

## Setup — Step by Step

### 1. Clone / download the project

```bash
cd /your/projects/folder
# project folder is already here
```

### 2. Create the database

```bash
mysql -u root -p < sql/schema.sql
```

This creates:
- Database `expense_db`
- Tables: `categories`, `expenses`
- 10 seed categories
- 5 sample expenses

### 3. Configure DB credentials

**Option A — Edit the default values** in `DBConnection.java`:

```java
private static final String URL  = "jdbc:mysql://localhost:3306/expense_db?...";
private static final String USER = "root";
private static final String PASS = "your_password_here";
```

**Option B — Pass as system properties** (no recompile needed):

```bash
mvn tomcat10:run \
  -Ddb.user=root \
  -Ddb.password=your_password
```

### 4. Build and run

```bash
mvn clean package tomcat10:run
```

The app starts at: **http://localhost:8080/expense**

---

## Alternative: Deploy to standalone Tomcat

```bash
# Build WAR
mvn clean package

# Copy to Tomcat
cp target/expense-management.war $CATALINA_HOME/webapps/

# Start Tomcat
$CATALINA_HOME/bin/startup.sh
```

Access at: http://localhost:8080/expense-management

---

## URL Reference

All routes go through `/expenses`:

| Method | URL | Action |
|---|---|---|
| GET | `/expenses` | List all expenses |
| GET | `/expenses?action=new` | Show add form |
| POST | `/expenses` (action=create) | Insert expense |
| GET | `/expenses?action=edit&id=N` | Show edit form |
| POST | `/expenses` (action=update) | Update expense |
| POST | `/expenses` (action=delete) | Delete expense |

**Filter params** (all optional, append to GET /expenses):
- `keyword` — substring search in title + description
- `categoryId` — exact category match
- `fromDate` — ISO date string (YYYY-MM-DD)
- `toDate` — ISO date string (YYYY-MM-DD)

---

## Database Schema

```sql
categories
  id          INT PK AUTO_INCREMENT
  name        VARCHAR(100) UNIQUE NOT NULL
  created_at  TIMESTAMP

expenses
  id           INT PK AUTO_INCREMENT
  title        VARCHAR(255) NOT NULL
  amount       DECIMAL(10,2) NOT NULL  CHECK > 0
  category_id  INT FK → categories.id
  expense_date DATE NOT NULL
  description  TEXT
  created_at   TIMESTAMP
  updated_at   TIMESTAMP (auto-updated)
```

---

## Common Issues

**`ClassNotFoundException: com.mysql.cj.jdbc.Driver`**
The MySQL JAR isn't on the classpath. Maven should pull it automatically. If you're deploying a WAR manually, make sure `mysql-connector-j-*.jar` is in `WEB-INF/lib/`.

**`Access denied for user 'root'@'localhost'`**
Wrong password or user doesn't have access to `expense_db`. Run:
```sql
GRANT ALL PRIVILEGES ON expense_db.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
```

**`Table 'expense_db.expenses' doesn't exist`**
You skipped step 2. Run `schema.sql` against MySQL first.

**Port 8080 already in use**
Change the port in `pom.xml` or kill the process using port 8080.

---

## Design Decisions (and tradeoffs)

**Why no Spring/Hibernate?**
The explicit goal was raw JDBC + Servlets. This gives you direct visibility into exactly what SQL runs, where connections are opened, and how HTTP is routed — no hidden framework magic.

**Why no connection pool?**
To keep dependencies at zero. Every DAO method opens and closes a connection via try-with-resources. For production traffic this doesn't scale — swap `DBConnection.getConnection()` for a `DataSource` from JNDI or HikariCP.

**Why a single front-controller servlet?**
Simpler than one servlet per action. The `?action=` dispatch pattern mirrors what frameworks do internally, and lets you see the full request lifecycle clearly.

**Why dark theme?**
Because light-mode data tables at high density are harder to scan. This is a data tool, not a marketing page.
