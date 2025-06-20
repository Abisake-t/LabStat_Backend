package com.scube.bx.backend.features.comparator.plan;

import com.scube.rabbit.core.fanout.publisher.IRabbitFanoutPublisher;

import java.util.UUID;


public record PlanCreatedEvent(UUID planUuid) implements IRabbitFanoutPublisher {}