package com.nikhil.enterpriseai.knowledge;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {
  private final KnowledgeDocumentService service;
  public KnowledgeController(KnowledgeDocumentService service){this.service=service;}

  public record IngestRequest(@NotBlank @Size(max=100) String title,
      @NotBlank @Size(max=30000) String content,
      @Size(max=80) String department,
      @Size(max=40) String accessLevel) {}

  @PostMapping("/ingest")
  @ResponseStatus(HttpStatus.CREATED)
  public Map<String,Object> ingest(@Valid @RequestBody IngestRequest request) {
    String level=request.accessLevel()==null ? "ALL_EMPLOYEES" : request.accessLevel().toUpperCase(Locale.ROOT);
    if(!Set.of("ALL_EMPLOYEES","DEPARTMENT","HR_ONLY").contains(level))
      throw new IllegalArgumentException("accessLevel must be ALL_EMPLOYEES, DEPARTMENT or HR_ONLY");
    if("DEPARTMENT".equals(level) && (request.department()==null || request.department().isBlank()))
      throw new IllegalArgumentException("department is required for DEPARTMENT access");
    KnowledgeDocument saved=service.ingest(request.title(),request.content(),level,request.department());
    return Map.of("documentId",saved.getId(),"title",saved.getTitle(),"status",saved.getStatus(),
        "message","Document indexed but excluded from RAG until approved.");
  }

  @PostMapping("/{id}/approve")
  public Map<String,Object> approve(@PathVariable String id) {
    KnowledgeDocument d=service.approve(id);
    return Map.of("documentId",d.getId(),"status",d.getStatus());
  }

  @PostMapping("/{id}/reject")
  public Map<String,Object> reject(@PathVariable String id) {
    KnowledgeDocument d=service.reject(id);
    return Map.of("documentId",d.getId(),"status",d.getStatus());
  }
}
