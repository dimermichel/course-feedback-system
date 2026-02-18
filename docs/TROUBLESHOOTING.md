# Troubleshooting Guide

## Common Issues

### Build Failures

**Issue**: Maven build fails

**Solution**:
```bash
cd feedback-handler
./mvnw clean install -U
```

### Terraform Errors

**Issue**: State lock error

**Solution**:
```bash
cd infrastructure/terraform
terraform force-unlock LOCK_ID
```

### GitHub Actions Failures

**Issue**: Deployment fails

**Solution**:
1. Check AWS credentials in Secrets
2. Verify IAM permissions
3. Check Terraform state

## Getting Help

Open an issue on GitHub with:
- Error message
- Steps to reproduce
- Environment (dev/prod)
