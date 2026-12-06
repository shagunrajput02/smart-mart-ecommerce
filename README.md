# Smart Mart – Full-Stack E-Commerce Application

A full-stack e-commerce web application with JWT authentication, role-based access control (User / Admin), product management, cart, wishlist, orders, feedback, and OTP-based email flows.

Built with **Angular 10**, **Spring Boot 3 (Java)** and **MySQL**.

<!-- TODO: add 3-5 screenshots or a short GIF here (login, product list, cart, admin panel) -->
<!-- ![Home](docs/screenshots/home.png) -->

---

## Tech Stack

| Layer      | Technology                                         |
|------------|----------------------------------------------------|
| Frontend   | Angular 10, TypeScript, Bootstrap/CSS              |
| Backend    | Java, Spring Boot 3, Spring Web (REST)             |
| Security   | Spring Security, JWT, BCrypt password hashing      |
| Persistence| Spring Data JPA / Hibernate                        |
| Database   | MySQL 8                                            |
| Email      | Spring Mail (Gmail SMTP)                           |
| Build      | Maven (wrapper included), npm                      |

## Features

**Authentication & security**
- User registration and login with JWT (stateless sessions)
- Passwords stored as BCrypt hashes and never returned by the API
- Role-based authorization (`USER`, `ADMIN`) enforced on the backend with `@PreAuthorize`
- Protected frontend routes using Angular route guards (user and admin guards)
- Unauthenticated requests receive a clean `401` JSON response

**User**
- Browse products
- Add to cart and wishlist
- Place and view orders
- Submit and view feedback

**Admin**
- Add, view and manage products
- View and manage orders
- View users and feedback

**Other**
- OTP and email functionality (Gmail SMTP)
- Contact page

## Architecture

```
Angular (port 8081)
    │  HTTP + JWT (Authorization: Bearer <token>)
    ▼
Spring Boot REST API (port 8080)
    ├── Security layer: JwtAuthenticationFilter, SecurityConfig, CORS
    ├── Controllers  →  Services  →  Repositories (Spring Data JPA)
    ▼
MySQL (database: appdb)
```

## Project Structure

```
smart-mart-ecommerce/
├── angularapp/     # Angular frontend (components, services, guards, models)
├── springapp/      # Spring Boot backend (config, controller, service, repository, model)
└── README.md
```

## Getting Started

### Prerequisites

- Java 17 or newer (JDK)
- Node.js and npm (see the Node note below)
- MySQL 8 running locally

### 1. Clone

```bash
git clone https://github.com/shagunrajput02/smart-mart-ecommerce.git
cd smart-mart-ecommerce
```

### 2. Database

The app creates the `appdb` database and its tables on first start (`createDatabaseIfNotExist=true`, `ddl-auto=update`). You only need a running MySQL server and a user that can create databases (the default configuration uses `root`).

### 3. Environment variables

Secrets are never stored in the repository. Set these before starting the backend:

| Variable        | Purpose                                              | Required |
|-----------------|------------------------------------------------------|----------|
| `DB_PASSWORD`   | MySQL password for the configured user               | Yes      |
| `JWT_SECRET`    | **Base64-encoded** signing key (32+ random bytes)    | Yes      |
| `MAIL_USERNAME` | Gmail address used to send emails                    | For OTP/email |
| `MAIL_PASSWORD` | Gmail **app password** (not your normal password)    | For OTP/email |
| `CONTACT_EMAIL` | Address that receives contact-form messages          | Optional |

Generate a valid `JWT_SECRET` (PowerShell):

```powershell
$bytes = New-Object byte[] 32
(New-Object Security.Cryptography.RNGCryptoServiceProvider).GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

Or on macOS/Linux:

```bash
openssl rand -base64 32
```

> The secret must be valid Base64. Characters such as `-` or `_` will cause login to fail with an "Illegal base64 character" error.

### 4. Run the backend

```powershell
cd springapp
$env:DB_PASSWORD = 'your-mysql-password'
$env:JWT_SECRET  = 'your-base64-secret'
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
cd springapp
export DB_PASSWORD='your-mysql-password'
export JWT_SECRET='your-base64-secret'
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`.

### 5. Run the frontend

```bash
cd angularapp
npm install --legacy-peer-deps
npm start
```

The app is served at `http://localhost:8081`.

> **Node note:** Angular 10 uses an older webpack. On Node 17 or newer, set the legacy OpenSSL provider before `npm start`:
> - PowerShell: `$env:NODE_OPTIONS = '--openssl-legacy-provider'`
> - macOS/Linux: `export NODE_OPTIONS=--openssl-legacy-provider`
>
> Alternatively, use Node 14 (for example via nvm).

The backend URL is configured in `angularapp/src/environments/environment.ts` (`apiUrl`).

## Creating an Admin Account

Admin access is determined by the user's role. For local demos, register an account with the role set to `ADMIN`, then log in to reach the admin pages (add product, view orders, view feedback).

<!-- TODO: confirm the exact field/option name used in the registration form or request body -->

## API Overview

| Area      | Access                                   | Notes                                    |
|-----------|------------------------------------------|------------------------------------------|
| Register / Login / OTP | Public                      | `/api/register`, `/api/login`, `/api/send-otp`, `/api/verify-otp` |
| Products  | Admin to create/update/delete            | Role enforced with `@PreAuthorize`       |
| Cart, Wishlist | User                                | Requires a valid JWT                     |
| Orders    | User to place/view, Admin to manage      | Requires a valid JWT                     |
| Feedback  | User to submit, Admin to review          | Requires a valid JWT                     |

Every route other than the public ones requires a valid JWT.

## Known Limitations

- Role selection at registration is meant for demo purposes. A production system should create admins through a seeded account or an admin-only endpoint.
- The Angular 10 toolchain is old; a modern Node version needs the legacy OpenSSL flag.
- `ddl-auto=update` creates and updates tables automatically. Use migrations (Flyway/Liquibase) for production.
- No automated test suite or CI pipeline yet.

## Roadmap

- [ ] Docker Compose setup (MySQL + backend + frontend)
- [ ] Seeded admin account instead of role at registration
- [ ] Global exception handler (`@RestControllerAdvice`) with clean error responses
- [ ] Service-layer unit tests and a GitHub Actions build
- [ ] Swagger / OpenAPI documentation
- [ ] Deployment (backend, database, frontend)

## Author

**Shagun** – Java full-stack developer
GitHub: [@shagunrajput02](https://github.com/shagunrajput02)

## License

MIT (add a `LICENSE` file to the repository).

## ?? Application Screenshots

### Home Page
![Home Page](screenshots/home.png)

### Login Page
![Login Page](screenshots/login.png)

### Shopping Cart
![Cart](screenshots/cart.png)

### Orders
![Orders](screenshots/orders.png)

### Admin - Add Product
![Admin Add Product](screenshots/admin-add-product.png)

### Admin - Orders
![Admin Orders](screenshots/admin-orders.png)

