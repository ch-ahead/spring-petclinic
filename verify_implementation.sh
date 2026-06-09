#!/bin/bash

echo "=== Spring Security OAuth 2.0 Implementation Verification ==="
echo

echo "1. Checking Spring Security dependencies in pom.xml..."
if grep -q "spring-boot-starter-security" pom.xml && \
   grep -q "spring-boot-starter-oauth2-client" pom.xml && \
   grep -q "spring-boot-starter-oauth2-resource-server" pom.xml; then
    echo "✓ Spring Security dependencies found"
else
    echo "✗ Spring Security dependencies missing"
fi

echo
echo "2. Checking SecurityConfig class..."
if [ -f "src/main/java/org/springframework/samples/petclinic/system/SecurityConfig.java" ]; then
    echo "✓ SecurityConfig class exists"
    if grep -q "@EnableWebSecurity" src/main/java/org/springframework/samples/petclinic/system/SecurityConfig.java && \
       grep -q "@EnableMethodSecurity" src/main/java/org/springframework/samples/petclinic/system/SecurityConfig.java; then
        echo "✓ SecurityConfig has proper annotations"
    else
        echo "✗ SecurityConfig missing required annotations"
    fi
else
    echo "✗ SecurityConfig class not found"
fi

echo
echo "3. Checking @PreAuthorize annotations on controllers..."
controllers=("OwnerController" "VetController" "VisitController")
for controller in "${controllers[@]}"; do
    if find . -name "${controller}.java" -path "*/src/main/*" -exec grep -q "@PreAuthorize" {} \; ; then
        echo "✓ ${controller} has @PreAuthorize annotations"
    else
        echo "✗ ${controller} missing @PreAuthorize annotations"
    fi
done

echo
echo "4. Checking JWT configuration..."
if grep -q "JwtAuthenticationConverter" src/main/java/org/springframework/samples/petclinic/system/SecurityConfig.java; then
    echo "✓ JWT authentication converter configured"
else
    echo "✗ JWT authentication converter not found"
fi

echo
echo "5. Checking CSRF configuration..."
if grep -q "csrf" src/main/java/org/springframework/samples/petclinic/system/SecurityConfig.java; then
    echo "✓ CSRF configuration found"
else
    echo "✗ CSRF configuration not found"
fi

echo
echo "6. Checking OAuth 2.0 configuration in application.properties..."
if grep -q "spring.security.oauth2" src/main/resources/application.properties; then
    echo "✓ OAuth 2.0 configuration found"
else
    echo "✗ OAuth 2.0 configuration not found"
fi

echo
echo "7. Checking test coverage..."
test_files=$(find . -name "*SecurityTest.java" -o -name "*Security*Test.java" | wc -l)
if [ "$test_files" -gt 0 ]; then
    echo "✓ Security test files found: $test_files"
else
    echo "✗ No security test files found"
fi

echo
echo "=== Implementation Verification Complete ==="