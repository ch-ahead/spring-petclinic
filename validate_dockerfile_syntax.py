#!/usr/bin/env python3
"""
Basic Dockerfile syntax validation
"""

import re

def validate_dockerfile_syntax():
    """Validate basic Dockerfile syntax"""
    try:
        with open('Dockerfile', 'r') as f:
            lines = f.readlines()
    except FileNotFoundError:
        return False, "Dockerfile not found"
    
    errors = []
    warnings = []
    
    for i, line in enumerate(lines, 1):
        line = line.strip()
        if not line or line.startswith('#'):
            continue
            
        # Check for valid Dockerfile instructions
        valid_instructions = [
            'FROM', 'RUN', 'CMD', 'LABEL', 'MAINTAINER', 'EXPOSE', 'ENV',
            'ADD', 'COPY', 'ENTRYPOINT', 'VOLUME', 'USER', 'WORKDIR',
            'ARG', 'ONBUILD', 'STOPSIGNAL', 'HEALTHCHECK', 'SHELL'
        ]
        
        instruction = line.split()[0].upper()
        if instruction not in valid_instructions:
            errors.append(f"Line {i}: Unknown instruction '{instruction}'")
    
    # Check for required instructions
    content = ' '.join(lines)
    if not re.search(r'FROM\s+', content, re.IGNORECASE):
        errors.append("Missing FROM instruction")
    
    if errors:
        return False, f"Syntax errors found: {'; '.join(errors)}"
    
    if warnings:
        return True, f"Syntax valid with warnings: {'; '.join(warnings)}"
    
    return True, "Dockerfile syntax is valid"

if __name__ == "__main__":
    success, message = validate_dockerfile_syntax()
    print(f"{'✅' if success else '❌'} Dockerfile syntax: {message}")