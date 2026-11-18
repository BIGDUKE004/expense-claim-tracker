package com.elijah.expenseclaims.service;

import com.elijah.expenseclaims.data.models.ClaimStatus;
import com.elijah.expenseclaims.data.models.Employee;
import com.elijah.expenseclaims.data.models.ExpenseClaim;
import com.elijah.expenseclaims.data.models.Role;
import com.elijah.expenseclaims.data.repositories.ExpenseClaimRepository;
import com.elijah.expenseclaims.dto.request.ApproveRequest;
import com.elijah.expenseclaims.dto.request.ClaimRequest;
import com.elijah.expenseclaims.dto.request.RejectRequest;
import com.elijah.expenseclaims.dto.response.ClaimResponse;
import com.elijah.expenseclaims.event.ClaimEventPublisher;
import com.elijah.expenseclaims.exception.NotFoundException;
import com.elijah.expenseclaims.util.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ClaimServiceImpl implements ClaimService {
    @Autowired
    private ClaimEventPublisher eventPublisher;

    @Autowired
    private ExpenseClaimRepository claimRepository;

    @Autowired
    private AuthService authService;

    @Override
    @Transactional
    public ClaimResponse submit(Long actingEmployeeId, String accessKey, ClaimRequest request) {
        Employee employee = authService.authenticate(actingEmployeeId, accessKey);

        ExpenseClaim claim = Mapper.mapToClaim(request, employee);
        ExpenseClaim saved = claimRepository.save(claim);
        eventPublisher.claimSubmitted(saved);
        return ClaimResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> list(Long actingEmployeeId, String accessKey,
                                    ClaimStatus status, Long employeeId) {
        Employee caller = authService.authenticate(actingEmployeeId, accessKey);

        Long wantedEmployeeId = caller.getRole() == Role.MANAGER ? employeeId : caller.getId();

        List<ExpenseClaim> claims = claimRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        return claims.stream()
                .filter(c -> status == null || c.getStatus() == status)
                .filter(c -> wantedEmployeeId == null || c.getEmployee().getId().equals(wantedEmployeeId))
                .map(ClaimResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public ClaimResponse approve(Long actingEmployeeId, String accessKey,
                                 Long claimId, ApproveRequest request) {
        Employee manager = authService.requireManager(actingEmployeeId, accessKey);
        ExpenseClaim claim = findClaim(claimId);
        String reason = request == null ? null : request.reason();

        ClaimRules.checkCanDecide(claim.getEmployee().getId(), manager.getId(), claim.getStatus());
        ClaimRules.checkApprovalReason(claim.getAmount(), reason);

        return saveDecision(claim, ClaimStatus.APPROVED, reason, manager);
    }

    @Override
    @Transactional
    public ClaimResponse reject(Long actingEmployeeId, String accessKey,
                                Long claimId, RejectRequest request) {
        Employee manager = authService.requireManager(actingEmployeeId, accessKey);
        ExpenseClaim claim = findClaim(claimId);

        ClaimRules.checkCanDecide(claim.getEmployee().getId(), manager.getId(), claim.getStatus());

        return saveDecision(claim, ClaimStatus.REJECTED, request.reason(), manager);
    }

    private ExpenseClaim findClaim(Long claimId) {
        return claimRepository.findById(claimId)
                .orElseThrow(() -> new NotFoundException("Claim " + claimId + " not found"));
    }

    private ClaimResponse saveDecision(ExpenseClaim claim, ClaimStatus status,
                                       String reason, Employee manager) {
        claim.setStatus(status);
        claim.setDecisionReason(reason);
        claim.setDecidedBy(manager);
        claim.setDecidedAt(Instant.now());
        ExpenseClaim saved = claimRepository.save(claim);
        eventPublisher.claimDecided(saved, manager);
        return ClaimResponse.from(saved);
    }
}