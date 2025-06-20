package com.scube.bx.backend.features.ocr.textract;

import com.scube.ai.lib.ocr.aws.textract.event.TextractJobCompleteEvent;
import com.scube.ai.lib.ocr.aws.textract.sqs.TextractMessage;
import com.scube.auth.library.ITokenService;
import com.scube.multi.tenant.TenantContext;
import com.scube.rabbit.core.AmqpGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class TextractJobCompleteEventListener {
    private final ITokenService tokenService;
    private final AmqpGateway amqpGateway;

    @EventListener
    public void handleTextractJobCompleteEvent(TextractJobCompleteEvent event) {
        log.info("TextractJobCompleteEvent received: {}", event.getTextractMessage());
        TextractMessage textractMessage = event.getTextractMessage();

        String tenant = textractMessage.getJobTag();

        TenantContext.setTenantId(tenant);
        tokenService.getNewTokenAndAuthenticate(tenant);

        amqpGateway.publish(new TextractJobCompleteRabbitEvent(textractMessage));

        TenantContext.clear();
    }
}
