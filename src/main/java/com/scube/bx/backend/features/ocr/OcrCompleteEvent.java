package com.scube.bx.backend.features.ocr;

import com.scube.rabbit.core.fanout.publisher.IRabbitFanoutPublisher;

import java.util.UUID;

public record OcrCompleteEvent(UUID ocrUuid) implements IRabbitFanoutPublisher {}

