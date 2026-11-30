package com.nikhil.enterpriseai.knowledge;

import com.nikhil.enterpriseai.audit.AuditService;
import com.nikhil.enterpriseai.security.AuthorizationService;
import com.nikhil.enterpriseai.security.CurrentUser;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class KnowledgeDocumentService {
    private final KnowledgeDocumentRepository repository;
    private final VectorStore vectorStore;
    private final AuthorizationService authorization;
    private final CurrentUser currentUser;
    private final AuditService audit;

    public KnowledgeDocumentService(KnowledgeDocumentRepository repository, VectorStore vectorStore,
        AuthorizationService authorization, CurrentUser currentUser, AuditService audit) {
        this.repository=repository; this.vectorStore=vectorStore; this.authorization=authorization;
        this.currentUser=currentUser; this.audit=audit;
    }

    @Transactional
    public KnowledgeDocument ingest(String title,String content,String accessLevel,String department) {
        authorization.requireAnyRole("AI_ADMIN","HR_ADMIN");
        KnowledgeDocument record=repository.save(new KnowledgeDocument(title,content,accessLevel,department,currentUser.subject()));
        List<Document> chunks=buildChunks(record,false);
        vectorStore.add(chunks);
        record.setVectorChunkIds(chunks.stream().map(Document::getId).reduce((a,b)->a+","+b).orElse(""));
        audit.record("DOCUMENT_INGESTED","KNOWLEDGE_DOCUMENT",record.getId(),"PENDING",
            "title=" + title + ", chunks=" + chunks.size());
        return record;
    }

    @Transactional
    public KnowledgeDocument approve(String id) {
        authorization.requireAnyRole("HR_ADMIN");
        KnowledgeDocument record=repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Document not found."));
        if (!"PENDING".equals(record.getStatus())) throw new IllegalStateException("Only pending documents can be approved.");
        deleteOldVectors(record);
        record.approve(currentUser.subject());
        List<Document> approvedChunks=buildChunks(record,true);
        vectorStore.add(approvedChunks);
        record.setVectorChunkIds(approvedChunks.stream().map(Document::getId).reduce((a,b)->a+","+b).orElse(""));
        audit.record("DOCUMENT_APPROVED","KNOWLEDGE_DOCUMENT",id,"APPROVED","Approved document chunks indexed with access metadata.");
        return record;
    }

    @Transactional
    public KnowledgeDocument reject(String id) {
        authorization.requireAnyRole("HR_ADMIN");
        KnowledgeDocument record=repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Document not found."));
        if (!"PENDING".equals(record.getStatus())) throw new IllegalStateException("Only pending documents can be rejected.");
        deleteOldVectors(record);
        record.reject();
        audit.record("DOCUMENT_REJECTED","KNOWLEDGE_DOCUMENT",id,"REJECTED","Document vectors removed.");
        return record;
    }

    private void deleteOldVectors(KnowledgeDocument record) {
        if (record.getVectorChunkIds()!=null && !record.getVectorChunkIds().isBlank())
            vectorStore.delete(Arrays.asList(record.getVectorChunkIds().split(",")));
    }

    private List<Document> buildChunks(KnowledgeDocument record, boolean approved) {
        List<String> parts=split(record.getContent(),1200,150);
        List<Document> docs=new ArrayList<>();
        for(String part:parts) {
            Map<String,Object> metadata=new HashMap<>();
            metadata.put("source",record.getTitle()); metadata.put("documentId",record.getId());
            metadata.put("status",approved ? "APPROVED" : "PENDING");
            metadata.put("accessLevel",record.getAccessLevel());
            if(record.getDepartment()!=null) metadata.put("department",record.getDepartment());
            docs.add(new Document(part,metadata));
        }
        return docs;
    }

    private List<String> split(String input,int size,int overlap) {
        String text=input.trim().replaceAll("\\s+"," ");
        List<String> chunks=new ArrayList<>();
        for(int start=0;start<text.length();start+=size-overlap) {
            int end=Math.min(start+size,text.length()); chunks.add(text.substring(start,end));
            if(end==text.length()) break;
        }
        return chunks;
    }
}
