# E-Wallet Microservices

A distributed microservices-based digital wallet system built with Spring Boot, featuring user management, wallet operations, transaction processing, and real-time notifications using Apache Kafka for inter-service communication.

## 🏗️ Architecture Overview

The E-Wallet system follows a microservices architecture pattern with event-driven communication:

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   User      │────▶│   Wallet    │────▶│Transaction  │
│   Service   │     │   Service   │     │   Service   │
│   (7777)    │     │   (7778)    │     │   (7776)    │
└─────────────┘     └─────────────┘     └─────────────┘
       │                    │                    │
       │                    │                    │
       ▼                    ▼                    ▼
┌──────────────────────────────────────────────────────┐
│                 Apache Kafka                         │
│         (Event-Driven Communication)                 │
└──────────────────────────────────────────────────────┘
                           │
                           ▼
                 ┌──────────────┐
                 │ Notification │
                 │   Service    │
                 │   (7775)     │
                 └──────────────┘
```

## ✨ Features

### Core Functionality
- **User Management**
  - User registration with secure authentication
  - Spring Security integration with BCrypt password encryption
  - User profile management with KYC identifiers (Aadhaar, PAN)
  - Role-based access control

- **Wallet Operations**
  - Automatic wallet creation upon user registration
  - Initial balance allocation for new users
  - Real-time balance management
  - Transaction validation

- **Transaction Processing**
  - P2P money transfers between users
  - Transaction status tracking (INITIATED, PENDING, SUCCESS, FAILURE)
  - Automatic balance updates
  - Transaction history maintenance

- **Notification System**
  - Email notifications for user registration
  - Wallet creation confirmations
  - Transaction status updates
  - Mailtrap integration for email delivery

### Technical Features
- **Event-Driven Architecture** using Apache Kafka
- **Microservices Communication** via REST APIs and Kafka topics
- **Database per Service** pattern with MySQL
- **Distributed Transaction Management**
- **Asynchronous Processing** for improved performance
- **Manual Kafka acknowledgment** for reliability

## 🛠️ Tech Stack

- **Backend Framework:** Spring Boot 3.5.x
- **Language:** Java 21
- **Message Broker:** Apache Kafka (KRaft mode)
- **Database:** MySQL 8.0
- **Security:** Spring Security with BCrypt
- **Build Tool:** Maven 3.9.x
- **Email Service:** Spring Mail with Mailtrap
- **Data Access:** Spring Data JPA/Hibernate

## 📋 Prerequisites

Before running the application, ensure you have:

- Java 21 or higher
- Maven 3.9.x or higher
- MySQL 8.0 or higher
- Apache Kafka 3.0+ (KRaft mode - no ZooKeeper required)
- Git

## 🚀 Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/HrithikKeshri10/e-wallet-microservices.git
cd e-wallet-microservices
```

### 2. Start Kafka (KRaft Mode)

Generate a Cluster UUID (first time only):
```bash
KAFKA_CLUSTER_ID="$(bin/kafka-storage.sh random-uuid)"
```

Format Log Directories (first time only):
```bash
bin/kafka-storage.sh format -t $KAFKA_CLUSTER_ID -c config/kraft/server.properties
```

Start Kafka Server:
```bash
bin/kafka-server-start.sh config/kraft/server.properties
```

**Note:** This project uses Kafka in KRaft mode (Kafka Raft), which doesn't require ZooKeeper.

### 3. Configure MySQL Databases

Create databases for each service:

```sql
CREATE DATABASE USER_SERVICE;
CREATE DATABASE WALLET_SERVICE;
CREATE DATABASE USER_TXN;
```

### 4. Update Application Properties

Update database credentials in each service's `application.properties`:

**UserService** (`UserService/src/main/resources/application.properties`):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/USER_SERVICE?createDatabaseIfNotExist=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

**WalletService** (`WalletService/src/main/resources/application.properties`):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/WALLET_SERVICE?createDatabaseIfNotExist=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

**TxnService** (`TxnService/src/main/resources/application.properties`):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/USER_TXN?createDatabaseIfNotExist=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 5. Configure Email Service (Optional)

Update Mailtrap credentials in `NotificationService/src/main/resources/application.properties`:
```properties
spring.mail.username=your_mailtrap_username
spring.mail.password=your_mailtrap_password
```

### 6. Build the Project

From the root directory:
```bash
./mvnw clean install
```

### 7. Run the Services

Start each service in separate terminal windows:

```bash
# Terminal 1 - User Service
cd UserService
./mvnw spring-boot:run

# Terminal 2 - Wallet Service
cd WalletService
./mvnw spring-boot:run

# Terminal 3 - Transaction Service
cd TxnService
./mvnw spring-boot:run

# Terminal 4 - Notification Service
cd NotificationService
./mvnw spring-boot:run
```

