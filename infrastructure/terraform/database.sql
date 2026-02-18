-- Database Schema for Course Feedback System
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS feedback (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    description TEXT NOT NULL,
    grade INTEGER NOT NULL CHECK (grade >= 0 AND grade <= 10),
    urgency_status VARCHAR(20) NOT NULL CHECK (urgency_status IN ('HIGH', 'MODERATE', 'LOW')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    processed BOOLEAN DEFAULT FALSE,
    email_sent BOOLEAN DEFAULT FALSE
);

CREATE INDEX idx_feedback_created_at ON feedback(created_at);
CREATE INDEX idx_feedback_urgency_status ON feedback(urgency_status);
CREATE INDEX idx_feedback_processed ON feedback(processed);
CREATE INDEX idx_feedback_grade ON feedback(grade);

-- View for daily statistics
CREATE OR REPLACE VIEW daily_feedback_stats AS
SELECT
    DATE(created_at) as feedback_date,
    COUNT(*) as total_count,
    SUM(CASE WHEN urgency_status = 'HIGH' THEN 1 ELSE 0 END) as high_count,
    SUM(CASE WHEN urgency_status = 'MODERATE' THEN 1 ELSE 0 END) as moderate_count,
    SUM(CASE WHEN urgency_status = 'LOW' THEN 1 ELSE 0 END) as low_count
FROM feedback
GROUP BY DATE(created_at)
ORDER BY feedback_date DESC;

-- View for weekly statistics
CREATE OR REPLACE VIEW weekly_feedback_stats AS
SELECT
    DATE_TRUNC('week', created_at) as week_start,
    COUNT(*) as total_count,
    SUM(CASE WHEN urgency_status = 'HIGH' THEN 1 ELSE 0 END) as high_count,
    SUM(CASE WHEN urgency_status = 'MODERATE' THEN 1 ELSE 0 END) as moderate_count,
    SUM(CASE WHEN urgency_status = 'LOW' THEN 1 ELSE 0 END) as low_count,
    AVG(grade) as average_grade
FROM feedback
GROUP BY DATE_TRUNC('week', created_at)
ORDER BY week_start DESC;