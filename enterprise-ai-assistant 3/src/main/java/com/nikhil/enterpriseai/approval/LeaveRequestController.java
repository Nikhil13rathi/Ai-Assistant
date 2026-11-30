package com.nikhil.enterpriseai.approval;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {
    private final LeaveRequestService service;
    public LeaveRequestController(LeaveRequestService service) { this.service=service; }
    public record SubmitRequest(@NotNull LocalDate startDate, @NotNull LocalDate endDate,
        @NotBlank @Size(max=1000) String reason, @Size(max=100) String idempotencyKey, boolean confirmed) {}
    public record DecisionRequest(@NotBlank String decision, @Size(max=500) String comment) {}

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequest submit(@Valid @RequestBody SubmitRequest request) {
        if (!request.confirmed()) throw new IllegalArgumentException("Explicit confirmation is required before submitting a leave request.");
        return service.submit(request.startDate(),request.endDate(),request.reason(),request.idempotencyKey());
    }
    @GetMapping("/mine") public List<LeaveRequest> mine() { return service.mine(); }
    @PostMapping("/{id}/decision") public LeaveRequest decide(@PathVariable String id,
        @Valid @RequestBody DecisionRequest request) {
        return service.decide(id,request.decision(),request.comment());
    }
}
