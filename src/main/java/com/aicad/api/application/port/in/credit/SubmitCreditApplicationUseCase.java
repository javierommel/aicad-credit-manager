package com.aicad.api.application.port.in.credit;

import com.aicad.api.application.dto.credit.view.CreditApplicationView;

import java.util.UUID;

public interface SubmitCreditApplicationUseCase {

    CreditApplicationView submit(UUID applicationId);
}
