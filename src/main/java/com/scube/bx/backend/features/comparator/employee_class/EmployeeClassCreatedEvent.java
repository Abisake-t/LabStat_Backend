package com.scube.bx.backend.features.comparator.employee_class;

import com.scube.rabbit.core.fanout.publisher.IRabbitFanoutPublisher;

import java.util.UUID;

public record EmployeeClassCreatedEvent(UUID uuid) implements IRabbitFanoutPublisher {}


