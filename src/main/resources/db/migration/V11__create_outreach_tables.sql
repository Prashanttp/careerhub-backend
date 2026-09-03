-- V11: Create tables for AI Outbound Job Engine (Outreach Profile, Leads, Messages)

CREATE TABLE candidate_outreach_profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    raw_resume_text TEXT,
    resume_file_path VARCHAR(512),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE candidate_outreach_profile_skills (
    profile_id BIGINT NOT NULL REFERENCES candidate_outreach_profiles(id) ON DELETE CASCADE,
    skill VARCHAR(255) NOT NULL
);

CREATE TABLE candidate_outreach_profile_target_titles (
    profile_id BIGINT NOT NULL REFERENCES candidate_outreach_profiles(id) ON DELETE CASCADE,
    target_title VARCHAR(255) NOT NULL
);

CREATE TABLE outreach_leads (
    id BIGSERIAL PRIMARY KEY,
    candidate_profile_id BIGINT REFERENCES candidate_outreach_profiles(id) ON DELETE SET NULL,
    company_name VARCHAR(255) NOT NULL,
    role_title VARCHAR(255) NOT NULL,
    job_description TEXT,
    contact_email VARCHAR(255) NOT NULL,
    source_url VARCHAR(512),
    status VARCHAR(50) NOT NULL DEFAULT 'DISCOVERED',
    match_score DOUBLE PRECISION,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outreach_messages (
    id BIGSERIAL PRIMARY KEY,
    outreach_lead_id BIGINT NOT NULL UNIQUE REFERENCES outreach_leads(id) ON DELETE CASCADE,
    email_subject VARCHAR(512),
    email_body_html TEXT,
    resume_attachment_path VARCHAR(512),
    sent_timestamp TIMESTAMP WITH TIME ZONE,
    gmail_message_id VARCHAR(255),
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_outreach_leads_status ON outreach_leads(status);
CREATE INDEX idx_outreach_leads_candidate_profile ON outreach_leads(candidate_profile_id);
CREATE INDEX idx_outreach_messages_lead ON outreach_messages(outreach_lead_id);
