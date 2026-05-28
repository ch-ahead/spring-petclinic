#!/usr/bin/env python3
"""
Test script to verify secret management implementation
"""

import os
import yaml
import json
import subprocess
import tempfile
from pathlib import Path

def test_hardcoded_credentials_removed():
    """Test that all hardcoded credentials have been removed"""
    print("Testing hardcoded credentials removal...")
    
    # Check application properties files
    postgres_props = Path("src/main/resources/application-postgres.properties").read_text()
    mysql_props = Path("src/main/resources/application-mysql.properties").read_text()
    
    # Should not contain hardcoded values
    assert "username=petclinic" not in postgres_props, "Found hardcoded username in postgres properties"
    assert "password=petclinic" not in postgres_props, "Found hardcoded password in postgres properties"
    assert "username=petclinic" not in mysql_props, "Found hardcoded username in mysql properties"
    assert "password=petclinic" not in mysql_props, "Found hardcoded password in mysql properties"
    
    # Should use environment variables
    assert "${POSTGRES_USER:}" in postgres_props, "Missing environment variable for postgres user"
    assert "${POSTGRES_PASS:}" in postgres_props, "Missing environment variable for postgres password"
    assert "${MYSQL_USER:}" in mysql_props, "Missing environment variable for mysql user"
    assert "${MYSQL_PASS:}" in mysql_props, "Missing environment variable for mysql password"
    
    print("✅ PASS: Hardcoded credentials removed from application properties")

def test_kubernetes_secret_management():
    """Test Kubernetes secret management configuration"""
    print("Testing Kubernetes secret management...")
    
    with open("k8s/db.yml", "r") as f:
        k8s_content = f.read()
    
    # Parse YAML documents
    docs = list(yaml.safe_load_all(k8s_content))
    
    # Check for External Secrets components
    secret_store = None
    external_secret = None
    service_account = None
    deployment = None
    
    for doc in docs:
        if doc and doc.get("kind") == "SecretStore":
            secret_store = doc
        elif doc and doc.get("kind") == "ExternalSecret":
            external_secret = doc
        elif doc and doc.get("kind") == "ServiceAccount":
            service_account = doc
        elif doc and doc.get("kind") == "Deployment":
            deployment = doc
    
    # Verify SecretStore configuration
    assert secret_store is not None, "SecretStore not found"
    assert secret_store["spec"]["provider"]["gcpsm"] is not None, "Google Secret Manager provider not configured"
    assert "workloadIdentity" in secret_store["spec"]["provider"]["gcpsm"]["auth"], "Workload Identity not configured"
    
    # Verify ExternalSecret configuration
    assert external_secret is not None, "ExternalSecret not found"
    assert external_secret["spec"]["secretStoreRef"]["name"] == "gcpsm-secret-store", "Wrong secret store reference"
    assert len(external_secret["spec"]["data"]) == 2, "Should have 2 secret keys (username and password)"
    
    # Verify ServiceAccount has Workload Identity annotation
    assert service_account is not None, "ServiceAccount not found"
    annotations = service_account.get("metadata", {}).get("annotations", {})
    assert "iam.gke.io/gcp-service-account" in annotations, "Workload Identity annotation missing"
    
    # Verify Deployment uses secrets
    assert deployment is not None, "Deployment not found"
    containers = deployment["spec"]["template"]["spec"]["containers"]
    postgres_container = containers[0]
    env_vars = postgres_container["env"]
    
    # Check that environment variables reference secrets
    secret_refs = [env for env in env_vars if "valueFrom" in env and "secretKeyRef" in env["valueFrom"]]
    assert len(secret_refs) >= 3, "Should have at least 3 environment variables from secrets"
    
    print("✅ PASS: Kubernetes secret management properly configured")

