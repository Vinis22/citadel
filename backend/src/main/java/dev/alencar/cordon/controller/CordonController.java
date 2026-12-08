package dev.alencar.cordon.controller;

import dev.alencar.cordon.service.SandboxService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class CordonController {

    private final SandboxService sandboxService;

    public CordonController(SandboxService sandboxService) {
        this.sandboxService = sandboxService;
    }

    public record ExecuteRequest(String toolName, String args) {}

    @PostMapping("/agent/execute")
    public Map<String, Object> execute(@RequestBody ExecuteRequest req) {
        return sandboxService.executeTool(req.toolName(), req.args());
    }

    @GetMapping("/audit")
    public List<Map<String, Object>> audit() {
        return sandboxService.getAuditLogs();
    }
}
