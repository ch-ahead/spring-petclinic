#!/usr/bin/env python3
"""
Comprehensive Dockerfile content validation test
Tests all acceptance criteria that can be verified without Docker runtime
"""

import re
import sys

def read_dockerfile():
    """Read and return Dockerfile content"""
    try:
        with open('Dockerfile', 'r') as f:
            return f.read()
    except FileNotFoundError:
        return None

def test_multi_stage_build():
    """Test multi-stage Dockerfile with build and runtime stages"""
    content = read_dockerfile()
    if not content:
        return False, "Dockerfile not found"
    
    # Split into lines for analysis
    lines = [line.strip() for line in content.split('\n') if line.strip()]
    
    # Find FROM statements
    from_statements = [line for line in lines if line.upper().startswith('FROM')]
    
    if len(from_statements) < 2:
        return False, f"Expected at least 2 FROM statements for multi-stage build, found {len(from_statements)}"
    
    # Check first stage has AS build
    build_stage_pattern = r'FROM\s+.*\s+AS\s+build'
    if not re.search(build_stage_pattern, from_statements[0], re.IGNORECASE):
        return False, "First stage should be build stage with 'AS build'"
    
    # Check second stage uses distroless
    runtime_pattern = r'FROM\s+gcr\.io/distroless/java17-debian11'
    if not re.search(runtime_pattern, from_statements[1], re.IGNORECASE):
        return False, "Second stage should use gcr.io/distroless/java17-debian11"
    
    return True, "Multi-stage build structure verified: build stage and runtime stage found"

def test_distroless_base_image():
    """Test that runtime stage uses gcr.io/distroless/java17-debian11"""
    content = read_dockerfile()
    if not content:
        return False, "Dockerfile not found"
    
    # Look for the exact distroless image
    pattern = r'FROM\s+gcr\.io/distroless/java17-debian11'
    
    matches = re.findall(pattern, content, re.IGNORECASE)
    if not matches:
        return False, "gcr.io/distroless/java17-debian11 base image not found"
    
    # Check if it's using the nonroot variant
    nonroot_pattern = r'FROM\s+gcr\.io/distroless/java17-debian11:nonroot'
    if re.search(nonroot_pattern, content, re.IGNORECASE):
        return True, "Uses gcr.io/distroless/java17-debian11:nonroot (security hardened)"
    else:
        return True, "Uses gcr.io/distroless/java17-debian11 base image"

def test_non_root_user_config():
    """Test non-root user configuration and file permissions"""
    content = read_dockerfile()
    if not content:
        return False, "Dockerfile not found"
    
    checks = []
    
    # Check for USER directive
    user_pattern = r'USER\s+nonroot'
    if re.search(user_pattern, content, re.IGNORECASE):
        checks.append("USER nonroot directive found")
    else:
        return False, "No USER nonroot directive found"
    
    # Check for proper file ownership in COPY command
    chown_pattern = r'COPY\s+--from=build\s+--chown=nonroot:nonroot'
    if re.search(chown_pattern, content, re.IGNORECASE):
        checks.append("Proper file ownership with --chown=nonroot:nonroot")
    else:
        return False, "No proper --chown=nonroot:nonroot found in COPY command"
    
    # Check if using nonroot base image (additional security)
    if ':nonroot' in content:
        checks.append("Using :nonroot variant of distroless image")
    
    return True, "Non-root user configuration verified: " + ", ".join(checks)

def test_dockerfile_best_practices():
    """Test additional Dockerfile best practices for security"""
    content = read_dockerfile()
    if not content:
        return False, "Dockerfile not found"
    
    practices = []
    
    # Check for WORKDIR
    if re.search(r'WORKDIR\s+/app', content, re.IGNORECASE):
        practices.append("Uses WORKDIR /app")
    
    # Check for EXPOSE
    if re.search(r'EXPOSE\s+8080', content, re.IGNORECASE):
        practices.append("Exposes port 8080")
    
    # Check for labels
    if re.search(r'LABEL', content, re.IGNORECASE):
        practices.append("Includes metadata labels")
    
    # Check for health check
    if re.search(r'HEALTHCHECK', content, re.IGNORECASE):
        practices.append("Includes health check")
    
    # Check for optimized layer caching (copying pom.xml first)
    if re.search(r'COPY.*pom\.xml', content, re.IGNORECASE):
        practices.append("Optimized layer caching (pom.xml copied first)")
    
    # Check for JVM optimization
    if re.search(r'JAVA_OPTS.*UseContainerSupport', content, re.IGNORECASE):
        practices.append("JVM container optimizations")
    
    return True, "Security best practices found: " + ", ".join(practices)

