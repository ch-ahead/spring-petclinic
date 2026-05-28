#!/bin/bash

# Verification script to check that hardcoded credentials have been removed
# and secret management is properly implemented

echo "🔍 Verifying security improvements..."

# Check for hardcoded credentials in application properties
echo "Checking application properties files..."

if grep -q "spring.datasource.username=.*petclinic\|spring.datasource.password=.*petclinic" src/main/resources/application-postgres.properties; then
    echo "❌ FAIL: Found hardcoded credentials in application-postgres.properties"
    exit 1
else
    echo "✅ PASS: No hardcoded credentials in application-postgres.properties"
fi

if grep -q "spring.datasource.username=.*petclinic\|spring.datasource.password=.*petclinic" src/main/resources/application-mysql.properties; then
    echo "❌ FAIL: Found hardcoded credentials in application-mysql.properties"
    exit 1
else
    echo "✅ PASS: No hardcoded credentials in application-mysql.properties"
fi

# Check for environment variable placeholders
if grep -q "\${POSTGRES_USER:}" src/main/resources/application-postgres.properties && \
   grep -q "\${POSTGRES_PASS:}" src/main/resources/application-postgres.properties; then
    echo "✅ PASS: Postgres properties use environment variable placeholders"
else
    echo "❌ FAIL: Postgres properties missing environment variable placeholders"
    exit 1
fi

if grep -q "\${MYSQL_USER:}" src/main/resources/application-mysql.properties && \
   grep -q "\${MYSQL_PASS:}" src/main/resources/application-mysql.properties; then
    echo "✅ PASS: MySQL properties use environment variable placeholders"
else
    echo "❌ FAIL: MySQL properties missing environment variable placeholders"
    exit 1
fi

# Check Kubernetes configuration
echo "Checking Kubernetes configuration..."

if grep -q "external-secrets.io" k8s/db.yml; then
    echo "✅ PASS: Kubernetes config uses External Secrets Operator"
else
    echo "❌ FAIL: Kubernetes config missing External Secrets Operator"
    exit 1
fi

if grep -q "workloadIdentity\|iam.gke.io/gcp-service-account" k8s/db.yml; then
    echo "✅ PASS: Kubernetes config has Workload Identity configured"
else
    echo "❌ FAIL: Kubernetes config missing Workload Identity"
    exit 1
fi

if grep -q "username: \"user\"\|password: \"pass\"" k8s/db.yml; then
    echo "❌ FAIL: Found hardcoded credentials in Kubernetes config"
    exit 1
else
    echo "✅ PASS: No hardcoded credentials in Kubernetes config"
fi

# Check Docker Compose configuration
echo "Checking Docker Compose configuration..."

if grep -q "MYSQL_PASSWORD=petclinic\|POSTGRES_PASSWORD=petclinic" docker-compose.yml; then
    echo "❌ FAIL: Found hardcoded credentials in Docker Compose"
    exit 1
else
    echo "✅ PASS: No hardcoded credentials in Docker Compose"
fi

if grep -q "secrets:" docker-compose.yml; then
    echo "✅ PASS: Docker Compose uses secrets"
else
    echo "❌ FAIL: Docker Compose missing secrets configuration"
    exit 1
fi

# Check that secrets directory is gitignored
if grep -q "secrets/" .gitignore; then
    echo "✅ PASS: Secrets directory is in .gitignore"
else
    echo "❌ FAIL: Secrets directory not in .gitignore"
    exit 1
fi

# Check documentation exists
if [ -f "docs/SECRET_MANAGEMENT.md" ]; then
    echo "✅ PASS: Secret management documentation exists"
else
    echo "❌ FAIL: Secret management documentation missing"
    exit 1
fi

if [ -f "scripts/setup-secrets.sh" ] && [ -x "scripts/setup-secrets.sh" ]; then
    echo "✅ PASS: Setup script exists and is executable"
else
    echo "❌ FAIL: Setup script missing or not executable"
    exit 1
fi

echo ""
echo "🎉 All security checks passed!"
echo "✅ Hardcoded credentials have been successfully removed"
echo "✅ Secret management is properly configured"
echo "✅ Documentation and setup scripts are in place"
echo ""
echo "Next steps:"
echo "1. Run 'scripts/setup-secrets.sh' to create Google Secret Manager secrets"
echo "2. Configure Workload Identity for your Kubernetes cluster"
echo "3. Install External Secrets Operator"
echo "4. Deploy the application"