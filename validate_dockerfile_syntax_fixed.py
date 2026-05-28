#!/usr/bin/env python3
"""
Improved Dockerfile syntax validation
"""

import re

def validate_dockerfile_syntax():
    """Validate Dockerfile syntax with proper multi-line handling"""
    try:
        with open('Dockerfile', 'r') as f:
            content = f.read()
    except FileNotFoundError:
        return False, "Dockerfile not found"
    
    # Remove comments and empty lines
    lines = []
    for line in content.split('\n'):
        line = line.strip()
        if line and not line.startswith('#'):
            lines.append(line)
    
    # Join lines that are continued with backslash
    processed_lines = []
    current_line = ""
    
    for line in lines:
        if line.endswith('\\'):
            current_line += line[:-1] + " "
        else:
            current_line += line
            processed_lines.append(current_line.strip())
            current_line = ""
    
    errors = []
    
    # Valid Dockerfile instructions
    valid_instructions = [
        'FROM', 'RUN', 'CMD', 'LABEL', 'MAINTAINER', 'EXPOSE', 'ENV',
        'ADD', 'COPY', 'ENTRYPOINT', 'VOLUME', 'USER', 'WORKDIR',
        'ARG', 'ONBUILD', 'STOPSIGNAL', 'HEALTHCHECK', 'SHELL'
    ]
    
    for i, line in enumerate(processed_lines, 1):
        if not line:
            continue
            
        # Get the instruction (first word)
        parts = line.split()
        if not parts:
            continue
            
        instruction = parts[0].upper()
        if instruction not in valid_instructions:
            errors.append(f"Line {i}: Unknown instruction '{instruction}'")
    
    # Check for required FROM instruction
    if not any(line.upper().startswith('FROM') for line in processed_lines):
        errors.append("Missing FROM instruction")
    
    if errors:
        return False, f"Syntax errors: {'; '.join(errors)}"
    
    return True, "Dockerfile syntax is valid"

if __name__ == "__main__":
    success, message = validate_dockerfile_syntax()
    print(f"{'✅' if success else '❌'} Dockerfile syntax: {message}")