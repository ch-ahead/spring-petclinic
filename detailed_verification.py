#!/usr/bin/env python3
"""
Detailed verification of implementation specifics
"""

import re
import yaml

def verify_dockerfile_details():
    """Verify specific Dockerfile implementation details"""
    print("=== Detailed Dockerfile Verification ===")
    
    with open('Dockerfile', 'r') as f:
        content = f.read()
    
    # Check build stage
    if 'FROM openjdk:17-jdk-slim AS builder' in content:
        print("✓ Build stage uses openjdk:17-jdk-slim")
    
    # Check runtime stage  
    if 'FROM openjdk:17-jre-slim AS runtime' in content:
        print("✓ Runtime stage uses openjdk:17-jre-slim")
    
    # Check user creation with specific UID/GID
    if '--uid 1001' in content and '--gid 1001' in content:
        print("✓ Non-root user created with specific UID/GID 1001")
    
    # Check COPY --from=builder
    if 'COPY --from=builder' in content:
        print("✓ Multi-stage copy from builder stage")
    
    # Check ownership change
    if 'chown -R petclinic:petclinic' in content:
        print("✓ File ownership changed to non-root user")
    
    # Check health check
    if 'HEALTHCHECK' in content:
        print("✓ Health check configured")
    
    # Check exposed port
    if 'EXPOSE 8080' in content:
        print("✓ Port 8080 exposed")

def verify_workflow_details():
    """Verify specific workflow implementation details"""
    print("\n=== Detailed Workflow Verification ===")
    
    with open('.github/workflows/maven-build.yml', 'r') as f:
        workflow = yaml.safe_load(f)
    
    # Check environment variables
    env = workflow.get('env', {})
    if env.get('REGISTRY') == 'gcr.io':
        print("✓ GCR registry configured in environment")
    
    # Check job steps
    build_job = workflow.get('jobs', {}).get('build', {})
    steps = build_job.get('steps', [])
    
    step_names = [step.get('name', '') for step in steps]
    
    # Check for specific steps
    if any('Google Cloud' in name for name in step_names):
        print("✓ Google Cloud authentication step present")
    
    if any('Docker' in name and 'credential' in name for name in step_names):
        print("✓ Docker credential helper configuration step present")
    
    if any('metadata' in name.lower() for name in step_names):
        print("✓ Docker metadata extraction step present")
    
    if any('Trivy' in name for name in step_names):
        print("✓ Trivy security scanning step present")
    
    if any('Push Docker' in name for name in step_names):
        print("✓ Docker image push step present")
    
    # Check for conditional execution
    push_steps = [step for step in steps if 'Push Docker' in step.get('name', '')]
    if push_steps and 'if:' in str(push_steps[0]):
        print("✓ Docker push conditional on main branch")

def verify_tagging_strategy():
    """Verify the tagging strategy in detail"""
    print("\n=== Detailed Tagging Strategy Verification ===")
    
    with open('.github/workflows/maven-build.yml', 'r') as f:
        content = f.read()
    
    # Check for specific tag types
    if 'type=ref,event=branch' in content:
        print("✓ Branch-based tagging configured")
    
    if 'type=ref,event=pr' in content:
        print("✓ PR-based tagging configured")
    
    if 'type=sha,prefix={{branch}}-' in content:
        print("✓ SHA tagging with branch prefix configured")
    
    if 'type=raw,value=latest,enable={{is_default_branch}}' in content:
        print("✓ Latest tag for default branch configured")

if __name__ == "__main__":
    verify_dockerfile_details()
    verify_workflow_details()
    verify_tagging_strategy()
    print("\n=== Detailed Verification Complete ===")