package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.view.InstallmentListView;
import com.aicad.api.application.port.in.credit.GetLoanInstallmentsUseCase;
import com.aicad.api.application.port.out.LoanRepositoryPort;
import com.aicad.api.application.support.CreditAggregateLoader;
import com.aicad.api.application.support.CreditViewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetLoanInstallmentsService implements GetLoanInstallmentsUseCase {

    private final LoanRepositoryPort loanRepository;

    @Override
    public InstallmentListView getByLoanId(UUID loanId) {
        return CreditViewMapper.toInstallmentListView(
                CreditAggregateLoader.loadLoan(loanRepository, loanId));
    }
}
