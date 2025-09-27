# MiniPay Payment Service Provider (PSP)

A comprehensive Spring Boot-based Payment Service Provider backend system with secure authentication, merchant management, payment processing, settlement generation, and webhook support.

## 🚀 Features

### Core Functionality
- **Secure Authentication** - JWT-based authentication with role-based access control
- **Merchant Management** - Complete merchant onboarding and configuration
- **Payment Processing** - Payment initiation, approval, and status updates
- **Settlement System** - Daily settlement generation with detailed reporting
- **Webhook Support** - Real-time merchant notifications with HMAC signatures
- **Audit Trail** - Comprehensive logging of all configuration changes
- **Reporting & Export** - CSV/Excel export capabilities with filtering and pagination

### Security Features
- **JWT Authentication** - Secure token-based authentication
- **Role-Based Access Control** - ADMIN, MAKER, CHECKER, MERCHANT_USER roles
- **Password Hashing** - BCrypt password encryption
- **Input Validation** - Comprehensive request validation
- **Rate Limiting** - Built-in protection against abuse
- **HMAC Signatures** - Secure webhook delivery

### Technical Features
- **RESTful API** - Well-structured REST endpoints
- **Database Migrations** - Flyway-managed schema evolution
- **API Documentation** - OpenAPI 3/Swagger UI integration
- **Comprehensive Testing** - Unit, integration, and slice tests
- **Docker Support** - Containerized deployment
- **Observability** - Request logging and correlation IDs

## 🏗️ Architecture

### Technology Stack
- **Java 17+** - Core programming language
- **Spring Boot 3.2.0** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **PostgreSQL** - Primary database
- **Flyway** - Database migration management
- **JWT** - Token-based authentication
- **Maven** - Build and dependency management
- **Docker** - Containerization

### Project Structure
```
src/
├── main/java/com/minipay/
│   ├── auth/                 # Authentication & Authorization
│   ├── merchants/            # Merchant Management
│   ├── payments/             # Payment Processing
│   ├── settlements/          # Settlement System
│   ├── reporting/            # Reporting & Export
│   ├── webhooks/             # Webhook System
│   ├── audit/                # Audit Trail
│   ├── common/               # Shared Components
│   ├── config/               # Configuration
│   └── infra/                # Infrastructure
└── test/                     # Test Suite
```

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Docker (optional)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd minipay-psp
   ```

2. **Set up PostgreSQL database**
   ```bash
   # Create database
   createdb minipay
   
   # Create user (optional)
   createuser -P minipay
   ```

3. **Configure application properties**
   ```yaml
   # src/main/resources/application.yml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/minipay
       username: minipay
       password: minipay123
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the application**
   - API Base URL: `http://localhost:8080/api`
   - Swagger UI: `http://localhost:8080/api/swagger-ui.html`

## 📚 API Documentation

### Authentication Endpoints
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration
- `POST /api/auth/refresh` - Token refresh

### Merchant Management
- `POST /api/merchants` - Create merchant (public)
- `GET /api/merchants/{merchantId}` - Get merchant details
- `PUT /api/merchants/{merchantId}` - Update merchant (owner only)
- `GET /api/merchants` - List merchants (with filtering)

### Charge Settings
- `GET /api/merchants/{merchantId}/charge-settings` - Get charge settings
- `PUT /api/merchants/{merchantId}/charge-settings` - Update charge settings (owner only)

### Payment Processing
- `POST /api/payments` - Create payment
- `GET /api/payments/{paymentRef}` - Get payment details
- `GET /api/payments` - List payments (with filtering)
- `POST /api/simulate/callback` - Simulate processor callback

### Settlement System
- `POST /api/settlements/generate` - Generate settlement
- `GET /api/settlements/{settlementRef}` - Get settlement details
- `GET /api/settlements` - List settlements (with filtering)

### Reporting & Export
- `GET /api/reports/payments` - Payment reports
- `GET /api/reports/settlements` - Settlement reports
- `GET /api/reports/export/csv` - CSV export
- `GET /api/reports/export/excel` - Excel export

### Webhook System
- `POST /api/webhooks/deliveries` - Webhook delivery status
- `GET /api/webhooks/deliveries` - List webhook deliveries

## 🔐 Authentication & Authorization

