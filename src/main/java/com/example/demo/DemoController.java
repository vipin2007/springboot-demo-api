package com.example.demo;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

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
        return Map.of("status", "UP", "service", "springboot-demo-api", "timestamp", Instant.now().toString());
    }

    @GetMapping("/api/greet")
    public Map<String, String> greet(@RequestParam(defaultValue = "Vipin") String name) {
        return Map.of("message", "Hello, " + name + "!", "source", "springboot-demo-api");
    }

    @GetMapping("/api/items")
    public List<Item> listItems() { return List.copyOf(items.values()); }

    @PostMapping("/api/items")
    public ResponseEntity<Item> createItem(@RequestBody ItemRequest req) {
        long id = idSeq.incrementAndGet();
        Item item = new Item(id, req.name(), req.status() == null ? "new" : req.status());
        items.put(id, item);
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @DeleteMapping("/api/items/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        return items.remove(id) == null ? ResponseEntity.notFound().build() : ResponseEntity.noContent().build();
    }

    public record Item(Long id, String name, String status) {}
    public record ItemRequest(String name, String status) {}
}
