terraform {
  backend "s3" {
    bucket         = "course-s3-feedback-terraform-state"
    key            = "terraform.tfstate"
    region         = "us-east-1"
    encrypt        = true
    dynamodb_table = "terraform-state-lock"
  }
}