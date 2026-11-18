package com.elijah.expenseclaims.data.repositories;
import com.elijah.expenseclaims.data.models.ClaimStatus;
import com.elijah.expenseclaims.data.models.ExpenseClaim;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseClaimRepository extends JpaRepository<ExpenseClaim, Long> {
    List<ExpenseClaim> findByStatus(ClaimStatus status, Sort sort);
    List<ExpenseClaim> findByEmployeeId(Long employeeId, Sort sort);
    List<ExpenseClaim> findByStatusAndEmployeeId(ClaimStatus status, Long employeeId, Sort sort);

}