### User Roles
- **ADMIN** - Full system access
- **MAKER** - Can create and modify records
- **CHECKER** - Can view and approve records
- **MERCHANT_USER** - Can only access their own merchant data

### JWT Token Structure
```json
{
  "sub": "username",
  "userId": 123,
  "iat": 1640995200,
  "exp": 1640998800,
  "authorities": ["ROLE_MERCHANT_USER"]
}
```

## 💰 Fee Calculation

The system supports flexible fee structures:

### MSC (Merchant Service Charge)
- **Percentage-based**: `amount * percentageFee`
- **Fixed fee**: `fixedFee`
- **Hybrid**: `min(amount * percentageFee, mscCap) + fixedFee`

### VAT Calculation
- **MSC VAT**: `msc * vatRate`
- **Processor VAT**: `processorFee * vatRate`
- **Payable VAT**: `mscVat - processorVat`

### Example Calculation
```
Transaction Amount: $100.00
Percentage Fee: 2.5%
Fixed Fee: $0.50
MSC Cap: $2.00
VAT Rate: 15%

MSC = min($100 * 2.5%, $2.00) + $0.50 = $2.50
VAT = $2.50 * 15% = $0.375
Amount Payable = $100.00 - $2.50 + $0.375 = $97.875
```

## 🗄️ Database Schema

### Core Tables
- **users** - User accounts and authentication
- **roles** - System roles and permissions
- **merchants** - Merchant information and configuration
- **charge_settings** - Fee configuration per merchant
- **payments** - Payment transactions
- **settlement_batches** - Settlement periods and summaries
- **settlement_items** - Individual payment settlements
- **audit_logs** - System audit trail
- **webhook_deliveries** - Webhook delivery tracking

### Key Relationships
- Users can have multiple roles
- Merchants are linked to users (1:1)
- Payments belong to merchants
- Settlements aggregate payments by merchant and period

## 🧪 Testing

### Running Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AuthControllerTest

# Run with coverage
mvn test jacoco:report
```

### Test Categories
- **Unit Tests** - Individual component testing
- **Integration Tests** - End-to-end API testing
- **Slice Tests** - Focused testing of specific layers

## 🐳 Docker Deployment

### Using Docker Compose
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

### Manual Docker Build
```bash
# Build image
docker build -t minipay-psp .

# Run container
docker run -p 8080:8080 minipay-psp
```

## 📊 Monitoring & Observability

### Health Checks
- **Actuator Endpoints**: `/api/actuator/health`
- **Database Status**: Included in health check
- **Custom Metrics**: Available via Micrometer

### Logging
- **Structured Logging**: JSON format for production
- **Correlation IDs**: Request tracing
- **Audit Trail**: All configuration changes logged

## 🔧 Configuration

### Environment Variables
```bash
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=minipay
DB_USER=minipay
DB_PASS=minipay123

# JWT
JWT_SECRET=your-secret-key
JWT_TTL_MIN=30
JWT_REFRESH_TTL_H=24

# Webhook
WEBHOOK_MAX_ATTEMPTS=3
WEBHOOK_RETRY_MINUTES=5
WEBHOOK_TIMEOUT_SECONDS=30
```

### Application Profiles
- **dev** - Development configuration
- **test** - Test configuration
- **prod** - Production configuration

## 🚀 Deployment

### Production Checklist
- [ ] Configure production database
- [ ] Set secure JWT secret
- [ ] Configure webhook URLs
- [ ] Set up monitoring
- [ ] Configure logging
- [ ] Set up backup strategy
- [ ] Configure SSL/TLS
- [ ] Set up rate limiting

### Performance Considerations
- **Database Indexing** - Optimized for common queries
- **Connection Pooling** - HikariCP configuration
- **Caching** - Redis integration (optional)
- **Pagination** - Efficient data retrieval
- **Async Processing** - Webhook delivery

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

### Code Standards
- Follow Java naming conventions
- Write comprehensive tests
- Document public APIs
- Use meaningful commit messages

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the API documentation
- Review the test cases for usage examples

## 🔄 Changelog

### Version 1.0.0
- Initial release
- Core payment processing functionality
- Merchant management system
- Settlement generation
- Webhook support
- Comprehensive testing suite

---

**Built with ❤️ using Spring Boot and modern Java technologies**