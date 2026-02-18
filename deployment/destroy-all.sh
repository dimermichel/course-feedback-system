#!/bin/bash

# Configuration
AWS_REGION="us-east-1"

echo "Destroying Course Feedback System infrastructure..."
echo "WARNING: This will delete all resources including database data!"
read -p "Are you sure you want to continue? (yes/no): " CONFIRM

if [ "$CONFIRM" != "yes" ]; then
    echo "Destroy cancelled."
    exit 0
fi

# Navigate to Terraform directory
echo "Destroying infrastructure with Terraform..."
cd ../infrastructure/terraform

# Try to get values from terraform state, otherwise use placeholders
DB_PASSWORD=$(terraform output -raw db_password 2>/dev/null || echo "placeholder")
ADMIN_EMAIL=$(terraform output -raw admin_email 2>/dev/null || echo "placeholder@example.com")

# Destroy Terraform resources
terraform destroy \
  -var="aws_region=$AWS_REGION" \
  -var="admin_email=$ADMIN_EMAIL" \
  -var="db_password=$DB_PASSWORD" \
  -auto-approve

if [ $? -ne 0 ]; then
    echo "Failed to destroy infrastructure"
    echo "You may need to manually delete some resources or run:"
    echo "  terraform destroy -var='aws_region=$AWS_REGION' -var='admin_email=$ADMIN_EMAIL' -var='db_password=$DB_PASSWORD' -auto-approve"
    exit 1
fi

echo ""
echo "Destruction completed successfully!"
echo "All infrastructure has been removed from AWS."
