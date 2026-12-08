package dev.alencar.cordon.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SandboxService {

    private final JdbcTemplate jdbcTemplate;
    private static final List<String> ALLOWED_TOOLS = List.of("read_table", "list_files", "check_health");
    private static final List<String> BLOCKED_PATTERNS = List.of("DROP ", "DELETE ", "TRUNCATE ", ".ENV", "RM -RF", "PASSWD");

    public SandboxService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Object> executeTool(String toolName, String args) {
        String tool = toolName == null ? "" : toolName;
        String raw = args == null ? "" : args;
        String masked = raw
            .replaceAll("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}", "[REDACTED_CPF]")
            .replaceAll("sk-[A-Za-z0-9_-]+", "[REDACTED_KEY]")
            .replaceAll("Bearer\\s+[A-Za-z0-9._-]+", "Bearer [REDACTED]");

        String upper = raw.toUpperCase();
        boolean unsafe = !ALLOWED_TOOLS.contains(tool) || BLOCKED_PATTERNS.stream().anyMatch(upper::contains);
        String decision = unsafe ? "BLOCKED" : "ALLOW";
        String reason = unsafe ? "Blocked by AllowlistGuard: unsafe operation or restricted resource" : "Executed safely inside non-root sandbox";

        jdbcTemplate.update(
            "INSERT INTO audit_logs (tool_name, raw_args_masked, decision, reason) VALUES (?, ?, ?, ?)",
            tool, masked, decision, reason
        );

        return Map.of("toolName", tool, "maskedArgs", masked, "decision", decision, "reason", reason);
    }

    public List<Map<String, Object>> getAuditLogs() {
        return jdbcTemplate.queryForList("SELECT id, tool_name AS \"toolName\", raw_args_masked AS \"maskedArgs\", decision, reason, created_at AS \"createdAt\" FROM audit_logs ORDER BY id DESC LIMIT 30");
    }
}
