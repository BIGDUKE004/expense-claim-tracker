package com.elijah.expenseclaims.service;

import com.elijah.expenseclaims.data.models.ClaimStatus;
import com.elijah.expenseclaims.dto.request.ApproveRequest;
import com.elijah.expenseclaims.dto.request.ClaimRequest;
import com.elijah.expenseclaims.dto.request.RejectRequest;
import com.elijah.expenseclaims.dto.response.ClaimResponse;

import java.util.List;

public interface ClaimService {

    ClaimResponse submit(Long actingEmployeeId, String accessKey, ClaimRequest request);

    List<ClaimResponse> list(Long actingEmployeeId, String accessKey, ClaimStatus status, Long employeeId);

    ClaimResponse approve(Long actingEmployeeId, String accessKey, Long claimId, ApproveRequest request);

    ClaimResponse reject(Long actingEmployeeId, String accessKey, Long claimId, RejectRequest request);
}