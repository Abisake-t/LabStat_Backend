package com.scube.bx.backend.features.comparator.employee_class;

import com.scube.rabbit.core.fanout.publisher.IRabbitFanoutPublisher;

import java.util.UUID;

public record EmployeeClassRTQUpdatedEvent(UUID quoteUuid) implements IRabbitFanoutPublisher {}