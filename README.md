# VibeCart

A REST API for an e-commerce catalogue, built with Spring Boot. It manages categories and products, including product images.

## Features

- Create, read, update and delete categories and products
- Pagination and sorting on list endpoints
- Search products by category or keyword
- Product image upload
- Request validation and global exception handling

## Tech stack

Java 21, Spring Boot 4.1.2, Spring Data JPA, H2 (in-memory), ModelMapper, Lombok, Maven

## Run locally

You need JDK 21.

```bash
git clone https://github.com/Sakthi369-commits/vibecart.git
cd vibecart
./mvnw spring-boot:run
```

On Windows PowerShell, use `.\mvnw.cmd spring-boot:run`.

The app starts at `http://localhost:8080`. The H2 console is at `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:test`). Data is cleared when the app stops.

## API endpoints

All paths start with `/api`.

### Categories

| Method | Path | Description |
|---|---|---|
| GET | `/public/categories` | List categories |
| POST | `/public/categories` | Create a category |
| PUT | `/admin/categories/{categoryId}` | Update a category |
| DELETE | `/admin/categories/{categoryId}` | Delete a category |

### Products

| Method | Path | Description |
|---|---|---|
| GET | `/public/products` | List products |
| GET | `/public/categories/{categoryId}/products` | Products in a category |
| GET | `/public/products/keyword/{keyword}` | Search by keyword |
| POST | `/admin/categories/{categoryId}/product` | Add a product |
| PUT | `/admin/products/{productId}` | Update a product |
| DELETE | `/admin/products/{productId}` | Delete a product |
| PUT | `/admin/products/{productId}/image` | Upload an image (form field `image`) |

List endpoints accept `pageNumber`, `pageSize`, `sortBy` and `sortOrder`.

### Example

```http
POST /api/public/categories
Content-Type: application/json

{ "categoryName": "Electronics" }
```

## Planned

- Authentication and role-based access (the `/admin` endpoints are not yet protected)
