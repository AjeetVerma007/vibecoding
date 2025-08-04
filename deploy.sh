#!/bin/bash

echo "🚀 Cognitive Helpdesk Assistant - Heroku Deployment Script"
echo "========================================================="

# Check if Heroku CLI is installed
if ! command -v heroku &> /dev/null; then
    echo "❌ Heroku CLI is not installed. Please install it first:"
    echo "   https://devcenter.heroku.com/articles/heroku-cli"
    exit 1
fi

# Check if user is logged in to Heroku
if ! heroku auth:whoami &> /dev/null; then
    echo "🔐 Please login to Heroku first:"
    heroku login
fi

# Get app name from user
read -p "📝 Enter your Heroku app name (or press Enter for auto-generated): " APP_NAME

# Create Heroku app
if [ -z "$APP_NAME" ]; then
    echo "🎲 Creating Heroku app with auto-generated name..."
    heroku create
else
    echo "🎯 Creating Heroku app: $APP_NAME"
    heroku create $APP_NAME
fi

# Add PostgreSQL addon
echo "🐘 Adding PostgreSQL database..."
heroku addons:create heroku-postgresql:essential-0

# Initialize git if not already done
if [ ! -d ".git" ]; then
    echo "📁 Initializing Git repository..."
    git init
fi

# Add and commit files
echo "📦 Preparing files for deployment..."
git add .
git commit -m "Prepare Cognitive Helpdesk Assistant for Heroku deployment"

# Deploy to Heroku
echo "🚀 Deploying to Heroku..."
git push heroku main 2>/dev/null || git push heroku master

# Wait for deployment
echo "⏳ Waiting for deployment to complete..."
sleep 10

# Open the app
echo "🌐 Opening your deployed app..."
heroku open

echo ""
echo "✅ Deployment Complete!"
echo "==============================================="
echo "🎉 Your Cognitive Helpdesk Assistant is live!"
echo ""
echo "📱 Features available:"
echo "   • AI-powered ticket management"
echo "   • Smart categorization and routing"
echo "   • Knowledge base with intelligent search"
echo "   • Real-time analytics dashboard"
echo "   • User role simulation"
echo ""
echo "🔧 Useful commands:"
echo "   • View logs: heroku logs --tail"
echo "   • Restart app: heroku restart"
echo "   • Check database: heroku pg:info"
echo ""
echo "🌟 Enjoy your AI-powered helpdesk!" 