## 📡 Service Endpoints & Ports

| Service | Port | Base URL |
|---------|------|----------|
| User Service | 7777 | `http://localhost:7777` |
| Wallet Service | 7778 | `http://localhost:7778` |
| Transaction Service | 7776 | `http://localhost:7776` |
| Notification Service | 7775 | `http://localhost:7775` |

## 🔌 API Documentation

### User Service APIs

#### Register/Update User
```http
POST /user/addUpdate
Content-Type: application/json

{
    "name": "John Doe",
    "contact": "9876543210",
    "email": "john@example.com",
    "address": "123 Main St",
    "userIdentifier": "AADHAAR_CARD",
    "userIdentifierValue": "1234-5678-9012",
    "password": "securePassword123"
}
```

#### Initiate Transaction
```http
POST /start-txn
Content-Type: application/json
Authorization: Basic Auth

{
    "txnAmount": 100.0,
    "message": "Payment for coffee",
    "receiverContact": "9876543211"
}
```

### Wallet Service APIs

#### Get Wallet Details
```http
GET /walletDetails?contact=9876543210&type=sender&amount=100
```

## 🔄 Kafka Topics

The system uses the following Kafka topics for inter-service communication:

| Topic | Purpose | Producer | Consumer |
|-------|---------|----------|----------|
| `USER_CREATE` | User creation/update events | UserService | WalletService, NotificationService |
| `WALLET_CREATE` | Wallet creation events | WalletService | NotificationService |
| `TXN_CREATE` | Transaction initiation | UserService | TxnService |
| `TXN_UPDATE` | Transaction processing | TxnService | WalletService |
| `WALLET_UPDATED` | Wallet update confirmation | WalletService | TxnService |

## 🗄️ Database Schema

### User Service Database

**users table:**
- `id` (Primary Key)
- `name`
- `phone_no` (Unique)
- `email` (Unique)
- `address`
- `password` (Encrypted)
- `authorities`
- `identifier` (ENUM: AADHAAR_CARD, PAN_CARD)
- `user_identifier_value`
- `user_type` (ENUM: USER, ADMIN)
- `account_non_expired`
- `account_non_locked`
- `credentials_non_expired`
- `enabled`
- `created_on`
- `updated_on`

### Wallet Service Database

**wallet table:**
- `id` (Primary Key)
- `contact`
- `balance`
- `user_id`
- `created_on`
- `updated_on`

### Transaction Service Database

**txn table:**
- `id` (Primary Key)
- `txn_id` (UUID)
- `amount`
- `msg`
- `sender_contact`
- `receiver_contact`
- `txn_status` (ENUM: INITIATED, PENDING, SUCCESS, FAILURE)
- `created_on`
- `updated_on`

## ⚙️ Configuration

### Key Configuration Properties

**User Service:**
```properties
server.port=7777
user.Authority=USER
admin.Authority=ADMIN
bootstrap.server=localhost:9092
```

**Wallet Service:**
```properties
server.port=7778
user.creation.time.balance=50.0
wallet.kafka.groupId=wallet-group
```

**Transaction Service:**
```properties
server.port=7776
txn.kafka.groupId=txn-group
```

**Notification Service:**
```properties
server.port=7775
notification.kafka.groupId=notification-group
```

## 🔐 Security

- **Authentication:** Spring Security with Basic Auth
- **Password Encryption:** BCrypt
- **Role-Based Access:** USER and ADMIN roles
- **Secure Endpoints:** Transaction initiation requires authentication
- **Data Validation:** Input validation using Jakarta Bean Validation

## 📂 Project Structure

```
e-wallet-microservices/
├── UserService/           # User management and authentication
├── WalletService/         # Wallet operations
├── TxnService/           # Transaction processing
├── NotificationService/   # Email notifications
├── utilities/            # Common constants and utilities
├── pom.xml              # Parent POM
└── README.md
```

## 🎯 Transaction Flow

1. **User Registration**
   - User registers via UserService
   - UserService publishes to `USER_CREATE` topic
   - WalletService creates wallet with initial balance
   - NotificationService sends welcome email

2. **Money Transfer**
   - Sender initiates transfer via UserService
   - UserService validates and publishes to `TXN_CREATE`
   - TxnService creates transaction record
   - TxnService publishes to `TXN_UPDATE`
   - WalletService updates balances
   - WalletService publishes to `WALLET_UPDATED`
   - TxnService updates transaction status
   - NotificationService sends confirmation emails

## 👨‍💻 Author

**Hrithik Keshri**
- GitHub: [@HrithikKeshri10](https://github.com/HrithikKeshri10)

---

Made with ❤️ by Hrithik Keshri
