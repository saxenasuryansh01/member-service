package com.twinrivers.member_service.service;

import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;
import com.twinrivers.member_service.entity.IdempotencyRecord;
import com.twinrivers.member_service.repository.IdempotencyRepository;
import com.twinrivers.member_service.util.RequestHashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyRepository idempotencyRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public <T> T execute(
            String idempotencyKey,
            String requestBody,
            JavaType responseType,
            Supplier<T> operation) {

        String requestHash = RequestHashUtil.generateHash(requestBody);

        var existingRecord = idempotencyRepository
                .findByIdempotencyKey(idempotencyKey);

        if (existingRecord.isPresent()) {

            IdempotencyRecord record = existingRecord.get();

            if (!record.getRequestHash().equals(requestHash)) {
                throw new OptimisticLockingFailureException(
                        "Idempotency key already used with a different payload"
                );
            }

            try {
                return objectMapper.readValue(
                        record.getResponseBody(),
                        responseType
                );
            } catch (Exception ex) {
                throw new IllegalStateException(
                        "Unable to read stored idempotent response", ex
                );
            }
        }

        T response = operation.get();

        try {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setIdempotencyKey(idempotencyKey);
            record.setRequestHash(requestHash);
            record.setResponseBody(objectMapper.writeValueAsString(response));
            record.setCreatedAt(LocalDateTime.now());

            idempotencyRepository.saveAndFlush(record);

            return response;

        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Unable to save idempotency record", ex
            );
        }
    }
}