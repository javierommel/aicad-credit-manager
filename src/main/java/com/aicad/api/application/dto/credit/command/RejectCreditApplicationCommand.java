package com.aicad.api.application.dto.credit.command;

import java.util.UUID;

public record RejectCreditApplicationCommand(
        UUID applicationId,
        String reason
) {
}
