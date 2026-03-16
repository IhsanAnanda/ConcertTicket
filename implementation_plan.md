# Database Schema Design: Concert Ticket Booking System

This document outlines the proposed database structure for the Concert Ticket Booking System, fulfilling the requirements for high-concurrency order processing, atomic transactions, dynamic pricing, and a financial ledger.

## User Review Required

> [!IMPORTANT]
> Please review the core tables, especially the approach to locking inventory (using `expires_at` in bookings and `available_quantity` in ticket categories) and the immutable `transactions` ledger. Let me know if you would like me to adjust any relationships or if you prefer UUIDs over auto-incrementing BIGINTs as primary keys.

## Proposed Changes

We will use MySQL 8.0+ as the primary database as requested. Below is the Entity-Relationship overview and detailed table schemas.

### 1. Entity-Relationship Diagram

![Database ERD](C:\Users\Ihsan\.gemini\antigravity\brain\e55ee1c1-ca80-4229-87a2-e9b5b7b9a85d\erd.png)

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : places
    USERS ||--o{ TRANSACTIONS : initiates
    CONCERTS ||--o{ TICKET_CATEGORIES : has
    CONCERTS ||--o{ BOOKINGS : includes
    TICKET_CATEGORIES ||--o{ BOOKING_TICKETS : contains
    BOOKINGS ||--o{ BOOKING_TICKETS : consists_of
    BOOKINGS ||--o{ TRANSACTIONS : paid_via

    USERS {
        uuid id PK
        string email UK
        string password_hash
        string role
        timestamp created_at
    }

    CONCERTS {
        uuid id PK
        string name
        string artist
        string venue
        timestamp start_time
        timestamp end_time
        int total_capacity
        string status
        decimal base_price
        timestamp created_at
        timestamp updated_at
    }

    TICKET_CATEGORIES {
        uuid id PK
        uuid concert_id FK
        string name
        decimal price_multiplier
        int total_quantity
        int available_quantity
        int version "Optimistic Locking"
    }

    BOOKINGS {
        uuid id PK
        uuid user_id FK
        uuid concert_id FK
        decimal total_amount
        string status
        timestamp expires_at "For 5 min lock"
        string idempotency_key UK
        timestamp created_at
        timestamp updated_at
    }

    BOOKING_TICKETS {
        uuid id PK
        uuid booking_id FK
        uuid ticket_category_id FK
        decimal price_at_booking
        timestamp created_at
    }

    TRANSACTIONS {
        uuid id PK
        uuid booking_id FK
        uuid user_id FK
        decimal amount
        string payment_method
        string status
        string transaction_type
        string reference_id
        timestamp created_at "Immutable Ledger"
    }
```

### 2. Table Schemas

#### `users`
Handles optional authentication and role-based access.
- `id` (VARCHAR(36), Primary Key)
- `email` (VARCHAR(255), Unique, Not Null)
- `password_hash` (VARCHAR(255), Not Null)
- `role` (VARCHAR(50)) - e.g., 'ADMIN', 'USER'
- `created_at` (DATETIME)
- `updated_at` (DATETIME)

#### `concerts`
Stores concert details.
- `id` (VARCHAR(36), Primary Key)
- `name` (VARCHAR(255), Not Null)
- `artist` (VARCHAR(255), Not Null)
- `venue` (VARCHAR(255), Not Null)
- `start_time` (DATETIME, Not Null)
- `end_time` (DATETIME, Not Null)
- `total_capacity` (INTEGER, Not Null)
- `status` (VARCHAR(50), Not Null) - 'UPCOMING', 'ONGOING', 'COMPLETED', 'CANCELLED'
- `base_price` (DECIMAL(10, 2), Not Null)
- `created_at` (DATETIME)
- `updated_at` (DATETIME)

#### `ticket_categories`
Manages inventory and pricing categories for a specific concert. Tracks stock levels atomically.
- `id` (VARCHAR(36), Primary Key)
- `concert_id` (VARCHAR(36), Foreign Key -> concerts.id)
- `name` (VARCHAR(100), Not Null) - 'VIP', 'Standard', 'General Admission'
- `price_multiplier` (DECIMAL(4,2), Not Null) - e.g., 1.5 for VIP
- `total_quantity` (INTEGER, Not Null)
- `available_quantity` (INTEGER, Not Null)
- `version` (INTEGER, Not Null) - Used for **Optimistic Locking** to prevent overselling.
- `created_at` (DATETIME)
- `updated_at` (DATETIME)

*(Note: The dynamic surge price is calculated dynamically in code or via a view using `base_price`, `price_multiplier`, and the ratio of `available_quantity / total_quantity`)*

#### `bookings` (Orders)
Tracks user orders and implements idempotency and the 5-minute reservation lock.
- `id` (VARCHAR(36), Primary Key)
- `user_id` (VARCHAR(36), Foreign Key -> users.id)
- `concert_id` (VARCHAR(36), Foreign Key -> concerts.id)
- `total_amount` (DECIMAL(10, 2), Not Null)
- `status` (VARCHAR(50), Not Null) - 'PENDING', 'CONFIRMED', 'PAID', 'DELIVERED', 'CANCELLED', 'REFUNDED'
- `expires_at` (DATETIME) - If status is PENDING and this time is passed, a CRON/scheduler releases the inventory.
- `idempotency_key` (VARCHAR(255), Unique, Nullable) - To prevent duplicate processing.
- `created_at` (DATETIME)
- `updated_at` (DATETIME)

#### `booking_tickets`
Links individual tickets to a booking, recording the exact price charged at that moment.
- `id` (VARCHAR(36), Primary Key)
- `booking_id` (VARCHAR(36), Foreign Key -> bookings.id)
- `ticket_category_id` (VARCHAR(36), Foreign Key -> ticket_categories.id)
- `price_at_booking` (DECIMAL(10,2), Not Null) - Locks in the surge price the user accepted.
- `created_at` (DATETIME)

#### `transactions` (Ledger)
An append-only immutable ledger for financial settlements.
- `id` (VARCHAR(36), Primary Key)
- `booking_id` (VARCHAR(36), Foreign Key -> bookings.id)
- `user_id` (VARCHAR(36), Foreign Key -> users.id)
- `amount` (DECIMAL(10,2), Not Null)
- `payment_method` (VARCHAR(50), Not Null) - 'CREDIT_CARD', 'DIGITAL_WALLET', 'BANK_TRANSFER'
- `status` (VARCHAR(50), Not Null) - 'SUCCESS', 'FAILED', 'PENDING'
- `transaction_type` (VARCHAR(50), Not Null) - 'PAYMENT', 'REFUND'
- `reference_id` (VARCHAR(255)) - External payment gateway ID
- `created_at` (DATETIME) - Immutable timestamp

## Verification Plan

We will verify this design by mapping it against the specific requirements:
- **Real-time Inventory & Atomicity:** The `version` column in `ticket_categories` ensures we can use `@Version` in Spring/Hibernate for optimistic locking.
- **5-Minute Hold:** The `expires_at` in `bookings` allows a background scheduler to find expired bookings, update status to CANCELLED, and increment `available_quantity` back.
- **Dynamic Pricing:** `price_at_booking` in `booking_tickets` guarantees we record the exact exact historical price regardless of how demand multipliers fluctuate.
- **Idempotency:** Unique constraint on `idempotency_key` in the `bookings` table guarantees creating the booking order is safely idempotent.
- **Immutable Ledger:** The `transactions` table will only receive `INSERT` operations (no updates). Updates to payment status generate new rows (e.g., a REFUND row).


To calculate the demand multiplier based on availability, we need a mathematical formula that scales backwards from 0.1 (when 100% of tickets are available) to 2.5 (when 0% of tickets are available).

This is a classic linear interpolation mapping problem:

When Availability = 100% (1.0), Multiplier = 0.1
When Availability = 0% (0.0), Multiplier = 2.5
The Formula
First, calculate the availability_percentage:

text
availability_percentage = available_tickets / total_tickets
Then, apply the linear formula to find the demand_multiplier:

text
demand_multiplier = 2.5 - (availability_percentage * (2.5 - 0.1))
demand_multiplier = 2.5 - (availability_percentage * 2.4)
Example with 150 Total Tickets
Let's test this formula with exactly 150 Total Tickets.

Scenario A: Concert Just Announced (150 tickets left)
availability_percentage = 150 / 150 = 1.0 (100% available)
demand_multiplier = 2.5 - (1.0 * 2.4)
demand_multiplier = 2.5 - 2.4
Final Multiplier = 0.1 (The minimum base multiplier)
Scenario B: Half Sold Out (75 tickets left)
availability_percentage = 75 / 150 = 0.5 (50% available)
demand_multiplier = 2.5 - (0.5 * 2.4)
demand_multiplier = 2.5 - 1.2
Final Multiplier = 1.3 (Right in the middle)
Scenario C: Almost Sold Out (15 tickets left)
availability_percentage = 15 / 150 = 0.1 (10% available)
demand_multiplier = 2.5 - (0.1 * 2.4)
demand_multiplier = 2.5 - 0.24
Final Multiplier = 2.26 (Getting very expensive)
Scenario D: Completely Sold Out (0 tickets left)
availability_percentage = 0 / 150 = 0.0 (0% available)
demand_multiplier = 2.5 - (0.0 * 2.4)
demand_multiplier = 2.5 - 0.0
Final Multiplier = 2.5 (Maximum multiplier reached)
How it looks in Java (Spring Boot)
When you implement this in your backend, the method might look like this:

java
public BigDecimal calculateDemandMultiplier(int totalTickets, int availableTickets) {
    if (totalTickets == 0) return BigDecimal.valueOf(2.5); // Fast fail
    // Calculate availability ratio (e.g., 75 / 150 = 0.50)
    double availabilityPercentage = (double) availableTickets / totalTickets;
    
    // Calculate the multiplier using the linear formula
    double multiplier = 2.5 - (availabilityPercentage * 2.4);
    
    // Return precise decimal rounded to 2 decimal places
    return BigDecimal.valueOf(multiplier)
            .setScale(2, RoundingMode.HALF_UP);
}