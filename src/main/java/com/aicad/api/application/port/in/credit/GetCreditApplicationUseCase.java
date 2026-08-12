package com.aicad.api.application.port.in.credit;

import com.aicad.api.application.dto.credit.view.CreditApplicationView;

import java.util.UUID;

public interface GetCreditApplicationUseCase {

    CreditApplicationView getById(UUID applicationId);
}
