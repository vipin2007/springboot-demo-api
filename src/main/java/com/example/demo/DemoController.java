package com.example.demo;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {
    private final Map<Long, Item> items = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(2);

    public DemoController() {
        items.put(1L, new Item(1L, "mcp-server", "ready"));
        items.put(2L, new Item(2L, "ci-pipeline", "active"));
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "springboot-demo-api");
        body.put("timestamp", Instant.now().toString());
        return body;
    }

    @GetMapping("/api/greet")
    public Map<String, String> greet(@RequestParam(name = "name", required = false, defaultValue = "Vipin") String name) {
        String safeName = (name == null || name.isBlank()) ? "Vipin" : name.trim();
        Map<String, String> body = new LinkedHashMap<>();
        body.put("message", "Hello, " + safeName + "!");
        body.put("source", "springboot-demo-api");
        return body;
    }

    @GetMapping("/api/items")
    public List<Item> listItems() {
        return List.copyOf(items.values());
    }

    @PostMapping("/api/items")
    public ResponseEntity<Item> createItem(@RequestBody ItemRequest req) {
        long id = idSeq.incrementAndGet();
        String status = (req == null || req.status() == null || req.status().isBlank()) ? "new" : req.status();
        String itemName = (req == null || req.name() == null) ? "" : req.name();
        Item item = new Item(id, itemName, status);
        items.put(id, item);
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @DeleteMapping("/api/items/{id}")
    public ResponseEntity<Map<String, Object>> deleteItem(@PathVariable Long id) {
        Item removed = items.remove(id);
        if (removed == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("deleted", false, "id", id, "reason", "not_found"));
        }
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }

    public record Item(Long id, String name, String status) {}
    public record ItemRequest(String name, String status) {}
}