package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.view.LoanView;
import com.aicad.api.application.port.in.credit.DisburseLoanUseCase;
import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.application.port.out.LoanRepositoryPort;
import com.aicad.api.application.support.AggregatePersistenceSupport;
import com.aicad.api.application.support.CreditAggregateLoader;
import com.aicad.api.application.support.CreditViewMapper;
import com.aicad.api.domain.model.credit.Loan;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class DisburseLoanService implements DisburseLoanUseCase {

    private final LoanRepositoryPort loanRepository;
    private final EventPublisherPort eventPublisher;
    private final Clock clock;

    @Override
    public LoanView disburse(UUID loanId) {
        Loan loan = CreditAggregateLoader.loadLoan(loanRepository, loanId);
        loan.disburse(clock.instant());

        Loan saved = AggregatePersistenceSupport.saveAndPublishEvents(
                loan, loanRepository::save, eventPublisher);
        return CreditViewMapper.toView(saved);
    }
}
