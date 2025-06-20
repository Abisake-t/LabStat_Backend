package com.scube.bx.backend.features.async_jobs;

import com.scube.bx.backend.db.entity.AsyncJob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AsyncJobDto {
    private UUID asyncJobUuid;
    private UUID sourceUuid;
    private Map<String, Serializable> result;
    private AsyncJob.Status status;
    private String exceptionDetails;
}
