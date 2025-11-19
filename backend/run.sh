#!/bin/zsh
# Script to run the backend server

echo "Starting URL Shortener Backend..."
echo "Make sure Java 25+ and Gradle are installed"
echo "Make sure PostgreSQL is running on localhost:5432"
echo "Database: urlshortener, User: postgres, Password: postgres"
echo ""

./gradlew bootRun

