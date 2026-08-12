package com.aicad.api.application.port.in.credit;

import com.aicad.api.application.dto.credit.command.ApproveCreditApplicationCommand;
import com.aicad.api.application.dto.credit.view.LoanView;

public interface ApproveCreditApplicationUseCase {

    LoanView approve(ApproveCreditApplicationCommand command);
}
