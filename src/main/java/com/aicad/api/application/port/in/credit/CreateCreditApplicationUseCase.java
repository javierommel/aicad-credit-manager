package com.aicad.api.application.port.in.credit;

import com.aicad.api.application.dto.credit.command.CreateCreditApplicationCommand;
import com.aicad.api.application.dto.credit.view.CreditApplicationView;

public interface CreateCreditApplicationUseCase {

    CreditApplicationView create(CreateCreditApplicationCommand command);
}
