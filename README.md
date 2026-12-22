# Makers Marketplace

Spring Boot REST API for the **Independent Makers Marketplace** end-term project.

## Overview

A backend API where independent makers (sellers) list handmade products and shoppers browse, manage carts, perform stock-safe checkout, and track orders with in-app notifications.

## Planned Features

- **Product discovery**: Listings with category, price, stock quantity, and photo; search and filter by category or price
- **Users & security**: JWT authentication with role-based permissions (`SELLER`, `SHOPPER`) and resource ownership checks
- **Cart & stock-safe checkout**: Server-side price calculation, atomic transactional checkout (one seller per checkout), no overselling, full rollback on failure
- **Fulfilment & notifications**: Order transitions (`Placed` → `Shipped`) with in-app notifications and preserved checkout unit prices
- **Lifecycle rules**: Listings (`Draft`, `Published`, `Archived`) preserving order history
- **Verification & packaging**: Integration tests (including concurrency and rollback cases), OpenAPI/Postman docs, Docker, and CI

