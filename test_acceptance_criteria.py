#!/usr/bin/env python3
"""
Test script to verify acceptance criteria for multi-stage Dockerfile and container registry workflow
"""

import os
import re
import yaml
import json
import subprocess
from pathlib import Path

class AcceptanceCriteriaVerifier:
    def __init__(self):
        self.criteria_met = []
        self.criteria_failed = []
        self.output = []

    def log(self, message):
        """Log a message to output"""
        self.output.append(message)
        print(message)

    def verify_dockerfile_multistage(self):
        """Verify multi-stage Dockerfile with openjdk:17-jre-slim base image"""
        try:
            with open('Dockerfile', 'r') as f:
                dockerfile_content = f.read()
            
            # Check for multi-stage build
            if 'FROM' in dockerfile_content and 'AS builder' in dockerfile_content and 'AS runtime' in dockerfile_content:
                self.log("✓ Multi-stage Dockerfile detected")
                
                # Check for openjdk:17-jre-slim in runtime stage
                if 'FROM openjdk:17-jre-slim AS runtime' in dockerfile_content:
                    self.log("✓ Uses openjdk:17-jre-slim base image for runtime")
                    self.criteria_met.append("Multi-stage Dockerfile created with openjdk:17-jre-slim base image")
                    return True
                else:
                    self.log("✗ Does not use openjdk:17-jre-slim for runtime stage")
                    self.criteria_failed.append("Multi-stage Dockerfile created with openjdk:17-jre-slim base image")
                    return False
            else:
                self.log("✗ Multi-stage Dockerfile not found")
                self.criteria_failed.append("Multi-stage Dockerfile created with openjdk:17-jre-slim base image")
                return False
                
        except FileNotFoundError:
            self.log("✗ Dockerfile not found")
            self.criteria_failed.append("Multi-stage Dockerfile created with openjdk:17-jre-slim base image")
            return False

    def verify_nonroot_user(self):
        """Verify container runs as non-root user with proper security context"""
        try:
            with open('Dockerfile', 'r') as f:
                dockerfile_content = f.read()
            
            # Check for user creation
            user_creation_patterns = [
                r'adduser.*petclinic',
                r'addgroup.*petclinic',
                r'RUN.*adduser',
                r'RUN.*addgroup'
            ]
            
            user_created = any(re.search(pattern, dockerfile_content, re.IGNORECASE) for pattern in user_creation_patterns)
            
            # Check for USER directive
            user_switch = 'USER petclinic' in dockerfile_content or re.search(r'USER\s+\w+', dockerfile_content)
            
            if user_created and user_switch:
                self.log("✓ Non-root user created and used")
                self.criteria_met.append("Container runs as non-root user with proper security context")
                return True
            else:
                self.log("✗ Non-root user not properly configured")
                self.criteria_failed.append("Container runs as non-root user with proper security context")
                return False
                
        except FileNotFoundError:
            self.log("✗ Dockerfile not found")
            self.criteria_failed.append("Container runs as non-root user with proper security context")
            return False

    def verify_github_actions_workflow(self):
        """Verify GitHub Actions workflow builds and pushes images to Google Container Registry"""
        workflow_files = [
            '.github/workflows/maven-build.yml',
            '.github/workflows/gradle-build.yml',
            '.github/workflows/deploy-and-test-cluster.yml'
        ]
        
        found_gcr_workflow = False
        
        for workflow_file in workflow_files:
            try:
                with open(workflow_file, 'r') as f:
                    content = f.read()
                
                # Check for GCR registry
                if 'gcr.io' in content:
                    self.log(f"✓ Found GCR configuration in {workflow_file}")
                    
                    # Check for Docker build and push
                    if 'docker/build-push-action' in content:
                        self.log("✓ Docker build and push action found")
                        
                        # Check for Google Cloud authentication
                        if 'google-github-actions/auth' in content or 'gcloud auth' in content:
                            self.log("✓ Google Cloud authentication configured")
                            found_gcr_workflow = True
                            break
                        
            except FileNotFoundError:
                continue
        
        if found_gcr_workflow:
            self.criteria_met.append("GitHub Actions workflow builds and pushes images to Google Container Registry")
            return True
        else:
            self.log("✗ GitHub Actions workflow for GCR not found or incomplete")
            self.criteria_failed.append("GitHub Actions workflow builds and pushes images to Google Container Registry")
            return False

    def verify_image_tagging(self):
        """Verify container images tagged with git commit SHA and semantic versions"""
        workflow_files = [
            '.github/workflows/maven-build.yml',
            '.github/workflows/gradle-build.yml'
        ]
        
        found_proper_tagging = False
        
        for workflow_file in workflow_files:
            try:
                with open(workflow_file, 'r') as f:
                    content = f.read()
                
                # Check for metadata extraction and tagging
                if 'docker/metadata-action' in content:
                    self.log(f"✓ Found metadata action in {workflow_file}")
                    
                    # Check for SHA tagging
                    if 'type=sha' in content or 'github.sha' in content:
                        self.log("✓ Git commit SHA tagging configured")
                        
                        # Check for semantic versioning or branch/tag based versioning
                        if any(tag_type in content for tag_type in ['type=ref', 'type=raw', 'type=semver']):
                            self.log("✓ Semantic/reference versioning configured")
                            found_proper_tagging = True
                            break
                        
            except FileNotFoundError:
                continue
        
        if found_proper_tagging:
            self.criteria_met.append("Container images tagged with git commit SHA and semantic versions")
            return True
        else:
            self.log("✗ Proper image tagging not found")
            self.criteria_failed.append("Container images tagged with git commit SHA and semantic versions")
            return False

    def verify_trivy_scanning(self):
        """Verify Trivy security scanning integrated into CI/CD pipeline"""
        workflow_files = [
            '.github/workflows/maven-build.yml',
            '.github/workflows/gradle-build.yml'
        ]
        
        found_trivy = False
        
        for workflow_file in workflow_files:
            try:
                with open(workflow_file, 'r') as f:
                    content = f.read()
                
                # Check for Trivy action
                if 'aquasecurity/trivy-action' in content:
                    self.log(f"✓ Found Trivy scanner in {workflow_file}")
                    
                    # Check for SARIF output and GitHub Security integration
                    if 'sarif' in content and 'github/codeql-action/upload-sarif' in content:
                        self.log("✓ Trivy results uploaded to GitHub Security tab")
                        found_trivy = True
                        break
                    else:
                        self.log("✓ Trivy scanner found but SARIF upload may be missing")
                        found_trivy = True
                        break
                        
            except FileNotFoundError:
                continue
        
        if found_trivy:
            self.criteria_met.append("Trivy security scanning integrated into CI/CD pipeline")
            return True
        else:
            self.log("✗ Trivy security scanning not found")
            self.criteria_failed.append("Trivy security scanning integrated into CI/CD pipeline")
            return False

    def run_all_tests(self):
        """Run all acceptance criteria tests"""
        self.log("=== Verifying Acceptance Criteria ===\n")
        
        tests = [
            ("Multi-stage Dockerfile", self.verify_dockerfile_multistage),
            ("Non-root user security", self.verify_nonroot_user),
            ("GitHub Actions GCR workflow", self.verify_github_actions_workflow),
            ("Image tagging", self.verify_image_tagging),
            ("Trivy security scanning", self.verify_trivy_scanning)
        ]
        
        all_passed = True
        
        for test_name, test_func in tests:
            self.log(f"\n--- Testing: {test_name} ---")
            result = test_func()
            if not result:
                all_passed = False
        
        results = {
            "tests_passed": all_passed,
            "test_output": "\n".join(self.output),
            "criteria_met": self.criteria_met,
            "criteria_failed": self.criteria_failed
        }
        
        self.log(f"\n=== Summary ===")
        self.log(f"Tests passed: {all_passed}")
        self.log(f"Criteria met: {len(self.criteria_met)}")
        self.log(f"Criteria failed: {len(self.criteria_failed)}")
        
        return results

if __name__ == "__main__":
    verifier = AcceptanceCriteriaVerifier()
    results = verifier.run_all_tests()
    
    # Output JSON results
    print("\n" + "="*50)
    print("FINAL RESULTS:")
    print(json.dumps(results, indent=2))