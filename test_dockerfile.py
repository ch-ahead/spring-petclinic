#!/usr/bin/env python3
"""
Test script to verify Dockerfile meets all acceptance criteria:
1. Multi-stage Dockerfile created with build and runtime stages
2. Uses gcr.io/distroless/java17-debian11 as base image
3. Runs as non-root user with proper file permissions
4. Container builds successfully and application starts
"""

import subprocess
import sys
import re
import time
import os

def run_command(cmd, capture_output=True, timeout=300):
    """Run a shell command and return the result"""
    try:
        result = subprocess.run(
            cmd, 
            shell=True, 
            capture_output=capture_output, 
            text=True, 
            timeout=timeout
        )
        return result.returncode, result.stdout, result.stderr
    except subprocess.TimeoutExpired:
        return -1, "", "Command timed out"

def test_dockerfile_structure():
    """Test that Dockerfile has multi-stage build with proper structure"""
    print("Testing Dockerfile structure...")
    
    try:
        with open('Dockerfile', 'r') as f:
            content = f.read()
    except FileNotFoundError:
        return False, "Dockerfile not found"
    
    # Check for multi-stage build
    build_stage_pattern = r'FROM\s+.*\s+AS\s+build'
    runtime_stage_pattern = r'FROM\s+gcr\.io/distroless/java17-debian11'
    
    has_build_stage = bool(re.search(build_stage_pattern, content, re.IGNORECASE))
    has_runtime_stage = bool(re.search(runtime_stage_pattern, content, re.IGNORECASE))
    
    if not has_build_stage:
        return False, "No build stage found with 'AS build' pattern"
    
    if not has_runtime_stage:
        return False, "Runtime stage does not use gcr.io/distroless/java17-debian11"
    
    return True, "Multi-stage Dockerfile structure verified"

def test_distroless_base_image():
    """Test that the runtime stage uses the correct distroless base image"""
    print("Testing distroless base image...")
    
    try:
        with open('Dockerfile', 'r') as f:
            content = f.read()
    except FileNotFoundError:
        return False, "Dockerfile not found"
    
    # Look for the specific distroless image in runtime stage
    pattern = r'FROM\s+gcr\.io/distroless/java17-debian11'
    
    if re.search(pattern, content):
        return True, "Correct distroless base image found: gcr.io/distroless/java17-debian11"
    else:
        return False, "gcr.io/distroless/java17-debian11 base image not found"

def test_non_root_user():
    """Test that the container runs as non-root user"""
    print("Testing non-root user configuration...")
    
    try:
        with open('Dockerfile', 'r') as f:
            content = f.read()
    except FileNotFoundError:
        return False, "Dockerfile not found"
    
    # Check for USER directive
    user_pattern = r'USER\s+nonroot'
    chown_pattern = r'--chown=nonroot:nonroot'
    
    has_user_directive = bool(re.search(user_pattern, content))
    has_proper_chown = bool(re.search(chown_pattern, content))
    
    if not has_user_directive:
        return False, "No USER nonroot directive found"
    
    if not has_proper_chown:
        return False, "No proper --chown=nonroot:nonroot found for file permissions"
    
    return True, "Non-root user configuration verified"

def test_container_build():
    """Test that the container builds successfully"""
    print("Testing container build...")
    
    # Build the Docker image
    build_cmd = "docker build -t petclinic-test ."
    returncode, stdout, stderr = run_command(build_cmd, timeout=600)
    
    if returncode != 0:
        return False, f"Docker build failed: {stderr}"
    
    return True, "Container built successfully"

