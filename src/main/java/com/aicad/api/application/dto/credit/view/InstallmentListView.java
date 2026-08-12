package com.aicad.api.application.dto.credit.view;

import java.util.List;
import java.util.UUID;

public record InstallmentListView(
        UUID loanId,
        List<InstallmentView> installments
) {
}
