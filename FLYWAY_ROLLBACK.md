# Flyway Rollback Procedures

This document describes the rollback procedures for database migrations using Flyway in the Pet Clinic application.

## Overview

Flyway does not support automatic rollbacks for versioned migrations. However, there are several strategies to handle rollbacks:

## Rollback Strategies

### 1. Forward-Only Migrations (Recommended)

Instead of rolling back, create a new migration that undoes the changes:

```bash
# If V3__Add_new_column.sql added a column, create:
# V4__Remove_new_column.sql to remove it
```

### 2. Manual Rollback Using Flyway Commands

For development environments, you can use Flyway's undo functionality (requires Flyway Teams edition):

```bash
# Undo the last migration
./mvnw flyway:undo

# Undo to a specific version
./mvnw flyway:undo -Dflyway.target=1
```

### 3. Database Backup and Restore

For critical rollbacks in production:

1. **Before deployment**: Create a database backup
2. **If rollback needed**: Restore from backup
3. **Clean Flyway history**: Reset schema history table

```sql
-- Clean flyway schema history (use with caution)
DELETE FROM flyway_schema_history WHERE version > 'target_version';
```

## Testing Rollback Procedures

### 1. Test Migration Rollback in Development

```bash
# Apply migrations
./mvnw flyway:migrate

# Create undo migration
# V3__Undo_previous_changes.sql

# Test the undo migration
./mvnw flyway:migrate
```

### 2. Validate Rollback Scripts

Run the validation tests to ensure rollback migrations are valid:

```bash
./mvnw test -Dtest=FlywayValidationTest
```

## Production Rollback Checklist

1. **Stop the application** to prevent new database connections
2. **Create a database backup** before any rollback operation
3. **Identify the target version** to rollback to
4. **Choose rollback strategy**:
   - Forward-only migration (preferred)
   - Database restore (for critical issues)
5. **Execute rollback procedure**
6. **Validate database state** after rollback
7. **Update application version** if necessary
8. **Restart application** and verify functionality

## Example Rollback Scenarios

### Scenario 1: Column Addition Rollback

**Migration V3__Add_email_column.sql:**
```sql
ALTER TABLE owners ADD COLUMN email VARCHAR(100);
```

**Rollback V4__Remove_email_column.sql:**
```sql
ALTER TABLE owners DROP COLUMN email;
```

### Scenario 2: Data Migration Rollback

**Migration V3__Update_pet_types.sql:**
```sql
UPDATE types SET name = 'canine' WHERE name = 'dog';
```

**Rollback V4__Revert_pet_types.sql:**
```sql
UPDATE types SET name = 'dog' WHERE name = 'canine';
```

## Best Practices

1. **Always test migrations and rollbacks** in development first
2. **Keep migrations small and atomic** to minimize rollback complexity
3. **Document breaking changes** and their rollback procedures
4. **Use feature flags** to reduce the need for database rollbacks
5. **Maintain database backups** before major migrations
6. **Consider blue-green deployments** for zero-downtime rollbacks

## Emergency Contacts

- Database Administrator: [Contact Info]
- DevOps Team: [Contact Info]
- Application Owner: [Contact Info]

## Monitoring and Alerts

- Database migration status: Check Flyway schema history table
- Application health: Monitor application logs and health endpoints
- Performance metrics: Monitor database performance after rollbacks