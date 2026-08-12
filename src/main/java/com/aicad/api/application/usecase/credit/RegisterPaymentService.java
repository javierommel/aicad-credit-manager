package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.command.RegisterPaymentCommand;
import com.aicad.api.application.dto.credit.view.PaymentView;
import com.aicad.api.application.port.in.credit.RegisterPaymentUseCase;
import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.application.port.out.LoanRepositoryPort;
import com.aicad.api.application.port.out.PaymentRepositoryPort;
import com.aicad.api.application.support.AggregatePersistenceSupport;
import com.aicad.api.application.support.CreditAggregateLoader;
import com.aicad.api.application.support.CreditViewMapper;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.domain.model.credit.value.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@Transactional
@RequiredArgsConstructor
public class RegisterPaymentService implements RegisterPaymentUseCase {

    private final LoanRepositoryPort loanRepository;
    private final PaymentRepositoryPort paymentRepository;
    private final EventPublisherPort eventPublisher;
    private final Clock clock;

    @Override
    public PaymentView register(RegisterPaymentCommand command) {
        return paymentRepository.findByLoanIdAndReference(command.loanId(), command.reference())
                .map(CreditViewMapper::toView)
                .orElseGet(() -> registerNewPayment(command));
    }

    private PaymentView registerNewPayment(RegisterPaymentCommand command) {
        Loan loan = CreditAggregateLoader.loadLoan(loanRepository, command.loanId());
        Money amount = Money.ofPositive(command.amount(), command.currency());

        Payment payment = Payment.register(command.loanId(), amount, command.reference(), clock);
        loan.registerPayment(payment);

        Payment savedPayment = AggregatePersistenceSupport.saveAndPublishEvents(
                payment, paymentRepository::save, eventPublisher);
        AggregatePersistenceSupport.saveAndPublishEvents(loan, loanRepository::save, eventPublisher);

        return CreditViewMapper.toView(savedPayment);
    }
}