def test_build_stage_structure():
    """Test that build stage has proper structure"""
    content = read_dockerfile()
    if not content:
        return False, "Dockerfile not found"
    
    # Split content by FROM statements to analyze stages
    stages = re.split(r'FROM\s+', content, flags=re.IGNORECASE)
    
    if len(stages) < 3:  # Empty first element + 2 stages
        return False, "Could not identify build stage"
    
    build_stage = stages[1]  # Second element is the build stage
    
    checks = []
    
    # Check for Maven/build tools
    if re.search(r'maven.*temurin.*alpine', build_stage, re.IGNORECASE):
        checks.append("Uses Maven with Eclipse Temurin Alpine")
    
    # Check for dependency caching optimization
    if re.search(r'dependency:go-offline', build_stage, re.IGNORECASE):
        checks.append("Optimizes dependency caching")
    
    # Check for proper build command
    if re.search(r'mvnw.*clean.*package', build_stage, re.IGNORECASE):
        checks.append("Uses Maven wrapper for build")
    
    # Check for executable permissions
    if re.search(r'chmod.*mvnw', build_stage, re.IGNORECASE):
        checks.append("Sets executable permissions on mvnw")
    
    if not checks:
        return False, "Build stage structure issues found"
    
    return True, "Build stage structure verified: " + ", ".join(checks)

def test_runtime_stage_structure():
    """Test that runtime stage has proper structure"""
    content = read_dockerfile()
    if not content:
        return False, "Dockerfile not found"
    
    # Find runtime stage (after second FROM)
    stages = re.split(r'FROM\s+', content, flags=re.IGNORECASE)
    
    if len(stages) < 3:
        return False, "Could not identify runtime stage"
    
    runtime_stage = stages[2]  # Third element is the runtime stage
    
    checks = []
    
    # Check for COPY from build stage
    if re.search(r'COPY\s+--from=build', runtime_stage, re.IGNORECASE):
        checks.append("Copies artifact from build stage")
    
    # Check for proper entrypoint
    if re.search(r'ENTRYPOINT.*java.*jar', runtime_stage, re.IGNORECASE):
        checks.append("Proper Java application entrypoint")
    
    # Check for environment variables
    if re.search(r'ENV\s+JAVA_OPTS', runtime_stage, re.IGNORECASE):
        checks.append("JVM environment configuration")
    
    if not checks:
        return False, "Runtime stage structure issues found"
    
    return True, "Runtime stage structure verified: " + ", ".join(checks)

def main():
    """Run all content validation tests"""
    tests = [
        ("Multi-stage Dockerfile created with build and runtime stages", test_multi_stage_build),
        ("Uses gcr.io/distroless/java17-debian11 as base image", test_distroless_base_image),
        ("Runs as non-root user with proper file permissions", test_non_root_user_config),
        ("Build stage structure", test_build_stage_structure),
        ("Runtime stage structure", test_runtime_stage_structure),
        ("Security best practices", test_dockerfile_best_practices),
    ]
    
    print("Running Dockerfile content validation tests...\n")
    
    criteria_met = []
    criteria_failed = []
    all_passed = True
    
    for test_name, test_func in tests:
        try:
            success, message = test_func()
            
            if success:
                print(f"✅ {test_name}: {message}")
                criteria_met.append(test_name)
            else:
                print(f"❌ {test_name}: {message}")
                criteria_failed.append(test_name)
                all_passed = False
        except Exception as e:
            print(f"❌ {test_name}: Exception - {str(e)}")
            criteria_failed.append(test_name)
            all_passed = False
        
        print()
    
    # Summary
    print(f"Content validation summary: {len(criteria_met)}/{len(tests)} tests passed")
    
    # Note about runtime testing
    print("\nNote: Container build and runtime tests require Docker environment.")
    print("The Dockerfile structure and content have been validated for:")
    print("- Multi-stage build configuration")
    print("- Correct distroless base image")
    print("- Non-root user security configuration")
    print("- Security best practices")
    
    return all_passed, criteria_met, criteria_failed

if __name__ == "__main__":
    success, criteria_met, criteria_failed = main()
    sys.exit(0 if success else 1)