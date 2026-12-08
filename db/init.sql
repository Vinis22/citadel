-- Tabela agent_memory
CREATE TABLE agent_memory (
  id BIGSERIAL PRIMARY KEY,
  session_id VARCHAR(64) NOT NULL,
  summary TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Tabela audit_logs
CREATE TABLE audit_logs (
  id BIGSERIAL PRIMARY KEY,
  tool_name VARCHAR(60) NOT NULL,
  raw_args_masked TEXT NOT NULL,
  decision VARCHAR(15) NOT NULL CHECK (decision IN ('ALLOW', 'BLOCKED')),
  reason VARCHAR(200) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);