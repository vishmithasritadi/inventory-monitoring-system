# API Documentation — Inventory Monitoring and Reporting System

Base URL: `http://localhost:8080/api`

All endpoints except `/api/auth/login`, `/api/auth/register`, and `/api/health` require a valid JWT Bearer token:

```http
Authorization: Bearer <your-jwt-token>
```

---

## 1. Authentication (`/api/auth`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new user (`ROLE_ADMIN` or `ROLE_STAFF`) and return JWT |
| `POST` | `/api/auth/login` | Public | Authenticate user credentials and return JWT |
| `GET` | `/api/auth/me` | Authenticated | Retrieve current logged-in user profile |
| `GET` | `/api/auth/users` | Admin Only | List all registered users |

### Example Login Request
```json
{
  "username": "admin",
  "password": "Admin@123"
}
```

---

## 2. Dashboard (`/api/dashboard`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/dashboard/summary` | Authenticated | Returns KPI totals, low-stock alerts, out-of-stock items, recent transactions, category breakdown, and 7-day movement trend |

---

## 3. Categories (`/api/categories`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/categories` | Authenticated | List all categories sorted by name |
| `GET` | `/api/categories/{id}` | Authenticated | Get category details by ID |
| `POST` | `/api/categories` | Authenticated | Create a new category |
| `PUT` | `/api/categories/{id}` | Authenticated | Update an existing category |
| `DELETE` | `/api/categories/{id}` | Admin Only | Delete a category (blocked if products exist) |

---

## 4. Products (`/api/products`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/products` | Authenticated | List products; supports query params `search`, `categoryId`, `status` (`IN_STOCK`, `LOW_STOCK`, `OUT_OF_STOCK`) |
| `GET` | `/api/products/{id}` | Authenticated | Get single product by ID |
| `POST` | `/api/products` | Authenticated | Create a new product |
| `PUT` | `/api/products/{id}` | Authenticated | Update product details |
| `DELETE` | `/api/products/{id}` | Admin Only | Delete a product |

### Example Product Request
```json
{
  "productCode": "PRD-1001",
  "name": "Dell UltraSharp 27 4K Monitor",
  "description": "IPS 4K UHD USB-C hub monitor",
  "price": 549.99,
  "quantity": 28,
  "lowStockThreshold": 10,
  "categoryId": 1
}
```

---

## 5. Inventory Stock Movements (`/api/inventory`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/inventory/in` | Authenticated | Add incoming stock and create `IN` transaction |
| `POST` | `/api/inventory/out` | Authenticated | Record outgoing stock (`OUT`); rejects if requested quantity exceeds available stock |
| `GET` | `/api/inventory/transactions` | Authenticated | List transactions; supports `productId`, `type` (`IN`/`OUT`), `startDate`, `endDate` (`YYYY-MM-DD`) |
| `GET` | `/api/inventory/alerts` | Authenticated | List all low-stock and out-of-stock products |

---

## 6. Reports (`/api/reports`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/reports/summary` | Authenticated | Inventory summary with optional `startDate` & `endDate` filtering |
| `GET` | `/api/reports/products` | Authenticated | Product-wise stock & movement report (`categoryId`, `startDate`, `endDate`) |
| `GET` | `/api/reports/low-stock` | Authenticated | Low-stock and out-of-stock replenishment report |
| `GET` | `/api/reports/movements` | Authenticated | Detailed stock movement history (`productId`, `type`, `startDate`, `endDate`) |