def test_docker_compose_secrets():
    """Test Docker Compose secrets configuration"""
    print("Testing Docker Compose secrets...")
    
    with open("docker-compose.yml", "r") as f:
        compose_content = yaml.safe_load(f)
    
    # Check that secrets section exists
    assert "secrets" in compose_content, "Secrets section missing from docker-compose.yml"
    
    # Check that services use secrets
    mysql_service = compose_content["services"]["mysql"]
    postgres_service = compose_content["services"]["postgres"]
    
    assert "secrets" in mysql_service, "MySQL service doesn't use secrets"
    assert "secrets" in postgres_service, "Postgres service doesn't use secrets"
    
    # Check environment variables use placeholders or files
    mysql_env = mysql_service["environment"]
    postgres_env = postgres_service["environment"]
    
    # Should not have hardcoded passwords
    for env_var in mysql_env:
        if "PASSWORD" in env_var:
            assert "petclinic" not in env_var, f"Hardcoded password found in {env_var}"
    
    for env_var in postgres_env:
        if "PASSWORD" in env_var:
            assert "petclinic" not in env_var, f"Hardcoded password found in {env_var}"
    
    print("✅ PASS: Docker Compose secrets properly configured")

def test_secret_files_gitignored():
    """Test that secret files are properly gitignored"""
    print("Testing .gitignore configuration...")
    
    with open(".gitignore", "r") as f:
        gitignore_content = f.read()
    
    assert "secrets/" in gitignore_content, "secrets/ directory not in .gitignore"
    assert "*.key" in gitignore_content, "*.key files not in .gitignore"
    assert "*.pem" in gitignore_content, "*.pem files not in .gitignore"
    
    print("✅ PASS: Secret files properly gitignored")

def test_documentation_exists():
    """Test that proper documentation exists"""
    print("Testing documentation...")
    
    assert Path("docs/SECRET_MANAGEMENT.md").exists(), "Secret management documentation missing"
    assert Path("scripts/setup-secrets.sh").exists(), "Setup script missing"
    assert Path("scripts/verify-security.sh").exists(), "Verification script missing"
    
    # Check that setup script is executable
    setup_script = Path("scripts/setup-secrets.sh")
    assert os.access(setup_script, os.X_OK), "Setup script is not executable"
    
    print("✅ PASS: Documentation and scripts exist")

def test_setup_script_functionality():
    """Test the setup script functionality (dry run)"""
    print("Testing setup script functionality...")
    
    # Read the setup script to verify it has the right components
    with open("scripts/setup-secrets.sh", "r") as f:
        script_content = f.read()
    
    # Check for required components
    assert "gcloud services enable secretmanager.googleapis.com" in script_content, "Missing Secret Manager API enablement"
    assert "gcloud iam service-accounts create petclinic-gsa" in script_content, "Missing service account creation"
    assert "gcloud secrets create db-username" in script_content, "Missing username secret creation"
    assert "gcloud secrets create db-password" in script_content, "Missing password secret creation"
    assert "openssl rand -base64 32" in script_content, "Missing secure password generation"
    
    print("✅ PASS: Setup script has all required functionality")

def test_workload_identity_configuration():
    """Test Workload Identity configuration"""
    print("Testing Workload Identity configuration...")
    
    with open("k8s/db.yml", "r") as f:
        k8s_content = f.read()
    
    # Check for Workload Identity components
    assert "iam.gke.io/gcp-service-account" in k8s_content, "Workload Identity annotation missing"
    assert "workloadIdentity" in k8s_content, "Workload Identity configuration missing"
    assert "serviceAccountRef" in k8s_content, "Service account reference missing"
    
    print("✅ PASS: Workload Identity properly configured")

def run_all_tests():
    """Run all tests and return results"""
    tests = [
        test_hardcoded_credentials_removed,
        test_kubernetes_secret_management,
        test_docker_compose_secrets,
        test_secret_files_gitignored,
        test_documentation_exists,
        test_setup_script_functionality,
        test_workload_identity_configuration
    ]
    
    passed_tests = []
    failed_tests = []
    
    for test in tests:
        try:
            test()
            passed_tests.append(test.__name__)
        except Exception as e:
            failed_tests.append(f"{test.__name__}: {str(e)}")
            print(f"❌ FAIL: {test.__name__}: {str(e)}")
    
    return passed_tests, failed_tests

if __name__ == "__main__":
    print("🔍 Running comprehensive secret management tests...\n")
    
    passed, failed = run_all_tests()
    
    print(f"\n📊 Test Results:")
    print(f"✅ Passed: {len(passed)}")
    print(f"❌ Failed: {len(failed)}")
    
    if failed:
        print(f"\nFailed tests:")
        for failure in failed:
            print(f"  - {failure}")
        exit(1)
    else:
        print(f"\n🎉 All tests passed! Secret management implementation is complete.")
        exit(0)