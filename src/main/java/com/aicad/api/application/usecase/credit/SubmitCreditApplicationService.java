package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.view.CreditApplicationView;
import com.aicad.api.application.port.in.credit.SubmitCreditApplicationUseCase;
import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.application.port.out.EventPublisherPort;
import com.aicad.api.application.support.AggregatePersistenceSupport;
import com.aicad.api.application.support.CreditAggregateLoader;
import com.aicad.api.application.support.CreditViewMapper;
import com.aicad.api.domain.model.credit.CreditApplication;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class SubmitCreditApplicationService implements SubmitCreditApplicationUseCase {

    private final CreditApplicationRepositoryPort creditApplicationRepository;
    private final EventPublisherPort eventPublisher;
    private final Clock clock;

    @Override
    public CreditApplicationView submit(UUID applicationId) {
        CreditApplication application = CreditAggregateLoader.loadApplication(
                creditApplicationRepository, applicationId);

        application.submit(clock.instant());

        CreditApplication saved = AggregatePersistenceSupport.saveAndPublishEvents(
                application, creditApplicationRepository::save, eventPublisher);
        return CreditViewMapper.toView(saved);
    }
}
