package com.cyberguard.incident;

import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {
    private final IncidentRepository incidents;
    public IncidentController(IncidentRepository incidents) { this.incidents = incidents; }

    @GetMapping public List<Incident> all() { return incidents.findAllByOrderByCreatedAtDesc(); }

    @GetMapping("/{id}")
    public ResponseEntity<?> one(@PathVariable Long id) {
        return incidents.findById(id).<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message","Incident not found")));
    }

    @PostMapping
    public ResponseEntity<Incident> create(@Valid @RequestBody IncidentRequest request, Authentication auth) {
        Incident incident = new Incident();
        apply(incident, request);
        incident.setCreatedBy(auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(incidents.save(incident));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody IncidentRequest request) {
        return incidents.findById(id).<ResponseEntity<?>>map(existing -> {
            apply(existing, request);
            return ResponseEntity.ok(incidents.save(existing));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message","Incident not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!incidents.existsById(id)) return ResponseEntity.notFound().build();
        incidents.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void apply(Incident incident, IncidentRequest request) {
        incident.setTitle(request.title()); incident.setDescription(request.description());
        incident.setType(request.type()); incident.setSeverity(request.severity());
        incident.setStatus(request.status() == null ? IncidentStatus.OPEN : request.status());
        incident.setSourceIp(request.sourceIp()); incident.setAffectedAsset(request.affectedAsset());
    }
}
