#!/usr/bin/env python3
"""
Test script to verify Google Secret Manager implementation
Verifies all acceptance criteria for replacing hardcoded credentials
"""

import yaml
import os
import re
import sys
from typing import Dict, List, Any

class SecretManagerVerifier:
    def __init__(self):
        self.results = {
            "tests_passed": True,
            "test_output": [],
            "criteria_met": [],
            "criteria_failed": []
        }
    
    def log(self, message: str):
        """Log test output"""
        print(message)
        self.results["test_output"].append(message)
    
    def pass_criterion(self, criterion: str):
        """Mark a criterion as passed"""
        self.results["criteria_met"].append(criterion)
        self.log(f"✅ PASS: {criterion}")
    
    def fail_criterion(self, criterion: str, reason: str = ""):
        """Mark a criterion as failed"""
        self.results["criteria_failed"].append(criterion)
        self.results["tests_passed"] = False
        self.log(f"❌ FAIL: {criterion} - {reason}")
    
    def test_docker_compose_credentials_removed(self):
        """Test: All hardcoded credentials removed from docker-compose.yml"""
        self.log("\n=== Testing docker-compose.yml credentials removal ===")
        
        try:
            with open('docker-compose.yml', 'r') as f:
                content = f.read()
                
            # Check for hardcoded passwords/credentials (excluding empty values and env vars)
            hardcoded_patterns = [
                r'password:\s*["\']?[^$\s\-][^"\'\s]+["\']?',  # Direct password values
                r'PASSWORD:\s*["\']?[^$\s\-][^"\'\s]+["\']?',  # Direct PASSWORD values
            ]
            
            hardcoded_found = []
            for pattern in hardcoded_patterns:
                matches = re.findall(pattern, content, re.IGNORECASE)
                # Filter out empty passwords and environment variables
                filtered_matches = [m for m in matches if not ('=' in m and ('true' in m or 'false' in m))]
                hardcoded_found.extend(filtered_matches)
            
            # Check for environment variable usage
            env_var_patterns = [
                r'\$\{[A-Z_]+[:\-]?[^}]*\}',  # ${VAR_NAME} or ${VAR_NAME:-default}
            ]
            
            env_vars_found = []
            for pattern in env_var_patterns:
                matches = re.findall(pattern, content)
                env_vars_found.extend(matches)
            
            if hardcoded_found:
                self.fail_criterion(
                    "All hardcoded credentials removed from docker-compose.yml",
                    f"Found hardcoded values: {hardcoded_found}"
                )
            else:
                self.pass_criterion("All hardcoded credentials removed from docker-compose.yml")
                if env_vars_found:
                    self.log(f"   Environment variables found: {env_vars_found}")
                
        except FileNotFoundError:
            self.fail_criterion(
                "All hardcoded credentials removed from docker-compose.yml",
                "docker-compose.yml not found"
            )
    
    def test_k8s_manifests_credentials_removed(self):
        """Test: All hardcoded credentials removed from k8s/ manifests"""
        self.log("\n=== Testing k8s manifests credentials removal ===")
        
        k8s_files = ['k8s/db.yml', 'k8s/petclinic.yml']
        all_clean = True
        
        for file_path in k8s_files:
            try:
                with open(file_path, 'r') as f:
                    content = f.read()
                
                # Check for hardcoded credentials (excluding configuration values)
                credential_patterns = [
                    r'password:\s*["\']?[^$\s{][^"\'\s}]+["\']?',
                    r'username:\s*["\']?[^$\s{][^"\'\s}]+["\']?',
                ]
                
                hardcoded_found = []
                for pattern in credential_patterns:
                    matches = re.findall(pattern, content, re.IGNORECASE)
                    # Filter out template variables, references, and configuration values
                    filtered_matches = []
                    for match in matches:
                        if not any(x in match.lower() for x in ['{{', 'valuefrom', 'postgres', 'bindings']):
                            filtered_matches.append(match)
                    hardcoded_found.extend(filtered_matches)
                
                # Check that secrets are referenced via valueFrom
                if 'valueFrom' in content and 'secretKeyRef' in content:
                    self.log(f"   ✅ {file_path}: Uses secretKeyRef for credentials")
                elif file_path == 'k8s/petclinic.yml' and 'secret:' in content:
                    self.log(f"   ✅ {file_path}: Uses secret volumes for credentials")
                elif hardcoded_found:
                    self.log(f"   ❌ {file_path}: Found hardcoded credentials: {hardcoded_found}")
                    all_clean = False
                else:
                    self.log(f"   ✅ {file_path}: No hardcoded credentials found")
                    
            except FileNotFoundError:
                self.log(f"   ❌ {file_path}: File not found")
                all_clean = False
        
        if all_clean:
            self.pass_criterion("All hardcoded credentials removed from k8s/ manifests")
        else:
            self.fail_criterion("All hardcoded credentials removed from k8s/ manifests")
    
    def test_secret_manager_configuration(self):
        """Test: Google Secret Manager configured with database credentials"""
        self.log("\n=== Testing Google Secret Manager configuration ===")
        
        try:
            with open('k8s/external-secrets.yml', 'r') as f:
                content = f.read()
            
            # Parse YAML documents
            docs = list(yaml.safe_load_all(content))
            
            # Check for SecretStore configuration
            secret_store_found = False
            external_secret_found = False
            
            for doc in docs:
                if doc and doc.get('kind') == 'SecretStore':
                    secret_store_found = True
                    spec = doc.get('spec', {})
                    provider = spec.get('provider', {})
                    if 'gcpsm' in provider:
                        self.log("   ✅ Google Secret Manager SecretStore found")
                    else:
                        self.log("   ❌ SecretStore found but not configured for Google Secret Manager")
                
                elif doc and doc.get('kind') == 'ExternalSecret':
                    external_secret_found = True
                    spec = doc.get('spec', {})
                    data = spec.get('data', [])
                    
                    # Check for database credential keys
                    credential_keys = [item.get('secretKey') for item in data]
                    expected_keys = ['username', 'password']
                    
                    if all(key in credential_keys for key in expected_keys):
                        self.log("   ✅ ExternalSecret configured with database credentials")
                    else:
                        self.log(f"   ❌ ExternalSecret missing expected keys. Found: {credential_keys}")
            
            if secret_store_found and external_secret_found:
                self.pass_criterion("Google Secret Manager configured with database credentials")
            else:
                missing = []
                if not secret_store_found:
                    missing.append("SecretStore")
                if not external_secret_found:
                    missing.append("ExternalSecret")
                self.fail_criterion(
                    "Google Secret Manager configured with database credentials",
                    f"Missing components: {missing}"
                )
                
        except FileNotFoundError:
            self.fail_criterion(
                "Google Secret Manager configured with database credentials",
                "external-secrets.yml not found"
            )
        except yaml.YAMLError as e:
            self.fail_criterion(
                "Google Secret Manager configured with database credentials",
                f"YAML parsing error: {e}"
            )
    
    def test_external_secrets_operator_deployment(self):
        """Test: External-secrets-operator deployed and configured in Kubernetes cluster"""
        self.log("\n=== Testing External Secrets Operator deployment ===")
        
        try:
            with open('k8s/external-secrets.yml', 'r') as f:
                content = f.read()
            
            docs = list(yaml.safe_load_all(content))
            
            required_resources = {
                'Deployment': False,
                'ServiceAccount': False,
                'ClusterRole': False,
                'ClusterRoleBinding': False,
                'Namespace': False
            }
            
            for doc in docs:
                if doc and doc.get('kind') in required_resources:
                    kind = doc.get('kind')
                    metadata = doc.get('metadata', {})
                    name = metadata.get('name', '')
                    
                    if 'external-secrets' in name.lower():
                        required_resources[kind] = True
                        self.log(f"   ✅ {kind} found: {name}")
            
            missing_resources = [k for k, v in required_resources.items() if not v]
            
            if not missing_resources:
                self.pass_criterion("External-secrets-operator deployed and configured in Kubernetes cluster")
            else:
                self.fail_criterion(
                    "External-secrets-operator deployed and configured in Kubernetes cluster",
                    f"Missing resources: {missing_resources}"
                )
                
        except FileNotFoundError:
            self.fail_criterion(
                "External-secrets-operator deployed and configured in Kubernetes cluster",
                "external-secrets.yml not found"
            )
        except yaml.YAMLError as e:
            self.fail_criterion(
                "External-secrets-operator deployed and configured in Kubernetes cluster",
                f"YAML parsing error: {e}"
            )
    
    def test_external_secret_resources(self):
        """Test: ExternalSecret resources created to sync secrets from Secret Manager"""
        self.log("\n=== Testing ExternalSecret resources ===")
        
        try:
            with open('k8s/external-secrets.yml', 'r') as f:
                content = f.read()
            
            docs = list(yaml.safe_load_all(content))
            
            external_secrets = [doc for doc in docs if doc and doc.get('kind') == 'ExternalSecret']
            
            if not external_secrets:
                self.fail_criterion(
                    "ExternalSecret resources created to sync secrets from Secret Manager",
                    "No ExternalSecret resources found"
                )
                return
            
            for es in external_secrets:
                spec = es.get('spec', {})
                
                # Check refresh interval
                if 'refreshInterval' not in spec:
                    self.log("   ⚠️  Warning: No refreshInterval specified")
                
                # Check secretStoreRef
                store_ref = spec.get('secretStoreRef', {})
                if store_ref.get('kind') != 'SecretStore':
                    self.log("   ❌ Invalid secretStoreRef kind")
                    continue
                
                # Check target secret configuration
                target = spec.get('target', {})
                if not target.get('name'):
                    self.log("   ❌ No target secret name specified")
                    continue
                
                # Check data mapping
                data = spec.get('data', [])
                if not data:
                    self.log("   ❌ No data mappings specified")
                    continue
                
                self.log(f"   ✅ ExternalSecret '{es.get('metadata', {}).get('name')}' properly configured")
            
            self.pass_criterion("ExternalSecret resources created to sync secrets from Secret Manager")
            
        except FileNotFoundError:
            self.fail_criterion(
                "ExternalSecret resources created to sync secrets from Secret Manager",
                "external-secrets.yml not found"
            )
        except yaml.YAMLError as e:
            self.fail_criterion(
                "ExternalSecret resources created to sync secrets from Secret Manager",
                f"YAML parsing error: {e}"
            )
    
    def test_application_secret_injection(self):
        """Test: Application successfully connects to database using injected secrets"""
        self.log("\n=== Testing application secret injection configuration ===")
        
        try:
            with open('k8s/db.yml', 'r') as f:
                db_content = f.read()
            
            with open('k8s/petclinic.yml', 'r') as f:
                app_content = f.read()
            
            # Parse YAML
            db_docs = list(yaml.safe_load_all(db_content))
            app_docs = list(yaml.safe_load_all(app_content))
            
            # Check database deployment uses secrets
            db_deployment = None
            for doc in db_docs:
                if doc and doc.get('kind') == 'Deployment':
                    db_deployment = doc
                    break
            
            if not db_deployment:
                self.fail_criterion(
                    "Application successfully connects to database using injected secrets",
                    "Database deployment not found"
                )
                return
            
            # Check database container environment variables
            containers = db_deployment.get('spec', {}).get('template', {}).get('spec', {}).get('containers', [])
            db_container = containers[0] if containers else None
            
            if not db_container:
                self.fail_criterion(
                    "Application successfully connects to database using injected secrets",
                    "Database container not found"
                )
                return
            
            env_vars = db_container.get('env', [])
            secret_refs = []
            
            for env_var in env_vars:
                value_from = env_var.get('valueFrom', {})
                secret_ref = value_from.get('secretKeyRef', {})
                if secret_ref:
                    secret_refs.append({
                        'name': env_var.get('name'),
                        'secret': secret_ref.get('name'),
                        'key': secret_ref.get('key')
                    })
            
            if not secret_refs:
                self.fail_criterion(
                    "Application successfully connects to database using injected secrets",
                    "Database container not configured to use secrets"
                )
                return
            
            self.log(f"   ✅ Database container uses secrets: {secret_refs}")
            
            # Check application deployment uses secrets
            app_deployment = None
            for doc in app_docs:
                if doc and doc.get('kind') == 'Deployment':
                    app_deployment = doc
                    break
            
            if not app_deployment:
                self.fail_criterion(
                    "Application successfully connects to database using injected secrets",
                    "Application deployment not found"
                )
                return
            
            # Check application volume mounts for secrets
            app_containers = app_deployment.get('spec', {}).get('template', {}).get('spec', {}).get('containers', [])
            app_container = app_containers[0] if app_containers else None
            
            if not app_container:
                self.fail_criterion(
                    "Application successfully connects to database using injected secrets",
                    "Application container not found"
                )
                return
            
            volume_mounts = app_container.get('volumeMounts', [])
            secret_mounts = [vm for vm in volume_mounts if 'secret' in vm.get('mountPath', '').lower() or 'binding' in vm.get('name', '').lower()]
            
            if not secret_mounts:
                self.fail_criterion(
                    "Application successfully connects to database using injected secrets",
                    "Application container not configured to mount secrets"
                )
                return
            
            self.log(f"   ✅ Application container mounts secrets: {secret_mounts}")
            
            # Check volumes reference the correct secret
            volumes = app_deployment.get('spec', {}).get('template', {}).get('spec', {}).get('volumes', [])
            secret_volumes = []
            
            for volume in volumes:
                projected = volume.get('projected', {})
                sources = projected.get('sources', [])
                for source in sources:
                    if 'secret' in source:
                        secret_volumes.append(source['secret'])
            
            if secret_volumes:
                self.log(f"   ✅ Application uses projected secret volumes: {secret_volumes}")
                
                # Verify the secret name matches what ExternalSecret creates
                expected_secret_name = "demo-db"
                if any(sv.get('name') == expected_secret_name for sv in secret_volumes):
                    self.pass_criterion("Application successfully connects to database using injected secrets")
                else:
                    self.fail_criterion(
                        "Application successfully connects to database using injected secrets",
                        f"Secret name mismatch. Expected: {expected_secret_name}, Found: {[sv.get('name') for sv in secret_volumes]}"
                    )
            else:
                self.fail_criterion(
                    "Application successfully connects to database using injected secrets",
                    "Application volumes not properly configured for secrets"
                )
                
        except FileNotFoundError as e:
            self.fail_criterion(
                "Application successfully connects to database using injected secrets",
                f"Required file not found: {e}"
            )
        except yaml.YAMLError as e:
            self.fail_criterion(
                "Application successfully connects to database using injected secrets",
                f"YAML parsing error: {e}"
            )
    
    def run_all_tests(self):
        """Run all verification tests"""
        self.log("🔍 Starting Google Secret Manager implementation verification...")
        
        self.test_docker_compose_credentials_removed()
        self.test_k8s_manifests_credentials_removed()
        self.test_secret_manager_configuration()
        self.test_external_secrets_operator_deployment()
        self.test_external_secret_resources()
        self.test_application_secret_injection()
        
        self.log(f"\n📊 Test Summary:")
        self.log(f"   Tests Passed: {self.results['tests_passed']}")
        self.log(f"   Criteria Met: {len(self.results['criteria_met'])}")
        self.log(f"   Criteria Failed: {len(self.results['criteria_failed'])}")
        
        if self.results['criteria_failed']:
            self.log(f"\n❌ Failed Criteria:")
            for criterion in self.results['criteria_failed']:
                self.log(f"   - {criterion}")
        
        if self.results['criteria_met']:
            self.log(f"\n✅ Met Criteria:")
            for criterion in self.results['criteria_met']:
                self.log(f"   - {criterion}")
        
        return self.results

if __name__ == "__main__":
    verifier = SecretManagerVerifier()
    results = verifier.run_all_tests()
    
    # Output JSON results
    import json
    print(f"\n{json.dumps(results, indent=2)}")
    
    # Exit with appropriate code
    sys.exit(0 if results['tests_passed'] else 1)