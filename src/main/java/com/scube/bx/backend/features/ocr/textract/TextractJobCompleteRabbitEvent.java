package com.scube.bx.backend.features.ocr.textract;

import com.scube.ai.lib.ocr.aws.textract.sqs.TextractMessage;
import com.scube.rabbit.core.fanout.publisher.IRabbitFanoutPublisher;

public record TextractJobCompleteRabbitEvent(TextractMessage textractMessage) implements IRabbitFanoutPublisher {}
