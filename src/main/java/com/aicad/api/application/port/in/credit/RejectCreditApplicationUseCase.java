package com.aicad.api.application.port.in.credit;

import com.aicad.api.application.dto.credit.command.RejectCreditApplicationCommand;
import com.aicad.api.application.dto.credit.view.CreditApplicationView;

public interface RejectCreditApplicationUseCase {

    CreditApplicationView reject(RejectCreditApplicationCommand command);
}
