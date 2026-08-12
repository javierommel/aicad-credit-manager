package com.aicad.api.application.port.in.credit;

import com.aicad.api.application.dto.credit.view.InstallmentListView;

import java.util.UUID;

public interface GetLoanInstallmentsUseCase {

    InstallmentListView getByLoanId(UUID loanId);
}
