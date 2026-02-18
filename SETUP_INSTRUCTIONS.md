# Setup Guide

## 📦 What You're Getting

Complete AWS Course Feedback System with:
- ✅ 3 Java Quarkus Lambda functions
- ✅ Complete Terraform infrastructure
- ✅ GitHub Actions CI/CD pipeline
- ✅ PostgreSQL database schema
- ✅ API Gateway configuration
- ✅ SNS/SQS messaging
- ✅ SES email notifications
- ✅ EventBridge scheduling

## 🚀 Quick Setup (5 minutes)
### Step 1: Clone Repository

```bash
git clone https://github.com/dimermichel/course-feedback-system.git
cd course-feedback-system
```

### Step 2 Configure GitHub Secrets

1. Go to your repository on GitHub
2. Click **Settings** → **Secrets and variables** → **Actions**
3. Click **New repository secret**
4. Add these four secrets:

```
Name: AWS_ACCESS_KEY_ID
Value: <your-aws-access-key-id>

Name: AWS_SECRET_ACCESS_KEY
Value: <your-aws-secret-access-key>

Name: ADMIN_EMAIL
Value: <your-email@example.com>

Name: DB_PASSWORD
Value: <generate-strong-password>
```

### Step 3: Set up AWS Prerequisites

```bash
# 1. Verify your email in AWS SES
aws ses verify-email-identity --email-address your@email.com

# 2. Setup Terraform backend (one-time)
./setup-terraform-backend.sh

# 3. Update backend.tf with bucket name
# Edit: infrastructure/terraform/backend.tf
```

### Step 4: Deploy

```bash
# Option A: Deploy via GitHub Actions
git push origin develop    # Deploys to development environment

# Check deployment in GitHub Actions tab

# Option B: Manual deployment
cd deployment
./build-all.sh
./deploy-all.sh
```

## 📁 Project Structure

```
course-feedback-system/
├── .github/
│   ├── workflows/
│   │   ├── ci-cd.yml              # Main CI/CD pipeline
│   │   ├── pr-checks.yml          # PR validation
│   │   └── manual-deploy.yml      # Manual deployments
│   └── ISSUE_TEMPLATE/
├── infrastructure/
│   └── terraform/
│       ├── main.tf                # AWS resources
│       ├── variables.tf           # Configuration
│       ├── outputs.tf             # Outputs
│       ├── backend.tf             # State management
│       └── database.sql           # DB schema
├── feedback-handler/              # Lambda 1 - API handler
│   ├── pom.xml
│   └── src/main/java/
├── critical-alert/                # Lambda 2 - Critical alert handler
│   ├── pom.xml
│   └── src/main/java/
├── report-generator/              # Lambda 3 - Report generator
│   ├── pom.xml
│   └── src/main/java/
├── deployment/
│   ├── build-all.sh
│   ├── deploy-all.sh
│   └── destroy-all.sh             # Destroy all resources 
├── docs/
│   └── TROUBLESHOOTING.md
├── README.md
└── .gitignore
```

## 🔧 Configuration

### Customize Variables

Edit `infrastructure/terraform/variables.tf`:
```hcl
variable "aws_region" {
  default = "us-east-1"  # Change region
}
```

### Environment-Specific Settings

Development and production use different resources:
- `develop` branch → dev environment
- `main` branch → prod environment

## 🧪 Testing

### Test API Locally

```bash
# After deployment, get API URL
cd infrastructure/terraform
terraform output api_gateway_url

# Test endpoint
curl -X POST https://your-api-url/feedback \
  -H "Content-Type: application/json" \
  -d '{"description":"Test feedback","grade":1}'
```

### Expected Response

```json
{
  "message": "Feedback received successfully",
  "feedbackId": "uuid-here",
  "urgencyStatus": "HIGH"  # For grade <= 2
}
```

## 📊 Monitoring

### CloudWatch Logs

```bash
# View Lambda logs
aws logs tail /aws/lambda/feedback-handler-dev --follow

# View all log groups
aws logs describe-log-groups --log-group-name-prefix /aws/lambda/
```

### GitHub Actions

1. Go to **Actions** tab in your repository
2. View workflow runs
3. Check deployment status

## 🔄 Development Workflow

### Feature Development

```bash
# 1. Create feature branch
git checkout -b feature/my-feature

# 2. Make changes
# Edit code...

# 3. Commit and push
git add .
git commit -m "Add feature"
git push origin feature/my-feature

# 4. Create Pull Request to develop
# PR will trigger automatic checks

# 5. Merge to develop
# Automatically deploys to development

# 6. Test in dev environment

# 7. Create PR from develop to main
# Merge to deploy to production
```

### Hotfix Process

```bash
# 1. Create from main
git checkout main
git checkout -b hotfix/critical-fix

# 2. Fix issue
# Edit code...

# 3. Commit
git commit -m "Fix critical issue"

# 4. Create PR to main
# After merge, deploys to production
```

## 🛠️ Troubleshooting

### Build Fails

```bash
cd feedback-handler
./mvnw clean install -U
```

### Deployment Fails

1. Check GitHub Secrets are set
2. Verify AWS credentials
3. Check IAM permissions
4. Review Terraform logs

### Database Connection Issues

```bash
# Get DB endpoint
cd infrastructure/terraform
terraform output database_endpoint

# Test connection
psql -h <endpoint> -U feedbackadmin -d coursefeedback
```

## 📚 Additional Resources

- [docs/TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md) - Common issues
- [AWS Lambda Docs](https://docs.aws.amazon.com/lambda/)
- [Terraform AWS Provider](https://registry.terraform.io/providers/hashicorp/aws/)

## 💰 Cost Estimate

Monthly costs for moderate usage:
- Lambda: $5-10
- RDS (t3.micro): $15-20
- API Gateway: $3.50/million requests
- SNS/SQS: <$1
- SES: $0.10/1,000 emails

**Total: ~$25-35/month**

## 🔐 Security Best Practices

- ✅ Use Secrets Manager for DB credentials
- ✅ Enable VPC for database
- ✅ Use IAM roles with least privilege
- ✅ Enable CloudWatch logging
- ✅ Use HTTPS for all endpoints
- ✅ Rotate credentials regularly

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Make changes
4. Submit Pull Request

## 📄 License

MIT License

## 🆘 Support

- Issues: Use GitHub Issues
- Questions: Open a Discussion
---

**Ready to deploy?** Follow the steps above and you'll have a production-ready system in minutes!
