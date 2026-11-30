package com.nikhil.enterpriseai.knowledge;

import com.nikhil.enterpriseai.security.CurrentUser;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.stereotype.Component;

@Component
public class DocumentAccessPolicy {
    private final CurrentUser currentUser;
    public DocumentAccessPolicy(CurrentUser currentUser) { this.currentUser = currentUser; }

    public SearchRequest searchRequest(String question, int topK) {
        StringBuilder filter = new StringBuilder("accessLevel == 'ALL_EMPLOYEES'");
        String department = currentUser.department();
        if (department != null && !department.isBlank()) {
            filter.append(" || (accessLevel == 'DEPARTMENT' && department == '")
                .append(escape(department)).append("')");
        }
        if (currentUser.roles().contains("HR_ADMIN")) {
            filter.append(" || accessLevel == 'HR_ONLY'");
        }
        filter.insert(0, "(").append(") && status == 'APPROVED'");
        return SearchRequest.builder().query(question).topK(topK)
            .filterExpression(filter.toString()).build();
    }

    private String escape(String value) { return value.replace("\\", "\\\\").replace("'", "\\'"); }
}
