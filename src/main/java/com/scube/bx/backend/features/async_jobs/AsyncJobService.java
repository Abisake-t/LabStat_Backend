package com.scube.bx.backend.features.async_jobs;

import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.bx.backend.db.entity.AsyncJob;
import com.scube.bx.backend.db.repository.AsyncJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.getMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class AsyncJobService extends AuditableEntityService<Long, AsyncJob, AsyncJobRepository> {

    public AsyncJob create(UUID sourceUuid) {
        AsyncJob asyncJob = new AsyncJob();
        asyncJob.setSourceUuid(sourceUuid);
        asyncJob.setStatus(AsyncJob.Status.IN_PROGRESS);
        return repository.save(asyncJob);
    }

    @Async
    public void start(AsyncJob asyncJob, Supplier<Object> executable) {
        try {
            Object result = executable.get();
            asyncJob.setResult(getMap(result));
            asyncJob.setStatus(AsyncJob.Status.COMPLETED);
        } catch (Exception e) {
            asyncJob.setStatus(AsyncJob.Status.FAILED);
            asyncJob.setExceptionDetails(e.getLocalizedMessage());
        } finally {
            repository.save(asyncJob);
        }
    }

    @Async
    public void start(UUID sourceUuid, Supplier<Object> executable) {
        AsyncJob asyncJob = create(sourceUuid);

        start(asyncJob, executable);
    }

    public List<AsyncJob> findBySourceUuid(UUID sourceUuid) {
        return repository.findBySourceUuidOrderByCreatedDateDesc(sourceUuid);
    }
}
