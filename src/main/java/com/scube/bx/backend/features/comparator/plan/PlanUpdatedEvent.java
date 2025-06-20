package com.scube.bx.backend.features.comparator.plan;

import com.scube.rabbit.core.fanout.publisher.IRabbitFanoutPublisher;

import java.util.List;
import java.util.UUID;


public record PlanUpdatedEvent(UUID planUuid, List<UUID> newEmployeeClasses) implements IRabbitFanoutPublisher {}