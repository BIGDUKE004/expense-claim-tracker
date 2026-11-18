package com.elijah.expenseclaims.controller;

import com.elijah.expenseclaims.data.models.ClaimStatus;
import com.elijah.expenseclaims.dto.request.ApproveRequest;
import com.elijah.expenseclaims.dto.request.ClaimRequest;
import com.elijah.expenseclaims.dto.request.RejectRequest;
import com.elijah.expenseclaims.dto.response.ClaimResponse;
import com.elijah.expenseclaims.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private static final String ID_HEADER = "X-Employee-Id";
    private static final String KEY_HEADER = "X-Access-Key";

    @Autowired
    private ClaimService claimService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submit(
            @RequestHeader(value = ID_HEADER, required = false) Long actingEmployeeId,
            @RequestHeader(value = KEY_HEADER, required = false) String accessKey,
            @Valid @RequestBody ClaimRequest request) {
        return claimService.submit(actingEmployeeId, accessKey, request);
    }

    @GetMapping
    public List<ClaimResponse> list(
            @RequestHeader(value = ID_HEADER, required = false) Long actingEmployeeId,
            @RequestHeader(value = KEY_HEADER, required = false) String accessKey,
            @RequestParam(required = false) ClaimStatus status,
            @RequestParam(required = false) Long employeeId) {
        return claimService.list(actingEmployeeId, accessKey, status, employeeId);
    }

    @PostMapping("/{id}/approve")
    public ClaimResponse approve(
            @RequestHeader(value = ID_HEADER, required = false) Long actingEmployeeId,
            @RequestHeader(value = KEY_HEADER, required = false) String accessKey,
            @PathVariable Long id,
            @Valid @RequestBody(required = false) ApproveRequest request) {
        return claimService.approve(actingEmployeeId, accessKey, id, request);
    }

    @PostMapping("/{id}/reject")
    public ClaimResponse reject(
            @RequestHeader(value = ID_HEADER, required = false) Long actingEmployeeId,
            @RequestHeader(value = KEY_HEADER, required = false) String accessKey,
            @PathVariable Long id,
            @Valid @RequestBody RejectRequest request) {
        return claimService.reject(actingEmployeeId, accessKey, id, request);
    }
}