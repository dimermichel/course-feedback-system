#!/bin/bash

# Configuration
AWS_REGION="us-east-1"
ADMIN_EMAIL="your@email.com"
# Generate RDS-compliant password (exclude /, @, ", and space)
DB_PASSWORD=$(openssl rand -base64 32 | tr -d '/+@\" ')

echo "Deploying Course Feedback System to AWS..."

# Deploy infrastructure with Terraform
echo "Deploying infrastructure..."
cd ../infrastructure/terraform

# Initialize Terraform
terraform init

# Apply Terraform configuration
terraform apply \
  -var="aws_region=$AWS_REGION" \
  -var="admin_email=$ADMIN_EMAIL" \
  -var="db_password=$DB_PASSWORD" \
  -auto-approve

if [ $? -ne 0 ]; then
    echo "Failed to deploy infrastructure"
    exit 1
fi

# Get outputs
API_URL=$(terraform output -raw api_gateway_url)
DB_ENDPOINT=$(terraform output -raw database_endpoint)

echo "Deployment completed successfully!"
echo "API Gateway URL: $API_URL"
echo "Database Endpoint: $DB_ENDPOINT"
echo ""
echo "Next steps:"
echo "1. Verify your admin email in SES:"
echo "   aws ses verify-email-identity --email-address $ADMIN_EMAIL --region $AWS_REGION"
echo "2. Initialize the database schema:"
echo "   psql -h <db-host> -U feedbackadmin -d coursefeedback -f ../database.sql"
echo "3. Test the feedback endpoint:"
echo "   curl -X POST $API_URL -H 'Content-Type: application/json' -d '{\"description\":\"Test feedback\",\"grade\":3}'"