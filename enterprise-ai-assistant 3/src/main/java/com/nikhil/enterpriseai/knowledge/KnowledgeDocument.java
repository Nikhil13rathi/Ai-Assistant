package com.nikhil.enterpriseai.knowledge;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="knowledge_documents")
public class KnowledgeDocument {
    @Id private String id=UUID.randomUUID().toString();
    @Column(nullable=false) private String title;
    @Column(nullable=false,columnDefinition="text") private String content;
    @Column(nullable=false) private String accessLevel;
    private String department;
    @Column(nullable=false) private String status="PENDING";
    @Column(length=12000) private String vectorChunkIds;
    @Column(nullable=false) private String submittedBy;
    private String approvedBy;
    private Instant approvedAt;
    @Column(nullable=false) private Instant createdAt=Instant.now();
    protected KnowledgeDocument() {}
    public KnowledgeDocument(String title,String content,String accessLevel,String department,String submittedBy) {
        this.title=title; this.content=content; this.accessLevel=accessLevel;
        this.department=department; this.submittedBy=submittedBy;
    }
    public String getId(){return id;} public String getTitle(){return title;}
    public String getContent(){return content;} public String getAccessLevel(){return accessLevel;}
    public String getDepartment(){return department;} public String getStatus(){return status;}
    public String getVectorChunkIds(){return vectorChunkIds;} public String getSubmittedBy(){return submittedBy;}
    public String getApprovedBy(){return approvedBy;} public Instant getApprovedAt(){return approvedAt;}
    public Instant getCreatedAt(){return createdAt;}
    public void setVectorChunkIds(String ids){this.vectorChunkIds=ids;}
    public void approve(String actor){ if(!"PENDING".equals(status)) throw new IllegalStateException("Only pending documents can be approved."); status="APPROVED"; approvedBy=actor; approvedAt=Instant.now(); }
    public void reject(){ if(!"PENDING".equals(status)) throw new IllegalStateException("Only pending documents can be rejected."); status="REJECTED"; }
}
