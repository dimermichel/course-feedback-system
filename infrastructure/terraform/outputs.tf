output "api_gateway_url" {
  description = "API Gateway endpoint URL"
  value       = "${aws_api_gateway_stage.prod.invoke_url}/feedback"
}

output "database_endpoint" {
  description = "RDS database endpoint"
  value       = aws_db_instance.postgres.endpoint
}

output "sns_topic_arn" {
  description = "SNS topic ARN"
  value       = aws_sns_topic.feedback_processing.arn
}

output "sqs_queue_url" {
  description = "SQS queue URL"
  value       = aws_sqs_queue.feedback_queue.url
}

output "feedback_handler_arn" {
  description = "Feedback handler Lambda ARN"
  value       = aws_lambda_function.feedback_handler.arn
}

output "critical_alert_arn" {
  description = "Critical alert Lambda ARN"
  value       = aws_lambda_function.critical_alert.arn
}

output "report_generator_arn" {
  description = "Report generator Lambda ARN"
  value       = aws_lambda_function.report_generator.arn
}