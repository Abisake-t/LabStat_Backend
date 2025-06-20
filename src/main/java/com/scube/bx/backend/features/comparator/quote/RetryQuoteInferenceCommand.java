package com.scube.bx.backend.features.comparator.quote;

import com.scube.rabbit.core.fanout.publisher.IRabbitFanoutPublisher;

import java.util.UUID;

public record RetryQuoteInferenceCommand(UUID quoteUuid, String node) implements IRabbitFanoutPublisher {}
