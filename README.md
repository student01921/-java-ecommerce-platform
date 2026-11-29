# Online E-Commerce Platform

A full-stack Java web application for an online e-commerce platform with
three roles — Admin, Seller, and Buyer — each with a dedicated dashboard.
GUVI HCL Java capstone project.

## Tech Stack
- Java 17, Spring Boot 3.2.5
- Spring Security (role-based authentication)
- Spring Data JPA + Hibernate ORM
- MySQL 8
- Thymeleaf + Bootstrap 5
- Maven

## Features (Review 1 — Foundation)
- Role-based registration/login (Admin, Seller, Buyer)
- BCrypt password hashing, URL-level access control per role
- 8 JPA entities: User, Category, Product, Order, OrderItem, Wishlist,
  BrowsingHistory, ActivityLog
- Seeded demo data on first run
- Responsive dashboards per role

9 automated tests (JUnit 5 + Spring Boot Test, H2 in-memory DB):
context loads, user registration (password hashing, duplicate email),
User/Product repositories, and role-based security access.

