#!/bin/bash
# Run this on a machine with Maven and internet access (or your server)
echo "Building MCPvP plugin..."
mvn clean package -q
if [ $? -eq 0 ]; then
    echo "Build successful! Plugin jar: target/MCPvP-1.0.0.jar"
    echo "Copy it to your plugins/ folder."
else
    echo "Build failed. Make sure you have Maven and Java 21 installed."
fi
