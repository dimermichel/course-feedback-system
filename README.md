# Course Feedback System

AWS-based system for managing online course feedback with automated notifications and weekly reporting.

## Features

- ✅ REST API for feedback submission
- ✅ Automatic urgency classification (High/Moderate/Low)
- ✅ Real-time critical alerts via email
- ✅ Weekly aggregated reports
- ✅ PostgreSQL database with full audit trail
- ✅ Complete CI/CD pipeline with GitHub Actions
- ✅ Infrastructure as Code with Terraform
- ✅ Multi-environment support (dev/prod)

## Architecture

```
Student → API Gateway → Lambda (Handler) → SNS → SQS → Lambda (Processor)
                                                           ↓
                                                    PostgreSQL RDS
                                                           ↓
                          EventBridge → Lambda (Reporter) → SES
```

## Quick Start

See [SETUP_INSTRUCTIONS.md](SETUP_INSTRUCTIONS.md) for detailed setup guide.

```bash
# 1. Clone repository
git clone https://github.com/dimermichel/course-feedback-system.git

# 2. Configure GitHub Secrets
# AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY, ADMIN_EMAIL, DB_PASSWORD

# 3. Deploy
git push origin develop  # Deploys to development
```

## API Usage

```bash
POST /feedback
{
  "description": "Course needs improvement",
  "grade": 4
}
```

## Documentation

- [Setup Instructions](SETUP_INSTRUCTIONS.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)

## Technology Stack

- **Backend**: 3 Lambda Quarkus Java 17
- **Infrastructure**: AWS (Lambda, RDS, SNS, SQS, SES, API Gateway)
- **IaC**: Terraform
- **CI/CD**: GitHub Actions
- **Database**: PostgreSQL 15

## License

MIT License
