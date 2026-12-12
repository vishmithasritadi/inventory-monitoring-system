# Inventory Monitoring and Reporting System

A full-stack enterprise web application built with **Java 17**, **Spring Boot 3**, **Spring Security + JWT**, **Spring Data JPA / Hibernate**, **MySQL**, and **React.js** to help businesses manage products, monitor stock levels, track incoming/outgoing inventory transactions, and generate analytical reports.

---

## Key Features

- **JWT Authentication & Role-Based Access Control (RBAC)**
  - User registration and login with BCrypt password hashing.
  - Stateless JWT authentication with `ROLE_ADMIN` and `ROLE_STAFF`.
  - Admin-only protections on destructive operations (deleting products/categories, viewing user list).
- **Admin Dashboard**
  - Real-time KPIs: total products, total available stock, low-stock alerts, out-of-stock count, and total inventory valuation.
  - Interactive 7-day incoming vs. outgoing stock movement chart and category stock distribution breakdown.
  - Live low-stock/out-of-stock watchlist and recent transactions feed.
- **Product & Category Management**
  - Full CRUD for products and categories.
  - Search by product name, SKU/product code, or description, and filter by category or stock status (`IN_STOCK`, `LOW_STOCK`, `OUT_OF_STOCK`).
- **Inventory Stock Control**
  - Record incoming stock (`IN`) and outgoing stock (`OUT`).
  - Automatic stock quantity recalculation and persistent transaction audit logs.
  - Strict validation preventing negative stock quantities.
- **Reporting & CSV Export**
  - Inventory summary report, product-wise stock report, low-stock alert report, and stock movement history.
  - Date-range, category, and movement-type filtering with one-click CSV export.

---

## Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 17, Spring Boot 3.3.5, Spring MVC, Spring Data JPA, Hibernate, Spring Security, JJWT, Maven |
| **Database** | MySQL 8 (`inventory_management_db`) |
| **Frontend** | React 18, React Router v6, Axios, Lucide Icons, Vite, HTML5, CSS3 |
| **Testing** | JUnit 5, Mockito, Spring Boot Test (`MockMvc`), H2 in-memory test profile |

---

## Project Structure

```text
inventory-monitoring-system/
├── .gitignore
├── API_DOCUMENTATION.md
├── README.md
├── database/
│   └── schema.sql
├── backend/
│   ├── .env.example
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/inventory/system/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── exception/
│       │   ├── repository/
│       │   ├── security/
│       │   └── service/
│       ├── main/resources/application.properties
│       └── test/java/com/inventory/system/
└── frontend/
    ├── .env.example
    ├── index.html
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── components/
        ├── context/
        ├── pages/
        ├── services/
        └── styles/
```

---

## Local Setup & Running Instructions

### 1. Database Setup (MySQL)

Ensure MySQL Server is running locally on port `3306`. Create the database (or execute `database/schema.sql`):

```sql
mysql -u root -p < database/schema.sql
```

*(Note: Spring Boot also enables `createDatabaseIfNotExist=true` and `hibernate.ddl-auto=update`, so tables are created automatically if MySQL credentials are configured.)*

### 2. Configure Environment Variables

Copy the example environment files and set your own local values (do **not** commit `.env` files to Git):

```bash
cp backend/.env.example backend/.env
cp frontend/.env.example frontend/.env
```

Set at minimum:
- `DB_USERNAME` (e.g. `root`)
- `DB_PASSWORD` (your local MySQL password)
- `JWT_SECRET` (a strong 64+ character random string for production)

### 3. Run the Backend (Spring Boot)

```bash
cd backend
mvn test
mvn spring-boot:run
```

Backend API will run at: `http://localhost:8080`

### 4. Run the Frontend (React + Vite)

```bash
cd frontend
npm install
npm run dev
```

Frontend website will run at: `http://localhost:5173`

### Default Demo Accounts (Seeded when `SEED_DATA=true`)

- **Admin:** `admin` / `Admin@123`
- **Staff:** `staff` / `Staff@123`

---

## Production & Cloud Deployment Guide (GitHub + Cloud MySQL + Render + Vercel)

1. **Secrets Hygiene:** `.gitignore` excludes all `.env` files, `backend/target/`, `frontend/node_modules/`, `frontend/dist/`, and `*.jar`. Never commit real credentials or `JWT_SECRET` values.
2. **Managed Cloud MySQL (Free Tier — e.g., Aiven / Filess.io / Railway):**
   - Create a MySQL 8 database instance and note `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD`.
   - Optionally run `database/cloud_schema.sql` against your cloud database (Hibernate also auto-creates/updates tables when `ddl-auto=update`).
3. **Backend Deployment on Render (Docker):**
   - Uses `backend/Dockerfile` (multi-stage Maven + Java 17 JRE) and `render.yaml`.
   - Health check endpoint: `/api/health`.
   - Set environment variables on Render:
     - `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`
     - `DB_USE_SSL=true`, `DB_CREATE_IF_NOT_EXIST=false`
     - `JWT_SECRET` (auto-generated or 64+ char secret)
     - `CORS_ALLOWED_ORIGINS=https://your-vercel-app.vercel.app`
     - `SEED_DATA=true` (can be set to `false` after initial seeding)
     - `INCLUDE_ERROR_DETAILS=false`
4. **Frontend Deployment on Vercel:**
   - Root Directory: `frontend`
   - Framework Preset: `Vite` (Build Command: `npm run build`, Output Directory: `dist`)
   - `frontend/vercel.json` handles SPA client-side routing refreshes cleanly.
   - Set Environment Variable on Vercel: `VITE_API_BASE_URL=https://your-render-backend.onrender.com/api`.

---

## API Documentation

See [API_DOCUMENTATION.md](./API_DOCUMENTATION.md) for full endpoint specifications, payloads, and authentication headers.
