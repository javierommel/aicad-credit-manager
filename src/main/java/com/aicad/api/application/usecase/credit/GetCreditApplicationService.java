package com.aicad.api.application.usecase.credit;

import com.aicad.api.application.dto.credit.view.CreditApplicationView;
import com.aicad.api.application.port.in.credit.GetCreditApplicationUseCase;
import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.application.support.CreditAggregateLoader;
import com.aicad.api.application.support.CreditViewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetCreditApplicationService implements GetCreditApplicationUseCase {

    private final CreditApplicationRepositoryPort creditApplicationRepository;

    @Override
    public CreditApplicationView getById(UUID applicationId) {
        return CreditViewMapper.toView(
                CreditAggregateLoader.loadApplication(creditApplicationRepository, applicationId));
    }
}
