CREATE TABLE agent_conversations (
    id UUID PRIMARY KEY,
    session_id VARCHAR(120) NOT NULL,
    ip_hash VARCHAR(128),
    user_agent_hash VARCHAR(128),
    state VARCHAR(50) NOT NULL,
    primary_category VARCHAR(80),
    secondary_category VARCHAR(80),
    confidence VARCHAR(20),
    lead_intent VARCHAR(20),
    message_count INTEGER NOT NULL,
    limit_warning_sent BOOLEAN NOT NULL,
    contact_required BOOLEAN NOT NULL,
    summary_generated BOOLEAN NOT NULL,
    lead_id UUID,
    started_at TIMESTAMP NOT NULL,
    last_message_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    closed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE agent_messages (
    id UUID PRIMARY KEY,
    conversation_id UUID NOT NULL REFERENCES agent_conversations(id),
    role VARCHAR(30) NOT NULL,
    content TEXT NOT NULL,
    raw_model_response JSONB,
    state_after_message VARCHAR(50),
    primary_category VARCHAR(80),
    lead_intent VARCHAR(20),
    token_input_count INTEGER,
    token_output_count INTEGER,
    model_name VARCHAR(80),
    blocked_by_limit BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE leads (
    id UUID PRIMARY KEY,
    source VARCHAR(50) NOT NULL,
    conversation_id UUID REFERENCES agent_conversations(id),
    status VARCHAR(50) NOT NULL,
    name VARCHAR(160) NOT NULL,
    company VARCHAR(180) NOT NULL,
    email VARCHAR(180) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    preferred_contact_channel VARCHAR(50),
    preferred_contact_time VARCHAR(120),
    project_location VARCHAR(180),
    customer_type VARCHAR(80),
    urgency VARCHAR(30),
    detected_service VARCHAR(120),
    primary_category VARCHAR(80),
    secondary_category VARCHAR(80),
    initial_message TEXT,
    summary TEXT,
    notes TEXT,
    privacy_consent BOOLEAN NOT NULL,
    notified_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE lead_diagnoses (
    id UUID PRIMARY KEY,
    lead_id UUID NOT NULL REFERENCES leads(id),
    conversation_id UUID REFERENCES agent_conversations(id),
    main_need TEXT NOT NULL,
    context TEXT,
    suggested_service VARCHAR(160),
    recommended_next_step TEXT,
    detected_pain_points JSONB,
    detected_requirements JSONB,
    missing_information JSONB,
    confidence VARCHAR(20),
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE rate_limit_events (
    id UUID PRIMARY KEY,
    session_id VARCHAR(120),
    ip_hash VARCHAR(128),
    conversation_id UUID REFERENCES agent_conversations(id),
    event_type VARCHAR(80) NOT NULL,
    limit_value INTEGER,
    actual_value INTEGER,
    window_seconds INTEGER,
    created_at TIMESTAMP NOT NULL
);

ALTER TABLE agent_conversations
    ADD CONSTRAINT fk_agent_conversations_lead
    FOREIGN KEY (lead_id) REFERENCES leads(id);

CREATE INDEX idx_agent_conversations_session_id ON agent_conversations(session_id);
CREATE INDEX idx_agent_conversations_ip_hash ON agent_conversations(ip_hash);
CREATE INDEX idx_agent_conversations_state ON agent_conversations(state);
CREATE INDEX idx_agent_conversations_last_message_at ON agent_conversations(last_message_at);

CREATE INDEX idx_agent_messages_conversation_id ON agent_messages(conversation_id);
CREATE INDEX idx_agent_messages_created_at ON agent_messages(created_at);

CREATE INDEX idx_leads_source ON leads(source);
CREATE INDEX idx_leads_status ON leads(status);
CREATE INDEX idx_leads_created_at ON leads(created_at);
CREATE INDEX idx_leads_primary_category ON leads(primary_category);
CREATE INDEX idx_leads_email ON leads(email);

CREATE INDEX idx_rate_limit_events_session_id ON rate_limit_events(session_id);
CREATE INDEX idx_rate_limit_events_ip_hash ON rate_limit_events(ip_hash);
CREATE INDEX idx_rate_limit_events_created_at ON rate_limit_events(created_at);
