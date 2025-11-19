#!/bin/bash
# Script to run the frontend development server

echo "Starting URL Shortener Frontend..."
echo "Make sure Node.js 20+ and npm are installed"
echo ""

# Install dependencies if node_modules doesn't exist
if [ ! -d "node_modules" ]; then
    echo "Installing dependencies..."
    npm install
fi

npm run dev