def test_container_startup():
    """Test that the application starts in the container"""
    print("Testing container startup...")
    
    # Remove any existing container
    run_command("docker rm -f petclinic-test-run", capture_output=True)
    
    # Start the container in detached mode
    start_cmd = "docker run -d --name petclinic-test-run -p 8080:8080 petclinic-test"
    returncode, stdout, stderr = run_command(start_cmd)
    
    if returncode != 0:
        return False, f"Failed to start container: {stderr}"
    
    container_id = stdout.strip()
    
    # Wait a bit for the application to start
    time.sleep(30)
    
    # Check if container is still running
    check_cmd = f"docker ps -q -f id={container_id}"
    returncode, stdout, stderr = run_command(check_cmd)
    
    if not stdout.strip():
        # Container stopped, get logs
        logs_cmd = f"docker logs {container_id}"
        _, logs, _ = run_command(logs_cmd)
        run_command(f"docker rm -f {container_id}", capture_output=True)
        return False, f"Container stopped unexpectedly. Logs: {logs}"
    
    # Check application logs for successful startup
    logs_cmd = f"docker logs {container_id}"
    returncode, logs, stderr = run_command(logs_cmd)
    
    # Clean up
    run_command(f"docker rm -f {container_id}", capture_output=True)
    
    # Look for Spring Boot startup indicators
    if "Started PetClinicApplication" in logs or "Tomcat started on port" in logs:
        return True, "Application started successfully"
    else:
        return False, f"Application did not start properly. Logs: {logs}"

def test_user_in_running_container():
    """Test that the container actually runs as non-root user"""
    print("Testing runtime user...")
    
    # Remove any existing container
    run_command("docker rm -f petclinic-user-test", capture_output=True)
    
    # Run a command to check the user
    user_cmd = "docker run --rm --name petclinic-user-test petclinic-test whoami"
    returncode, stdout, stderr = run_command(user_cmd)
    
    if returncode != 0:
        return False, f"Failed to check user: {stderr}"
    
    user = stdout.strip()
    if user == "nonroot":
        return True, f"Container runs as non-root user: {user}"
    else:
        return False, f"Container runs as user: {user} (expected: nonroot)"

def main():
    """Run all tests and report results"""
    tests = [
        ("Multi-stage Dockerfile structure", test_dockerfile_structure),
        ("Distroless base image", test_distroless_base_image),
        ("Non-root user configuration", test_non_root_user),
        ("Container builds successfully", test_container_build),
        ("Container runs as non-root user", test_user_in_running_container),
        ("Application starts successfully", test_container_startup),
    ]
    
    results = []
    criteria_met = []
    criteria_failed = []
    
    print("Running Dockerfile verification tests...\n")
    
    for test_name, test_func in tests:
        try:
            success, message = test_func()
            results.append((test_name, success, message))
            
            if success:
                print(f"✅ {test_name}: {message}")
                criteria_met.append(test_name)
            else:
                print(f"❌ {test_name}: {message}")
                criteria_failed.append(test_name)
        except Exception as e:
            print(f"❌ {test_name}: Exception occurred - {str(e)}")
            criteria_failed.append(test_name)
            results.append((test_name, False, f"Exception: {str(e)}"))
        
        print()
    
    # Summary
    total_tests = len(tests)
    passed_tests = len(criteria_met)
    
    print(f"\nTest Summary: {passed_tests}/{total_tests} tests passed")
    
    if criteria_failed:
        print("Failed criteria:")
        for criterion in criteria_failed:
            print(f"  - {criterion}")
    
    # Map test results to acceptance criteria
    acceptance_criteria_mapping = {
        "Multi-stage Dockerfile structure": "Multi-stage Dockerfile created with build and runtime stages",
        "Distroless base image": "Uses gcr.io/distroless/java17-debian11 as base image", 
        "Non-root user configuration": "Runs as non-root user with proper file permissions",
        "Container builds successfully": "Container builds successfully and application starts",
        "Container runs as non-root user": "Runs as non-root user with proper file permissions",
        "Application starts successfully": "Container builds successfully and application starts"
    }
    
    mapped_criteria_met = []
    mapped_criteria_failed = []
    
    for criterion in criteria_met:
        mapped = acceptance_criteria_mapping.get(criterion, criterion)
        if mapped not in mapped_criteria_met:
            mapped_criteria_met.append(mapped)
    
    for criterion in criteria_failed:
        mapped = acceptance_criteria_mapping.get(criterion, criterion)
        if mapped not in mapped_criteria_failed:
            mapped_criteria_failed.append(mapped)
    
    return passed_tests == total_tests, mapped_criteria_met, mapped_criteria_failed

if __name__ == "__main__":
    success, criteria_met, criteria_failed = main()
    sys.exit(0 if success else 1)