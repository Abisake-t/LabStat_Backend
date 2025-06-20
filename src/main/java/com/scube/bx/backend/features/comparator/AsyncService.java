package com.scube.bx.backend.features.comparator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncService {
    @Async
    public <R> CompletableFuture<R> doAsync(Supplier<R> supplier) {
        return CompletableFuture.completedFuture(supplier.get());
    }
}