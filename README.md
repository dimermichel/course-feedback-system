# Course Feedback System

Enterprise-grade serverless feedback management system for online courses, built with AWS Lambda, Quarkus, and Terraform.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Quarkus](https://img.shields.io/badge/Quarkus-3.31.3-blue.svg)](https://quarkus.io/)
[![Terraform](https://img.shields.io/badge/Terraform-1.5+-purple.svg)](https://www.terraform.io/)
[![AWS](https://img.shields.io/badge/AWS-Lambda-orange.svg)](https://aws.amazon.com/lambda/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

> **FIAP 2026 Java Tech Challenge** - A production-ready microservices architecture demonstrating event-driven design, infrastructure as code, and modern DevOps practices.

---

## 🎯 Features

### Core Functionality
- **REST API** for feedback submission with validation
- **Intelligent Classification** - Automatic urgency categorization (High/Moderate/Low) based on grades
- **Real-time Alerts** - Instant email notifications for critical feedback (grade ≤ 2)
- **Scheduled Reports** - Weekly aggregated statistics via EventBridge
- **Audit Trail** - Complete feedback history in PostgreSQL

### Technical Highlights
- **Serverless Architecture** - Cost-effective, auto-scaling Lambda functions
- **Event-Driven Design** - SNS/SQS decoupling for reliability
- **Infrastructure as Code** - Fully automated Terraform deployment
- **CI/CD Pipeline** - GitHub Actions with multi-environment support
- **VPC Security** - Private subnets with VPC endpoints
- **Zero Downtime** - Automated blue-green deployments

---

## 🏗️ Architecture

### System Overview
```
┌─────────┐
│ Student │
└────┬────┘
     │ POST /feedback
     ↓
┌─────────────────┐
│  API Gateway    │
└────┬────────────┘
     │
     ↓
┌────────────────────────┐      ┌──────────────┐
│ Lambda: feedback-      │──────→│     SNS      │
│        handler         │      │   Topic      │
│ • Validate request     │      └──────┬───────┘
│ • Classify urgency     │             │
│ • Persist to RDS       │      ┌──────────────┐
│ • Publish to SNS       │      │     SQS      │
└────────────────────────┘      │   Queue      │
                                └──────┬───────┘
                                       │
                          ┌────────────┴─────────────┐
                          │                          │
                    ┌─────▼──────────────┐  ┌────────▼─────────────┐
                    │ Lambda: critical-  │  │ Lambda: report-      │
                    │        alert       │  │        generator     │
                    │ • Filter HIGH      │  │ • Triggered weekly   │
                    │ • Send SES email   │  │ • Aggregate stats    │
                    └────────────────────┘  │ • Send report        │
                                            └──────────────────────┘
                                                     ▲
                                            ┌────────┴────────┐
                                            │  EventBridge    │
                                            │  (Cron: Weekly) │
                                            └─────────────────┘
                    ┌────────────────────┐
                    │  PostgreSQL RDS    │
                    │  • Feedbacks       │
                    │  • Audit logs      │
                    └────────────────────┘
```

### Component Details

| Component | Technology | Purpose |
|-----------|-----------|---------|
| **feedback-handler** | Quarkus Lambda | API endpoint, validation, persistence, SNS publishing |
| **critical-alert** | Quarkus Lambda | SQS consumer, critical feedback email alerts (SES) |
| **report-generator** | Quarkus Lambda | EventBridge-triggered weekly aggregation & reports |
| **Database** | PostgreSQL 15 (RDS) | Persistent storage with VPC security |
| **Message Bus** | SNS + SQS | Asynchronous event distribution |
| **Scheduler** | EventBridge | Weekly report trigger (cron) |
| **Email** | SES | Transactional and report emails |
| **Infrastructure** | Terraform | Complete IaC with VPC, security groups, endpoints |

---

## 🚀 Quick Start

### Prerequisites
- AWS Account with appropriate permissions
- GitHub repository with Actions enabled
- AWS SES verified email address
- Java 17 and Maven (for local development)

### 5-Minute Deployment

```bash
# 1. Clone repository
git clone https://github.com/dimermichel/course-feedback-system.git
cd course-feedback-system

# 2. Configure GitHub Secrets (Settings → Secrets → Actions)
# Required: AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY, ADMIN_EMAIL, DB_PASSWORD

# 3. Verify email in AWS SES
aws ses verify-email-identity --email-address your@email.com

# 4. Deploy to development
git push origin develop
```

**That's it!** GitHub Actions will automatically:
- Build all Lambda functions
- Run tests
- Deploy infrastructure with Terraform
- Output your API Gateway URL

📖 **Detailed setup guide:** [SETUP_INSTRUCTIONS.md](SETUP_INSTRUCTIONS.md)

---

## 📡 API Reference

### Submit Feedback

**Endpoint:** `POST /feedback`

**Request Body:**
```json
{
  "description": "Course content needs more practical examples",
  "grade": 4
}
```

**Response (200 OK):**
```json
{
  "message": "Feedback received successfully",
  "feedbackId": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
  "urgencyStatus": "MODERATE"
}
```

**Urgency Classification:**
- `grade <= 2` → `HIGH` (triggers immediate email alert)
- `grade 3-4` → `MODERATE`
- `grade >= 5` → `LOW`

**Validation Rules:**
- `description`: Required, 10-500 characters
- `grade`: Required, integer 1-5

---

## 📂 Project Structure

```
course-feedback-system/
├── .github/
│   └── workflows/
│       ├── ci-cd.yml              # Main CI/CD pipeline
│       ├── pr-checks.yml          # Pull request validation
│       ├── manual-deploy.yml      # Manual deployment trigger
│       └── destroy.yml            # Teardown workflow
│
├── feedback-handler/              # Lambda 1: API Handler
│   ├── src/main/java/com/feedback/
│   │   ├── FeedbackHandler.java   # Main Lambda handler
│   │   ├── model/                 # Request/Response DTOs
│   │   └── util/                  # SNS publisher
│   └── pom.xml                    # Quarkus dependencies
│
├── critical-alert/                # Lambda 2: Alert Processor
│   ├── src/main/java/com/feedback/
│   │   ├── CriticalAlertHandler.java  # SQS message processor
│   │   ├── service/
│   │   │   └── EmailService.java      # SES email sender
│   │   └── model/                     # Message DTOs
│   └── pom.xml
│
├── report-generator/              # Lambda 3: Weekly Reports
│   ├── src/main/java/com/feedback/
│   │   ├── ReportGenerator.java       # EventBridge handler
│   │   └── service/
│   │       ├── DatabaseService.java   # Query aggregations
│   │       └── ReportEmailService.java # Report formatting
│   └── pom.xml
│
├── infrastructure/
│   └── terraform/
│       ├── main.tf                # AWS resources (VPC, Lambda, RDS, SNS, SQS)
│       ├── variables.tf           # Configurable parameters
│       ├── outputs.tf             # Exported values (API URL, etc.)
│       ├── backend.tf             # S3 state backend
│       └── database.sql           # PostgreSQL schema
│
├── deployment/
│   ├── build-all.sh               # Maven build all Lambdas
│   ├── deploy-all.sh              # Terraform apply
│   └── destroy-all.sh             # Teardown infrastructure
│
├── docs/
│   └── TROUBLESHOOTING.md         # Common issues and solutions
│
├── README.md                      # This file
└── SETUP_INSTRUCTIONS.md          # Comprehensive setup guide
```

---

## 💻 Technology Stack

### Backend
- **Runtime:** Java 17
- **Framework:** Quarkus 3.31.3 (optimized for AWS Lambda)
- **Build Tool:** Maven 3.8+

### AWS Services
- **Compute:** Lambda (3 functions)
- **API:** API Gateway (REST API)
- **Database:** RDS PostgreSQL 15 (t3.micro)
- **Messaging:** SNS (topics) + SQS (queues)
- **Email:** SES (Simple Email Service)
- **Scheduling:** EventBridge (cron rules)
- **Networking:** VPC with private subnets, NAT Gateway, VPC endpoints

### Infrastructure & DevOps
- **IaC:** Terraform 1.5+
- **CI/CD:** GitHub Actions
- **Version Control:** Git with Gitflow workflow
- **Monitoring:** CloudWatch Logs & Metrics

---

## 🔧 Configuration

### Environment Variables (Lambda)
All Lambdas receive these environment variables via Terraform:

```hcl
DB_HOST          # RDS endpoint
DB_NAME          # coursefeedback
DB_USER          # feedbackadmin
DB_PASSWORD      # From GitHub Secrets
ADMIN_EMAIL      # Alert recipient
SNS_TOPIC_ARN    # For feedback events
SQS_QUEUE_URL    # For critical alerts
```

### Terraform Variables
Customize in `infrastructure/terraform/variables.tf`:

```hcl
aws_region       = "us-east-1"
environment      = "dev" | "prod"
db_instance_class = "db.t3.micro"
admin_email      = "your@email.com"
```

---

## 🧪 Testing

### Local Testing
```bash
# Build and run tests
cd feedback-handler
./mvnw clean test

# Package for deployment
./mvnw clean package
```

### Integration Testing
```bash
# Get API URL from Terraform outputs
cd infrastructure/terraform
terraform output api_gateway_url

# Test feedback submission
curl -X POST https://your-api-url/feedback \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Test critical feedback",
    "grade": 1
  }'

# Check Lambda logs
aws logs tail /aws/lambda/feedback-handler-dev --follow
```

### CI/CD Testing
- **PR Checks:** Automatic build + test on pull requests
- **Integration Tests:** Post-deployment smoke tests in pipeline

---

## 📊 Monitoring & Observability

### CloudWatch Logs
```bash
# Stream logs from all functions
aws logs tail /aws/lambda/feedback-handler-dev --follow
aws logs tail /aws/lambda/critical-alert-dev --follow
aws logs tail /aws/lambda/report-generator-dev --follow
```

### Metrics to Monitor
- Lambda invocations, errors, duration
- SQS queue depth and dead-letter messages
- RDS CPU, memory, connections
- API Gateway 4xx/5xx errors

### Cost Monitoring
```bash
# Estimated monthly costs (moderate usage)
Lambda:       $5-10      (1M requests)
RDS t3.micro: $15-20     (single-AZ)
NAT Gateway:  $32        (per gateway)
API Gateway:  $3.50      (per million)
SES:          $0.10      (per 1K emails)
────────────────────────
Total:        ~$60-70/month
```

---

## 🔄 Development Workflow

### Branch Strategy (Gitflow)
```
main (production)
  └── develop (staging)
        ├── feature/new-validation
        ├── feature/dashboard
        └── hotfix/critical-bug
```

### Workflow
```bash
# 1. Feature development
git checkout -b feature/my-feature develop
# ... make changes ...
git push origin feature/my-feature
# Create PR to develop → auto-deploys to dev environment

# 2. Production release
git checkout develop
git pull
git checkout -b release/v1.1.0
# Create PR to main → auto-deploys to production

# 3. Hotfix
git checkout -b hotfix/critical-issue main
# ... fix issue ...
# Create PR to main → immediate production deploy
```

### CI/CD Pipeline Stages
1. **Build** - Maven compile all Lambda functions
2. **Test** - Unit tests with coverage
3. **Package** - Create deployment artifacts
4. **Deploy** - Terraform apply (environment-specific)
5. **Verify** - Smoke tests against deployed API

---

## 📚 Documentation

- **[Setup Instructions](SETUP_INSTRUCTIONS.md)** - Comprehensive deployment guide
- **[Troubleshooting](docs/TROUBLESHOOTING.md)** - Common issues and solutions
- **[Pull Request Template](.github/PULL_REQUEST_TEMPLATE.md)** - PR guidelines
- **[Issue Templates](.github/ISSUE_TEMPLATE/)** - Bug reports and feature requests

---

## 🔐 Security Best Practices

✅ **Implemented:**
- VPC with private subnets for database isolation
- Security groups with least-privilege access
- Secrets stored in GitHub Secrets (not in code)
- IAM roles with minimal permissions
- HTTPS-only API endpoints
- SQL injection prevention (parameterized queries)

⚠️ **Production Recommendations:**
- Migrate secrets to AWS Secrets Manager
- Enable RDS encryption at rest
- Configure AWS WAF for API Gateway
- Implement rate limiting
- Enable CloudTrail for audit logging
- Set up multi-region backups

---

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. **Fork** the repository
2. Create a **feature branch** (`git checkout -b feature/amazing-feature`)
3. **Commit** your changes (`git commit -m 'Add amazing feature'`)
4. **Push** to the branch (`git push origin feature/amazing-feature`)
5. Open a **Pull Request** to `develop` branch

### Contribution Standards
- Write meaningful commit messages
- Add tests for new features
- Update documentation as needed
- Follow existing code style
- Ensure CI/CD checks pass

---

## 📄 License

This project is licensed under the **MIT License** - see the LICENSE file for details.

---

## 👥 Authors

**Michel Maia**
- GitHub: [@dimermichel](https://github.com/dimermichel)
- LinkedIn: [Connect with me](https://www.linkedin.com/in/dimermichel)
- Project: FIAP 2026 Java Tech Challenge

---

## 🙏 Acknowledgments

- **FIAP** for the tech challenge opportunity
- **AWS** for serverless infrastructure
- **Red Hat** for Quarkus framework
- **HashiCorp** for Terraform

---

## 📞 Support

- **Documentation:** Check [SETUP_INSTRUCTIONS.md](SETUP_INSTRUCTIONS.md) and [TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md)
- **Issues:** [GitHub Issues](https://github.com/dimermichel/course-feedback-system/issues)
- **Discussions:** [GitHub Discussions](https://github.com/dimermichel/course-feedback-system/discussions)

---

<div align="center">

**⭐ If this project helped you, consider giving it a star!**

*Built with passion for FIAP 2026 Java Tech Challenge* 🚀

</div>