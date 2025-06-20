package com.scube.bx.backend.features.comparator.employee_class;

import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.EmployeeClass;
import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.db.repository.EmployeeClassRepository;
import com.scube.rabbit.core.AmqpGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.scube.bx.backend.features.comparator.quote.JsonUtils.merge;
import static com.scube.bx.backend.features.comparator.quote.JsonUtils.unflatten;
import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.isNotEmptyMap;
import static io.micrometer.common.util.StringUtils.isNotEmpty;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeClassService extends AuditableEntityService<Long, EmployeeClass, EmployeeClassRepository>{
    private final AmqpGateway amqpGateway;

    public EmployeeClass update(UUID ecUuid, EmployeeClassPatchRequest request) {
        EmployeeClass employeeClass = findByUuidOrThrow(ecUuid);

        if (isNotEmpty(request.friendly())) {
            employeeClass.setFriendly(request.friendly());
        }

        if (isNotEmpty(request.name())) {
            employeeClass.setName(request.name());
        }

        if (isNotEmptyMap(request.classDetails())) {
            Map<String, Serializable> patched = merge(employeeClass.getRtq(), unflatten(request.classDetails()));
            employeeClass.setRtq(patched);
        }

        employeeClass = repository.save(employeeClass);

        if (isNotEmptyMap(request.classDetails())) {
            amqpGateway.publish(new EmployeeClassRTQUpdatedEvent(employeeClass.getUuid()));
        }

        return employeeClass;
    }

    @Transactional
    public void deleteByUuidForReal(UUID uuid) {
        Optional<EmployeeClass> optional = findByUuid(uuid);
        if (optional.isPresent()) {
            EmployeeClass ec = optional.get();
            Plan plan = ec.getPlan();
            if (plan != null) {
                plan.getEmployeeClasses().remove(ec);
            }

            delete(ec);
        }
    }
}
