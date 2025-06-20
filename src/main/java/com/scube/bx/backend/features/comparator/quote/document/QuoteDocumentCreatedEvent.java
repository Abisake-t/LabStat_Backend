package com.scube.bx.backend.features.comparator.quote.document;

import com.scube.rabbit.core.fanout.publisher.IRabbitFanoutPublisher;

import java.util.UUID;

public record QuoteDocumentCreatedEvent(UUID quoteDocumentUuid) implements IRabbitFanoutPublisher {}


