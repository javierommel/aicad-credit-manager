package com.aicad.api.application.port.in.credit;

import com.aicad.api.application.dto.credit.view.LoanView;

import java.util.UUID;

public interface DisburseLoanUseCase {

    LoanView disburse(UUID loanId);
}
