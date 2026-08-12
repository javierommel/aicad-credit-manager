package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.view.LoanView;
import com.aicad.api.application.port.in.credit.GetLoanUseCase;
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
public class GetLoanService implements GetLoanUseCase {

    private final LoanRepositoryPort loanRepository;

    @Override
    public LoanView getById(UUID loanId) {
        return CreditViewMapper.toView(CreditAggregateLoader.loadLoan(loanRepository, loanId));
    }
}
