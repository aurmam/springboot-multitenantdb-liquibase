# Multi-Database Spring Boot Application

A production-ready Spring Boot 4.0.1 application demonstrating best practices for managing multiple PostgreSQL databases with independent JPA configurations, Liquibase schema management, and scheduled tasks.

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
- [Database Setup](#database-setup)
- [Project Structure](#project-structure)
- [Key Features](#key-features)
- [Development](#development)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)

## 🎯 Overview

This application demonstrates how to efficiently manage multiple independent PostgreSQL databases in a single Spring Boot application using:

- **Spring @Configuration** for clean database configuration
- **Multiple EntityManagerFactories** for database isolation
- **Liquibase** for automated schema versioning and migration
- **HikariCP** for optimized connection pooling
- **Scheduled Tasks** with database persistence
- **Spring Data JPA** with separate repositories per database

### Supported Databases

- **audit_db**: Stores audit trails, job history, and operational logs
- **master_db**: Stores product information and business data

## 🏗️ Architecture

### Multi-Database Configuration Strategy

The application uses a **configuration pattern** with dedicated configuration classes for each database:

```
AuditDBConfiguration / MasterDBConfiguration (Spring @Configuration)
    ↓
DatabaseConfigurer (Facade)
    ↓
┌───────────────────────┬──────────────────┬──────────────────┐
│  DataSourceFactory    │  EMF Factory     │  Liquibase Factory│
└───────────────────────┴──────────────────┴──────────────────┘
    ↓                       ↓                    ↓
HikariDataSource    EntityManagerFactory   SpringLiquibase
```

### Key Components

1. **DatabaseConfigurer** - Facade that delegates to specialized factories
2. **DataSourceFactory** - Creates and configures HikariCP datasources
3. **LocalContainerEntityManagerFactory** - Creates JPA entity manager factories
4. **SpringLiquibaseFactory** - Creates and configures Liquibase instances
5. **Configuration Classes** - Database-specific Spring configurations (AuditDBConfiguration, MasterDBConfiguration)

## 📦 Prerequisites

### Required

- **Java 21+** (LTS version)
- **PostgreSQL 13+**
- **Gradle 8.x** (included with wrapper)
- **Git**

### Optional

- **Docker** (for PostgreSQL container)
- **IDE**: IntelliJ IDEA, Eclipse, or VS Code
- **Liquibase CLI** (for manual migrations)

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd databases
```

### 2. Create PostgreSQL Databases

```bash
# As PostgreSQL superuser
psql -U postgres << EOF
-- Create audit database
CREATE DATABASE auditdb;
CREATE USER audit_user WITH PASSWORD 'audit_password';
GRANT ALL PRIVILEGES ON DATABASE auditdb TO audit_user;

-- Create master database
CREATE DATABASE masterdb;
CREATE USER master_user WITH PASSWORD 'master_password';
GRANT ALL PRIVILEGES ON DATABASE masterdb TO master_user;

-- Grant schema permissions
\c auditdb
GRANT ALL ON SCHEMA public TO audit_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO audit_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO audit_user;

\c masterdb
GRANT ALL ON SCHEMA public TO master_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO master_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO master_user;
EOF
```

### 3. Build the Application

```bash
./gradlew clean build
```

### 4. Run the Application

```bash
./gradlew bootRun
```

The application will:
- ✅ Start on port 8080
- ✅ Run Liquibase migrations for both databases
- ✅ Create necessary tables and sequences
- ✅ Initialize scheduled tasks
- ✅ Be ready to accept requests

### 5. Verify Application Health

```bash
# Application is running
curl http://localhost:8080/actuator/health

# Expected response (if actuator enabled)
{"status":"UP"}
```

## 🔧 Configuration

### application.yaml Structure

```yaml
spring:
  application:
    name: multiple-databases
  
  # Database 1: Audit Database
  auditdb:
    datasource:
      url: jdbc:postgresql://localhost:5432/auditdb
      username: audit_user
      password: audit_password
      hikari:
        pool-name: audit-pool
        maximum-pool-size: 5
        minimum-idle: 2
    jpa:
      properties:
        hibernate.hbm2ddl.auto: validate
    liquibase:
      change-log: classpath:db/audit-database/db.changelog.yaml
      enabled: true
    packages-to-scan: lt.aurmam.tutorial.databases.entity.audit
  
  # Database 2: Master Database
  masterdb:
    datasource:
      url: jdbc:postgresql://localhost:5432/masterdb
      username: master_user
      password: master_password
      hikari:
        pool-name: master-pool
        maximum-pool-size: 10
        minimum-idle: 2
    jpa:
      properties:
        hibernate.hbm2ddl.auto: validate
    liquibase:
      change-log: classpath:db/master-database/db.changelog.yaml
      enabled: true
    packages-to-scan: lt.aurmam.tutorial.databases.entity.master
```

### Environment Variables

For production, set these environment variables:

```bash
# Audit Database
export AUDIT_DB_URL=jdbc:postgresql://prod-auditdb:5432/auditdb
export AUDIT_DB_USER=audit_user
export AUDIT_DB_PASSWORD=secure_password

# Master Database
export MASTER_DB_URL=jdbc:postgresql://prod-masterdb:5432/masterdb
export MASTER_DB_USER=master_user
export MASTER_DB_PASSWORD=secure_password

# Liquibase users (optional)
export USERS_DB_LIQUIBASE_USER=liquibase_user
export USERS_DB_LIQUIBASE_PASSWORD=liquibase_password
```

## 🗄️ Database Setup

### Initial Setup with Docker (Optional)

```bash
docker run --name postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:16

# Then run the database creation script above
```

### Liquibase Migrations

Liquibase automatically runs on application startup. Each database has its own changelog:

- **Audit DB**: `src/main/resources/db/audit-database/db.changelog.yaml`
- **Master DB**: `src/main/resources/db/master-database/db.changelog.yaml`

#### Adding New Migrations

1. Create a new changelog file:
```bash
# For audit database
touch src/main/resources/db/audit-database/changelog/v0004-your-migration.yaml

# For master database
touch src/main/resources/db/master-database/changelog/v0004-your-migration.yaml
```

2. Define your changes:
```yaml
databaseChangeLog:
  - changeSet:
      id: add-new-column
      author: your-name
      changes:
        - addColumn:
            tableName: your_table
            columns:
              - column:
                  name: new_column
                  type: varchar(255)
```

3. Include in the main changelog:
```yaml
databaseChangeLog:
    - include:
        file: changelog/v0004-your-migration.yaml
        relativeToChangelogFile: true
```

## 📁 Project Structure

```
databases/
├── src/
│   ├── main/
│   │   ├── java/lt/aurmam/tutorial/databases/
│   │   │   ├── DatabasesApplication.java           # Main entry point
│   │   │   ├── config/
│   │   │   │   └── db/
│   │   │   │       ├── DatabaseConfig.java         # Interface
│   │   │   │       ├── DatabaseConfigurer.java     # Facade
│   │   │   │       ├── DataSourceFactory.java      # DataSource creation
│   │   │   │       ├── HikariCPConfig.java         # Hikari properties
│   │   │   │       ├── LocalContainerEntityManagerFactory.java
│   │   │   │       ├── SpringLiquibaseFactory.java
│   │   │   │       ├── EntityManagerFactoryBuilderConfig.java
│   │   │   │       ├── auditdb/
│   │   │   │       │   ├── AuditDBConfiguration.java
│   │   │   │       │   └── *Properties.java        # Configuration properties
│   │   │   │       └── masterdb/
│   │   │   │           ├── MasterDBConfiguration.java
│   │   │   │           └── *Properties.java
│   │   │   ├── controller/                          # REST endpoints
│   │   │   ├── entity/
│   │   │   │   ├── audit/                          # Audit database entities
│   │   │   │   └── master/                         # Master database entities
│   │   │   ├── repository/
│   │   │   │   ├── audit/                          # Audit database repositories
│   │   │   │   └── master/                         # Master database repositories
│   │   │   └── service/                             # Business logic
│   │   └── resources/
│   │       ├── application.yaml                     # Configuration
│   │       └── db/
│   │           ├── audit-database/
│   │           │   ├── db.changelog.yaml           # Root changelog
│   │           │   └── changelog/
│   │           │       ├── v0001-*.yaml
│   │           │       └── v0002-*.yaml
│   │           └── master-database/
│   │               ├── db.changelog.yaml
│   │               └── changelog/
│   │                   ├── v0001-*.yaml
│   │                   └── v0002-*.yaml
│   └── test/                                        # Unit and integration tests
├── gradle/                                          # Gradle wrapper
├── build.gradle                                     # Dependencies and plugins
├── settings.gradle                                  # Gradle settings
├── docker-compose.yaml                             # Docker Compose configuration
└── README.md                                        # This file
```

## ✨ Key Features

### 1. Clean Configuration Pattern

Dedicated configuration classes for each database with Spring's @Configuration:

```java
@Configuration
@EnableJpaRepositories(
    basePackages = "lt.aurmam.tutorial.databases.repository.audit",
    entityManagerFactoryRef = "auditDBEntityManagerFactory",
    transactionManagerRef = "auditDBTransactionManager")
public class AuditDBConfiguration {
    
    @Bean
    public DatabaseConfigurer auditDBConfigurer(...) {
        return new DatabaseConfigurer("auditdb", dataSourceProps, jpaProps, 
                                     liquibaseProps, packagesToScan, emfBuilder);
    }
    // ... bean definitions
}
```

### 2. Independent Database Management

Each database has:
- ✅ Separate DataSource with HikariCP pooling
- ✅ Independent EntityManager
- ✅ Own TransactionManager
- ✅ Isolated Liquibase migrations
- ✅ Dedicated repositories

### 3. HikariCP Connection Pooling

Optimized database connections:

```yaml
hikari:
  pool-name: audit-pool
  maximum-pool-size: 5        # Max connections
  minimum-idle: 2             # Min idle connections
  idle-timeout: 30000         # 30 seconds
  max-lifetime: 600000        # 10 minutes
  connection-timeout: 20000   # 20 seconds
```

### 4. Liquibase Schema Management

Automated, version-controlled database migrations:
- Tracks all schema changes
- Supports rollback
- Database-agnostic changelog format
- Separate changelogs per database

### 5. Scheduled Tasks with Audit Trail

Job execution tracking with automatic rollback on failure:

```java
@Component
@Scheduled(cron = "0 */1 * ? * *")  // Every minute
public class PostFetchScheduler {
    void fetchPosts() {
        JobHistory audit = jobHistoryService.recordStart("fetchPosts");
        try {
            postFetchService.fetchPosts();
            jobHistoryService.recordSuccess(audit.getId());
        } catch (Exception e) {
            jobHistoryService.recordFailure(audit.getId(), e.getMessage());
        }
    }
}
```

### 6. Transaction Manager Isolation

Explicit transaction manager specification:

```java
@Service
public class AuditService {
    
    @Transactional(transactionManager = "auditDBTransactionManager")
    public void recordEvent(String event) {
        // Transactions use audit database
    }
}

@Service
public class ProductService {
    
    @Transactional(transactionManager = "masterDBTransactionManager")
    public Product createProduct(String name) {
        // Transactions use master database
    }
}
```

## 🛠️ Development

### Building the Project

```bash
# Clean build
./gradlew clean build

# Build without tests
./gradlew build -x test

# Build with specific profile
./gradlew build -Dspring.profiles.active=dev
```

### Running Tests

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests *JobHistoryServiceTest

# Run with coverage
./gradlew test --info
```

### Development Mode

```bash
# Run with DevTools hot reload
./gradlew bootRun

# Run with specific profile
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### Debugging

Enable debug logging:

```yaml
logging:
  level:
    root: INFO
    lt.aurmam.tutorial.databases: DEBUG
    liquibase: DEBUG
    org.hibernate.SQL: DEBUG
    org.springframework.orm.jpa: DEBUG
```

## 🐛 Troubleshooting

### Issue: PostgreSQL Permission Denied

**Error**: `ERROR: permission denied for schema public`

**Solution**:
```bash
psql -U postgres -d auditdb << EOF
GRANT ALL ON SCHEMA public TO audit_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO audit_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO audit_user;
EOF
```

### Issue: No Unique Bean Definition Exception

**Error**: `No qualifying bean of type 'TransactionManager' available: expected single matching bean but found 2`

**Solution**: Always specify transaction manager in `@Transactional`:

```java
@Transactional(transactionManager = "auditDBTransactionManager")
public void method() { ... }
```

### Issue: Liquibase Already Ran

**Error**: When running migrations manually, Liquibase says changes already executed

**Solution**: Liquibase tracks executed changes in `databasechangelog` table. To re-run:

```sql
-- Reset Liquibase tracking (use with caution!)
DELETE FROM databasechangelog WHERE filename = 'changelog/v0001-*.yaml';
DELETE FROM databasechangeloglock;
```

### Issue: Job History ID Not Auto-Incrementing

**Error**: `null value in column "id" violates not-null constraint`

**Solution**: Ensure ID column has AUTOINCREMENT:

```sql
ALTER TABLE job_history ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY;
```

## 📊 Monitoring

### Health Checks

If Actuator is enabled:

```bash
curl http://localhost:8080/actuator/health
```

### Database Status

Check Liquibase execution:

```sql
SELECT * FROM databasechangelog;
SELECT * FROM databasechangeloglock;
```

## 🚀 Deployment

### Production Checklist

- [ ] Set secure database passwords via environment variables
- [ ] Configure connection pool sizes based on workload
- [ ] Enable SSL for database connections
- [ ] Set up database backups
- [ ] Configure monitoring and logging
- [ ] Test failover scenarios
- [ ] Document custom changes to schemas
- [ ] Plan rollback procedures

### Docker Deployment

```bash
docker build -t multidatabase-app:latest .
docker run -e AUDIT_DB_URL=... -p 8080:8080 multidatabase-app:latest
```

### Kubernetes Deployment

See `docker-compose.yaml` for reference on environment configuration.

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Liquibase Documentation](https://docs.liquibase.com)
- [HikariCP Configuration](https://github.com/brettwooldridge/HikariCP/wiki)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)

## 🤝 Contributing

To add a new database:

1. **Create property classes** in `config/db/newdb/`:
   - `NewDBDataSourceProperties.java`
   - `NewDBJpaProperties.java`
   - `NewDBLiquibaseProperties.java`
   - `NewDBLiquibaseDataSourceProperties.java`

2. **Create configuration class** `NewDBConfiguration.java`:
   - Follow the pattern from AuditDBConfiguration and MasterDBConfiguration
   - Configure repositories and transaction manager
   - Use DatabaseConfigurer for bean creation

3. **Add to application.yaml**:
   ```yaml
   spring:
     newdb:
       datasource: { ... }
       jpa: { ... }
       liquibase: { ... }
       packages-to-scan: { ... }
   ```

4. **Create entity and repository packages**:
   - `entity/newdb/`
   - `repository/newdb/`

5. **Create Liquibase changelogs** in `resources/db/newdb-database/changelog/`

## 📝 License

This project is part of a tutorial series on multi-database Spring Boot applications.

## ✉️ Support

For issues or questions:
1. Check the [Troubleshooting](#troubleshooting) section
2. Review application logs
3. Check database permissions and connectivity
4. Verify configuration in `application.yaml`

---

**Built with ❤️ using Spring Boot 4.0.1, Java 21, and PostgreSQL**

Last Updated: January 4, 2026

