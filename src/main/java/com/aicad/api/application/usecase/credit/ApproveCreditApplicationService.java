package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.command.ApproveCreditApplicationCommand;
import com.aicad.api.application.dto.credit.view.LoanView;
import com.aicad.api.application.port.in.credit.ApproveCreditApplicationUseCase;
import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.application.port.out.LoanRepositoryPort;
import com.aicad.api.application.support.AggregatePersistenceSupport;
import com.aicad.api.application.support.CreditAggregateLoader;
import com.aicad.api.application.support.CreditViewMapper;
import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
@Transactional
@RequiredArgsConstructor
public class ApproveCreditApplicationService implements ApproveCreditApplicationUseCase {

    private final CreditApplicationRepositoryPort creditApplicationRepository;
    private final LoanRepositoryPort loanRepository;
    private final EventPublisherPort eventPublisher;
    private final Clock clock;

    @Override
    public LoanView approve(ApproveCreditApplicationCommand command) {
        CreditApplication application = CreditAggregateLoader.loadApplication(
                creditApplicationRepository, command.applicationId());

        Money approvedAmount = Money.ofPositive(command.approvedAmount(), command.currency());
        InterestRate interestRate = InterestRate.of(command.annualInterestRate());
        var now = clock.instant();

        application.approve(approvedAmount, interestRate, now);

        Loan loan = Loan.createFromApprovedApplication(
                application,
                approvedAmount,
                interestRate,
                resolveFirstDueDate(now),
                now
        );

        AggregatePersistenceSupport.saveAndPublishEvents(
                application, creditApplicationRepository::save, eventPublisher);
        Loan savedLoan = AggregatePersistenceSupport.saveAndPublishEvents(
                loan, loanRepository::save, eventPublisher);

        return CreditViewMapper.toView(savedLoan);
    }

    private LocalDate resolveFirstDueDate(java.time.Instant now) {
        return LocalDate.ofInstant(now, ZoneOffset.UTC).plusMonths(1);
    }
}
