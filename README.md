# Store API (`10-store`)

Spring Boot REST API for the **10-store** project (Categories, Suppliers, Products).

## 1. Database Setup (pgAdmin)

Run as `postgres` superuser:

```sql
CREATE USER store WITH PASSWORD 'store';
CREATE DATABASE store OWNER store;
```

Then open **Query Tool** on the `store` database (connected as user `store`), paste [schema.sql](schema.sql), and execute (`F5`).

## 2. Run the Application

```powershell
.\mvnw.cmd spring-boot:run
```

`spring.jpa.hibernate.ddl-auto=validate` is enabled in `src/main/resources/application.properties`.

Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

## 3. Postman Collection

Import [store-postman-collection.json](store-postman-collection.json) into Postman to test all CRUD endpoints, `/sell`, `/restock`, nested `/products` endpoints, and all 400 / 404 / 409 error cases.
