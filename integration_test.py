#!/usr/bin/env python3
"""
Integration test to verify the complete Google Secret Manager setup
"""

import yaml
import json

def test_complete_integration():
    """Test the complete integration setup"""
    print("🔍 Running integration test for Google Secret Manager setup...")
    
    # Load all YAML files
    with open('k8s/external-secrets.yml', 'r') as f:
        external_secrets_docs = list(yaml.safe_load_all(f.read()))
    
    with open('k8s/db.yml', 'r') as f:
        db_docs = list(yaml.safe_load_all(f.read()))
    
    with open('k8s/petclinic.yml', 'r') as f:
        app_docs = list(yaml.safe_load_all(f.read()))
    
    # Find key components
    external_secret = next((doc for doc in external_secrets_docs if doc and doc.get('kind') == 'ExternalSecret'), None)
    secret_store = next((doc for doc in external_secrets_docs if doc and doc.get('kind') == 'SecretStore'), None)
    db_deployment = next((doc for doc in db_docs if doc and doc.get('kind') == 'Deployment'), None)
    app_deployment = next((doc for doc in app_docs if doc and doc.get('kind') == 'Deployment'), None)
    
    # Verify the complete flow
    print("\n=== Integration Flow Verification ===")
    
    # 1. ExternalSecret creates secret from Google Secret Manager
    target_secret_name = external_secret['spec']['target']['name']
    print(f"✅ ExternalSecret creates secret: {target_secret_name}")
    
    # 2. Database deployment references the secret
    db_env_vars = db_deployment['spec']['template']['spec']['containers'][0]['env']
    db_secret_refs = [env for env in db_env_vars if env.get('valueFrom', {}).get('secretKeyRef')]
    db_secret_name = db_secret_refs[0]['valueFrom']['secretKeyRef']['name']
    
    if db_secret_name == target_secret_name:
        print(f"✅ Database deployment references correct secret: {db_secret_name}")
    else:
        print(f"❌ Secret name mismatch: DB expects {db_secret_name}, ExternalSecret creates {target_secret_name}")
        return False
    
    # 3. Application deployment mounts the secret
    app_volumes = app_deployment['spec']['template']['spec']['volumes']
    secret_volume = next((vol for vol in app_volumes if vol.get('projected', {}).get('sources')), None)
    
    if secret_volume:
        secret_sources = secret_volume['projected']['sources']
        app_secret_name = secret_sources[0]['secret']['name']
        
        if app_secret_name == target_secret_name:
            print(f"✅ Application deployment mounts correct secret: {app_secret_name}")
        else:
            print(f"❌ Secret name mismatch: App expects {app_secret_name}, ExternalSecret creates {target_secret_name}")
            return False
    
    # 4. Verify secret template includes service binding format
    template = external_secret['spec']['target']['template']
    if template.get('type') == 'servicebinding.io/postgresql':
        print("✅ Secret template uses service binding format")
    else:
        print("❌ Secret template not configured for service binding")
        return False
    
    # 5. Verify all required credential keys are mapped
    data_mappings = external_secret['spec']['data']
    mapped_keys = [item['secretKey'] for item in data_mappings]
    required_keys = ['username', 'password']
    
    if all(key in mapped_keys for key in required_keys):
        print(f"✅ All required credential keys mapped: {mapped_keys}")
    else:
        print(f"❌ Missing credential keys. Required: {required_keys}, Found: {mapped_keys}")
        return False
    
    print("\n✅ Integration test PASSED - Complete flow verified!")
    return True

if __name__ == "__main__":
    success = test_complete_integration()
    exit(0 if success else 1)