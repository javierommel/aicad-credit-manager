package com.aicad.api.application.port.in.credit;

import com.aicad.api.application.dto.credit.command.RegisterPaymentCommand;
import com.aicad.api.application.dto.credit.view.PaymentView;

public interface RegisterPaymentUseCase {

    PaymentView register(RegisterPaymentCommand command);
}
