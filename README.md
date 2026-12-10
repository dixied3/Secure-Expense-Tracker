# Secure Expense Tracker

A full-stack, Dockerized personal finance application to securely track daily expenses, set monthly budgets, and monitor category-wise spending.

Built with **Spring Boot**, **React + Vite**, **MySQL**, **Nginx**, and **Docker Compose**.

---

## ✨ Key Features

- **JWT Authentication & Security**
  - User registration and login with **BCrypt** password hashing.
  - Stateless **JWT** (`Bearer` token) authentication across protected endpoints.
  - Role-based access control (`ADMIN` for managing categories; authenticated users for personal expenses and budgets).
  - Automatic logout & redirect when a token expires (`401` / `403`).
- **Expense Tracking & Analytics**
  - Create, view (paginated & sorted), update, and delete expenses.
  - Overall spending summary, monthly expense summary, and monthly category-wise breakdown.
- **Monthly Budget Management**
  - Set or update monthly budgets and track live budget status.
- **Interactive API Docs**
  - Built-in **Swagger UI** for exploring and testing REST endpoints.
- **Production-Ready Docker Setup**
  - Multi-stage Docker builds for both backend and frontend.
  - **Nginx** serves the React SPA (handling React Router refreshes cleanly) and acts as a reverse proxy for `/api/` calls to avoid CORS issues.

---

## 🛠️ Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Frontend** | React 19, Vite 8, React Router 7, Material UI (MUI), Nginx |
| **Backend** | Java 17, Spring Boot 4.1, Spring Security, JWT (`jjwt`), Spring Data JPA, Lombok |
| **Database** | MySQL 8.0 |
| **API Docs** | Springdoc OpenAPI (Swagger UI) |
| **DevOps** | Docker, Docker Compose |

---

## 🏗️ Architecture

```text
Browser (http://localhost)
        │
        ▼
┌─────────────────────────────────────────┐
│     Nginx (Frontend Container :80)      │
└───────┬─────────────────────────┬───────┘
        │                         │
   /, /dashboard, etc.         /api/...
   (Serves React SPA)      (Proxies to backend)
                                  │
                                  ▼
                  ┌───────────────────────────────┐
                  │ Spring Boot Backend (:8080)   │
                  └───────────────┬───────────────┘
                                  │
                                  ▼
                  ┌───────────────────────────────┐
                  │    MySQL Database (db:3306)   │
                  └───────────────────────────────┘
```

---

## 📁 Project Structure

```text
Secure Expense Tracker/
├── docker-compose.yml            # Runs MySQL, Backend, and Frontend together
├── .env                          # Private environment variables (ignored by Git)
├── .gitignore
├── expense-tracker/              # Spring Boot backend
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/dixie/expense_tracker/
│       ├── controller/           # REST API controllers
│       ├── service/              # Business logic
│       ├── repository/           # Spring Data JPA repositories
│       ├── entity/               # JPA database entities
│       ├── dto/                  # Request & response DTOs
│       ├── security/             # JWT filter & Spring Security config
│       └── exception/            # Global exception handling
└── expense-tracker-frontend/     # React + Vite frontend
    ├── Dockerfile
    ├── nginx.conf                # SPA routing & /api/ reverse proxy config
    ├── package.json
    └── src/
        ├── pages/                # Login, Register, Dashboard, Expenses, BudgetPage
        ├── components/           # Layout, Modals, Protected/Public routes
        ├── context/              # AuthContext
        └── services/api.js       # Fetch wrapper with JWT & auto-logout
```

---

## 🚀 Getting Started (with Docker — Recommended)

### Prerequisites
- [Docker](https://www.docker.com/) & Docker Compose installed

### 1. Clone the repository
```bash
git clone <YOUR_REPO_URL>
cd "Secure Expense Tracker"
```

### 2. Create the `.env` file
Create a `.env` file in the root folder (next to `docker-compose.yml`):

```env
# --- DATABASE ---
MYSQL_ROOT_PASSWORD=your_mysql_password
MYSQL_DATABASE=expense_tracker

# --- BACKEND ---
SPRING_DATASOURCE_URL=jdbc:mysql://db:3306/expense_tracker
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=your_mysql_password
JWT_SECRET=your_base64_jwt_secret_key
```

> Make sure `MYSQL_ROOT_PASSWORD` and `SPRING_DATASOURCE_PASSWORD` match.

### 3. Build and start all containers
```bash
docker compose up --build
```

### 4. Access the app
- **Web App (Frontend via Nginx):** http://localhost
- **Backend API:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui.html

---

## 💻 Running Locally (Without Docker)

1. **Start MySQL** locally and create a database named `expense_tracker`.
2. **Backend:**
   Configure `expense-tracker/src/main/resources/application.properties` (or export `SPRING_DATASOURCE_*` and `JWT_SECRET` environment variables), then run:
   ```bash
   cd expense-tracker
   ./mvnw spring-boot:run
   ```
3. **Frontend:**
   If running Vite dev server without Nginx, set `API_URL = "http://localhost:8080"` in `expense-tracker-frontend/src/services/api.js`, then run:
   ```bash
   cd expense-tracker-frontend
   npm install
   npm run dev
   ```

---

## 📡 API Endpoints Overview

| Area | Method & Path | Description | Access |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST /api/auth/register` | Register a new user | Public |
| | `POST /api/auth/login` | Login and receive JWT token | Public |
| **Expenses** | `POST /api/expenses` | Create an expense | Authenticated |
| | `GET /api/expenses` | List expenses (paginated & sorted) | Authenticated |
| | `GET /api/expenses/{expenseId}` | Get a single expense | Authenticated |
| | `PUT /api/expenses/{expenseId}` | Update an expense | Authenticated |
| | `DELETE /api/expenses/{expenseId}` | Delete an expense | Authenticated |
| | `GET /api/expenses/summary` | Overall expense summary | Authenticated |
| | `GET /api/expenses/summary/monthly` | Monthly summary (`?year=&month=`) | Authenticated |
| | `GET /api/expenses/summary/monthly/categories` | Monthly breakdown by category | Authenticated |
| **Budgets** | `POST /api/budgets` | Create or update monthly budget | Authenticated |
| | `GET /api/budgets` | Get budget (`?year=&month=`) | Authenticated |
| | `GET /api/budgets/status` | Get budget vs. spending status | Authenticated |
| **Categories** | `GET /api/categories` | List all categories | Authenticated |
| | `GET /api/categories/{categoryId}` | Get category by ID | Authenticated |
| | `POST / PUT / DELETE /api/categories/**` | Manage categories | `ADMIN` only |
