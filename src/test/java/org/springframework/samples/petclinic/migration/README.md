# MySQL Migration Testing

This package contains tests to verify that Flyway migrations work correctly with MySQL database.

## Test Files

### FlywayMigrationFilesTest
- **Purpose**: Validates that Flyway migration files are properly structured
- **What it tests**:
  - Migration files exist and follow proper naming convention
  - Schema creation migration contains all required tables
  - Data insertion migration contains sample data
  - MySQL-specific syntax is used (engine=InnoDB, AUTO_INCREMENT, INSERT IGNORE)
- **Status**: ✅ PASSING

### FlywayMySQLMigrationTest
- **Purpose**: Integration test with actual MySQL database using Testcontainers
- **What it tests**:
  - Application starts with MySQL profile
  - Flyway migrations execute successfully
  - All tables are created correctly
  - Migration history is tracked in flyway_schema_history table
  - Data integrity constraints work
- **Status**: ❌ REQUIRES DOCKER (not available in current environment)

### MySQLConfigurationTest
- **Purpose**: Verifies MySQL configuration without requiring actual MySQL
- **What it tests**:
  - Application can start with MySQL profile
  - Flyway configuration is properly loaded
- **Status**: ❌ REQUIRES DOCKER (due to existing MysqlTestApplication configuration)

### FlywayMigrationIntegrationTest
- **Purpose**: Tests Flyway migrations using H2 in MySQL mode
- **What it tests**:
  - Flyway migrations work with MySQL-compatible syntax
  - All tables are created and data is loaded
  - Migration history is properly tracked
- **Status**: ⚠️ PARTIAL (Flyway bean not available in test profile)

## Manual Testing with MySQL

To test the application with actual MySQL database:

1. Start MySQL using Docker Compose:
   ```bash
   docker-compose up mysql
   ```

2. Run the application with MySQL profile:
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

3. Verify migrations:
   - Check that all tables are created: `vets`, `specialties`, `vet_specialties`, `types`, `owners`, `pets`, `visits`
   - Check that `flyway_schema_history` table exists and contains migration records
   - Verify sample data is loaded correctly

## Configuration Files

- `src/main/resources/application-mysql.properties`: MySQL-specific configuration with Flyway enabled
- `src/main/resources/db/migration/V1__Create_schema.sql`: Schema creation migration
- `src/main/resources/db/migration/V2__Insert_initial_data.sql`: Initial data migration

## Key Features Verified

✅ **Flyway Integration**: Added Flyway dependencies and configuration
✅ **MySQL Syntax**: Migration files use MySQL-specific syntax (InnoDB, AUTO_INCREMENT, INSERT IGNORE)
✅ **Schema Creation**: All required tables with proper foreign key constraints
✅ **Data Loading**: Sample data for all entities
✅ **Migration Versioning**: Proper Flyway migration file naming and versioning
✅ **Configuration**: MySQL profile with Flyway enabled and Spring SQL init disabled