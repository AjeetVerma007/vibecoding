# 🚀 Heroku Deployment Guide

This guide will help you deploy your **Cognitive Helpdesk Assistant** to Heroku.

## 📋 Prerequisites

1. **Heroku Account**: Sign up at [heroku.com](https://heroku.com)
2. **Heroku CLI**: Install from [devcenter.heroku.com/articles/heroku-cli](https://devcenter.heroku.com/articles/heroku-cli)
3. **Git**: Ensure your project is in a git repository

## 🛠️ Files Added for Deployment

✅ **Procfile** - Tells Heroku how to run your app
✅ **system.properties** - Specifies Java 17 runtime
✅ **PostgreSQL dependency** - Added to pom.xml for production database
✅ **Production profile** - Added to application.yml for Heroku configuration

## 🚀 Deployment Steps

### 1. **Install Heroku CLI & Login**
```bash
# Install Heroku CLI (if not already installed)
# Download from: https://devcenter.heroku.com/articles/heroku-cli

# Login to Heroku
heroku login
```

### 2. **Initialize Git Repository (if not done)**
```bash
git init
git add .
git commit -m "Initial commit for Cognitive Helpdesk Assistant"
```

### 3. **Create Heroku App**
```bash
# Create a new Heroku app (replace 'your-app-name' with a unique name)
heroku create your-cognitive-helpdesk

# Or let Heroku generate a random name
heroku create
```

### 4. **Add PostgreSQL Database**
```bash
# Add Heroku Postgres (free tier)
heroku addons:create heroku-postgresql:essential-0

# Verify database was added
heroku addons
```

### 5. **Deploy to Heroku**
```bash
# Deploy your application
git push heroku main

# If your main branch is named 'master':
# git push heroku master
```

### 6. **Open Your App**
```bash
# Open your deployed app in browser
heroku open

# Or view logs if there are issues
heroku logs --tail
```

## 🌐 App URLs

After deployment, your app will be available at:
- **Live App**: `https://your-app-name.herokuapp.com`
- **Dashboard**: Use Heroku dashboard to monitor your app

## 🔧 Environment Variables (Automatic)

Heroku automatically sets these for you:
- `DATABASE_URL` - PostgreSQL connection string
- `PORT` - Server port (assigned by Heroku)

## 📊 Features Available in Production

✅ **Full Application Functionality**
- Dashboard with AI-powered ticket analytics
- Smart ticket submission with AI categorization
- Knowledge base with intelligent search
- User management and role simulation
- Real-time ticket status updates

✅ **Production Optimizations**
- PostgreSQL database for data persistence
- Template caching enabled for better performance
- Optimized logging levels
- Production-ready configuration

## 🔍 Troubleshooting

### **App Won't Start**
```bash
# Check logs for errors
heroku logs --tail

# Restart the app
heroku restart
```

### **Database Issues**
```bash
# Check database connection
heroku pg:info

# Reset database (WARNING: This deletes all data)
heroku pg:reset DATABASE_URL --confirm your-app-name
```

### **Build Issues**
```bash
# Check build logs
heroku logs --tail

# Ensure Java 17 is specified in system.properties
cat system.properties
```

## 🎉 Success!

Your **Cognitive Helpdesk Assistant** is now live on Heroku! 

- **🌐 Access your app**: `https://your-app-name.herokuapp.com`
- **📱 Test all features**: Submit tickets, browse knowledge base, view analytics
- **🔄 Automatic deployments**: Push to main/master branch to redeploy

## 📝 Next Steps

1. **Custom Domain** (Optional): Add your own domain via Heroku dashboard
2. **Monitoring**: Use Heroku metrics to monitor app performance
3. **Scaling**: Upgrade dyno types for better performance if needed
4. **Database Backups**: Configure automatic backups for production data

## 🆘 Need Help?

- **Heroku Documentation**: [devcenter.heroku.com](https://devcenter.heroku.com)
- **Spring Boot on Heroku**: [devcenter.heroku.com/articles/deploying-spring-boot-apps-to-heroku](https://devcenter.heroku.com/articles/deploying-spring-boot-apps-to-heroku)

---

🚀 **Your AI-Powered Helpdesk is Ready for the World!** 🚀 