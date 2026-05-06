
# 📚 BookVerse – Full Stack Online Bookstore

A complete full-stack online bookstore built with **Spring Boot** (Java) + **MySQL** backend and **HTML/CSS/JavaScript** frontend.

---

## 🗂️ Project Structure

```
Online book Store/
├── backend/                        ← Spring Boot application
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/bookstore/
│       │   ├── BookstoreApplication.java
│       │   ├── config/             ← Security, JWT, CORS
│       │   ├── controller/         ← REST controllers
│       │   ├── model/              ← POJOs
│       │   ├── repository/         ← JDBC DAOs
│       │   └── service/            ← Business logic
│       └── resources/
│           ├── application.properties
│           ├── schema.sql          ← DB schema (auto-runs)
│           └── data.sql            ← Seed books + admin user
│
└── frontend/                       ← Static HTML/CSS/JS
    ├── index.html                  ← Homepage
    ├── book-details.html           ← Book detail + reviews
    ├── cart.html                   ← Shopping cart
    ├── checkout.html               ← Checkout + confirmation
    ├── login.html                  ← Login
    ├── signup.html                 ← Sign up
    ├── css/style.css               ← All styles
    └── js/
        ├── api.js                  ← Shared API utils, auth, toast
        ├── main.js                 ← Homepage logic
        ├── book-details.js         ← Book detail + reviews
        ├── cart.js                 ← Cart logic
        ├── checkout.js             ← Checkout logic
        └── auth.js                 ← Login/Signup logic
```

---

## ⚙️ Prerequisites

| Tool | Version | Download |
|------|---------|----------|
| Java JDK | 17+ | https://adoptium.net |
| Apache Maven | 3.8+ | https://maven.apache.org |
| MySQL | 8.0+ | https://dev.mysql.com/downloads/ |
| A browser | Any modern | – |

---

## 🗄️ Step 1 – Set Up MySQL Database

Open **MySQL Workbench** and run the following (or Spring Boot will do it automatically):

```sql
CREATE DATABASE IF NOT EXISTS online_bookstore
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

> **Note:** The `schema.sql` and `data.sql` files are auto-executed on startup via Spring Boot's SQL initializer. They create all tables and insert 12 sample books automatically.

---

## 🔧 Step 2 – Configure Database Credentials

Edit `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/online_bookstore?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root          # ← your MySQL username
spring.datasource.password=root          # ← your MySQL password
```

---

## 🚀 Step 3 – Run the Backend

```powershell
cd "c:\Online book Store\backend"
mvn spring-boot:run
```

The server starts on **http://localhost:8080**

You should see:
```
Started BookstoreApplication in X.XXX seconds
```

---

## 🌐 Step 4 – Open the Frontend

Simply open the frontend in your browser:

```
c:\Online book Store\frontend\index.html
```

Or use VS Code **Live Server** extension for hot-reload.

---

## 🔑 Default Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | `admin@bookstore.com` | `Admin@123` |

You can also register a new account via the **Sign Up** page.

---

## 📡 API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `GET`  | `/api/books` | ❌ | List all books (supports `?search=` & `?category=`) |
| `GET`  | `/api/books/{id}` | ❌ | Get book details |
| `GET`  | `/api/books/categories` | ❌ | List all categories |
| `POST` | `/api/auth/signup` | ❌ | Register a new user |
| `POST` | `/api/auth/login` | ❌ | Login, returns JWT token |
| `GET`  | `/api/cart` | ✅ | Get user's cart |
| `POST` | `/api/cart` | ✅ | Add book to cart |
| `PATCH`| `/api/cart/{id}` | ✅ | Update item quantity |
| `DELETE`| `/api/cart/{id}` | ✅ | Remove item from cart |
| `POST` | `/api/orders/checkout` | ✅ | Place an order |
| `GET`  | `/api/orders` | ✅ | Get user's orders |
| `GET`  | `/api/orders/{id}` | ✅ | Get single order |
| `GET`  | `/api/reviews/book/{id}` | ❌ | Get book reviews |
| `POST` | `/api/reviews/book/{id}` | ✅ | Post a review |

✅ = Requires `Authorization: Bearer <JWT>` header

---

## ✨ Features

- 🔍 **Search & Filter** books by title/author or category
- 📖 **Book Details** with cover image, description, rating
- 🛒 **Shopping Cart** with quantity controls
- ✅ **Checkout** with order confirmation
- 🔐 **JWT Authentication** – Login / Signup
- ⭐ **Book Reviews** – Star ratings + comments
- 📱 **Responsive** – Works on mobile and desktop
- 🎨 **Premium Dark UI** – Glassmorphism, gradients, animations

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Backend | Java 17, Spring Boot 3.2, Spring MVC |
| Database | MySQL 8 via Spring JDBC (JdbcTemplate) |
| Auth | Spring Security + JWT (jjwt 0.11.5) |
| Build | Apache Maven |

---

## 🐛 Troubleshooting

**Backend won't start:**
- Ensure MySQL is running on port 3306
- Double-check username/password in `application.properties`
- Make sure Java 17+ is installed: `java -version`

**CORS errors in browser:**
- Make sure the backend is running (`http://localhost:8080`)
- Open the frontend from the `frontend/` folder, not the backend folder

**Tables already exist error:**
- The schema uses `CREATE TABLE IF NOT EXISTS` — safe to restart
- Or set `spring.sql.init.mode=never` after first run
