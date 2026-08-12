package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.command.CreateCreditApplicationCommand;
import com.aicad.api.application.dto.credit.view.CreditApplicationView;
import com.aicad.api.application.exception.CustomerNotFoundException;
import com.aicad.api.application.port.in.credit.CreateCreditApplicationUseCase;
import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.application.port.out.CustomerProfilePort;
import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.application.support.AggregatePersistenceSupport;
import com.aicad.api.application.support.CreditViewMapper;
import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@Transactional
@RequiredArgsConstructor
public class CreateCreditApplicationService implements CreateCreditApplicationUseCase {

    private final CreditApplicationRepositoryPort creditApplicationRepository;
    private final CustomerProfilePort customerProfilePort;
    private final EventPublisherPort eventPublisher;
    private final Clock clock;

    @Override
    public CreditApplicationView create(CreateCreditApplicationCommand command) {
        CustomerId customerId = CustomerId.of(command.customerId());
        if (!customerProfilePort.exists(customerId)) {
            throw new CustomerNotFoundException("Customer not found: " + command.customerId());
        }

        CreditApplication application = CreditApplication.create(
                customerId,
                Money.ofPositive(command.requestedAmount(), command.currency()),
                Term.of(command.termMonths()),
                command.purpose(),
                clock.instant()
        );

        CreditApplication saved = AggregatePersistenceSupport.saveAndPublishEvents(
                application, creditApplicationRepository::save, eventPublisher);
        return CreditViewMapper.toView(saved);
    }
}
