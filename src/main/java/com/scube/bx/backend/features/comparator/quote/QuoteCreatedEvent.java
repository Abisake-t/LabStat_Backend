package com.scube.bx.backend.features.comparator.quote;

import com.scube.rabbit.core.fanout.publisher.IRabbitFanoutPublisher;

import java.util.UUID;

public record QuoteCreatedEvent(UUID quoteUuid) implements IRabbitFanoutPublisher {}


