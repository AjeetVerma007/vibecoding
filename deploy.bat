@echo off
echo 🚀 Cognitive Helpdesk Assistant - Heroku Deployment Script
echo =========================================================

REM Check if Heroku CLI is installed
heroku --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Heroku CLI is not installed. Please install it first:
    echo    https://devcenter.heroku.com/articles/heroku-cli
    pause
    exit /b 1
)

REM Check if user is logged in to Heroku
heroku auth:whoami >nul 2>&1
if %errorlevel% neq 0 (
    echo 🔐 Please login to Heroku first:
    heroku login
)

REM Get app name from user
set /p APP_NAME="📝 Enter your Heroku app name (or press Enter for auto-generated): "

REM Create Heroku app
if "%APP_NAME%"=="" (
    echo 🎲 Creating Heroku app with auto-generated name...
    heroku create
) else (
    echo 🎯 Creating Heroku app: %APP_NAME%
    heroku create %APP_NAME%
)

REM Add PostgreSQL addon
echo 🐘 Adding PostgreSQL database...
heroku addons:create heroku-postgresql:essential-0

REM Initialize git if not already done
if not exist ".git" (
    echo 📁 Initializing Git repository...
    git init
)

REM Add and commit files
echo 📦 Preparing files for deployment...
git add .
git commit -m "Prepare Cognitive Helpdesk Assistant for Heroku deployment"

REM Deploy to Heroku
echo 🚀 Deploying to Heroku...
git push heroku main 2>nul || git push heroku master

REM Wait for deployment
echo ⏳ Waiting for deployment to complete...
timeout /t 10 /nobreak >nul

REM Open the app
echo 🌐 Opening your deployed app...
heroku open

echo.
echo ✅ Deployment Complete!
echo ===============================================
echo 🎉 Your Cognitive Helpdesk Assistant is live!
echo.
echo 📱 Features available:
echo    • AI-powered ticket management
echo    • Smart categorization and routing
echo    • Knowledge base with intelligent search
echo    • Real-time analytics dashboard
echo    • User role simulation
echo.
echo 🔧 Useful commands:
echo    • View logs: heroku logs --tail
echo    • Restart app: heroku restart
echo    • Check database: heroku pg:info
echo.
echo 🌟 Enjoy your AI-powered helpdesk!
pause 