#!/usr/bin/env python3
"""
Test application integration with secret management
"""

import os
import subprocess
import tempfile
import time
from pathlib import Path

def test_application_properties_integration():
    """Test that application can load with environment variables"""
    print("Testing application properties integration...")
    
    # Set test environment variables
    test_env = os.environ.copy()
    test_env.update({
        'POSTGRES_USER': 'test_user',
        'POSTGRES_PASS': 'test_password',
        'POSTGRES_URL': 'jdbc:postgresql://localhost:5432/testdb',
        'MYSQL_USER': 'test_user',
        'MYSQL_PASS': 'test_password',
        'MYSQL_URL': 'jdbc:mysql://localhost:3306/testdb'
    })
    
    # Test that properties files can be processed with environment variables
    postgres_props = Path("src/main/resources/application-postgres.properties").read_text()
    mysql_props = Path("src/main/resources/application-mysql.properties").read_text()
    
    # Simulate environment variable substitution
    postgres_processed = postgres_props.replace("${POSTGRES_USER:}", test_env['POSTGRES_USER'])
    postgres_processed = postgres_processed.replace("${POSTGRES_PASS:}", test_env['POSTGRES_PASS'])
    
    mysql_processed = mysql_props.replace("${MYSQL_USER:}", test_env['MYSQL_USER'])
    mysql_processed = mysql_processed.replace("${MYSQL_PASS:}", test_env['MYSQL_PASS'])
    
    # Verify that placeholders were replaced
    assert "test_user" in postgres_processed, "Postgres username placeholder not replaced"
    assert "test_password" in postgres_processed, "Postgres password placeholder not replaced"
    assert "test_user" in mysql_processed, "MySQL username placeholder not replaced"
    assert "test_password" in mysql_processed, "MySQL password placeholder not replaced"
    
    print("✅ PASS: Application properties integrate properly with environment variables")

def test_docker_compose_secrets_integration():
    """Test Docker Compose secrets integration"""
    print("Testing Docker Compose secrets integration...")
    
    # Check that secret files exist
    assert Path("secrets/mysql_password.txt").exists(), "MySQL password file missing"
    assert Path("secrets/postgres_password.txt").exists(), "Postgres password file missing"
    
    # Check that secret files contain non-empty content
    mysql_password = Path("secrets/mysql_password.txt").read_text().strip()
    postgres_password = Path("secrets/postgres_password.txt").read_text().strip()
    
    assert len(mysql_password) > 0, "MySQL password file is empty"
    assert len(postgres_password) > 0, "Postgres password file is empty"
    assert mysql_password != "petclinic", "MySQL password is still default value"
    assert postgres_password != "petclinic", "Postgres password is still default value"
    
    print("✅ PASS: Docker Compose secrets integration working")

def test_kubernetes_secret_template():
    """Test that Kubernetes secret template is valid"""
    print("Testing Kubernetes secret template...")
    
    import yaml
    
    with open("k8s/db.yml", "r") as f:
        docs = list(yaml.safe_load_all(f.read()))
    
    external_secret = None
    for doc in docs:
        if doc and doc.get("kind") == "ExternalSecret":
            external_secret = doc
            break
    
    assert external_secret is not None, "ExternalSecret not found"
    
    # Check template structure
    template = external_secret["spec"]["target"]["template"]
    assert template["type"] == "servicebinding.io/postgresql", "Wrong secret type"
    
    template_data = template["data"]
    assert "username" in template_data, "Username not in template"
    assert "password" in template_data, "Password not in template"
    assert "host" in template_data, "Host not in template"
    assert "database" in template_data, "Database not in template"
    
    # Check that template uses proper references
    assert "{{ .dbUsername }}" in template_data["username"], "Username template incorrect"
    assert "{{ .dbPassword }}" in template_data["password"], "Password template incorrect"
    
    print("✅ PASS: Kubernetes secret template is valid")

def test_security_improvements_documentation():
    """Test that security improvements are documented"""
    print("Testing security improvements documentation...")
    
    # Check SECURITY_IMPROVEMENTS.md exists and has content
    security_doc = Path("SECURITY_IMPROVEMENTS.md")
    if security_doc.exists():
        content = security_doc.read_text()
        assert "secret management" in content.lower(), "Security doc should mention secret management"
        assert "hardcoded" in content.lower(), "Security doc should mention hardcoded credentials"
    
    # Check SECRET_MANAGEMENT.md has comprehensive content
    secret_mgmt_doc = Path("docs/SECRET_MANAGEMENT.md")
    content = secret_mgmt_doc.read_text()
    
    required_sections = [
        "Prerequisites",
        "Setup Steps",
        "Google Cloud Service Account",
        "Workload Identity",
        "External Secrets Operator",
        "Local Development",
        "Security Best Practices",
        "Troubleshooting"
    ]
    
    for section in required_sections:
        assert section in content, f"Missing section: {section}"
    
    print("✅ PASS: Security improvements properly documented")

def run_integration_tests():
    """Run all integration tests"""
    tests = [
        test_application_properties_integration,
        test_docker_compose_secrets_integration,
        test_kubernetes_secret_template,
        test_security_improvements_documentation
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
    print("🔍 Running application integration tests...\n")
    
    passed, failed = run_integration_tests()
    
    print(f"\n📊 Integration Test Results:")
    print(f"✅ Passed: {len(passed)}")
    print(f"❌ Failed: {len(failed)}")
    
    if failed:
        print(f"\nFailed tests:")
        for failure in failed:
            print(f"  - {failure}")
        exit(1)
    else:
        print(f"\n🎉 All integration tests passed!")
        exit(0)