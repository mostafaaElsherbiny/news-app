package com.example.result;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Result class to represent the outcome of an operation that can fail in expected ways.
 * Use this instead of exceptions for expected failures (e.g., "not found", "already exists").
 *
 * @param <T> The type of the success value
 */
public class Result<T> {
    private final T value;
    private final String error;
    private final boolean success;

    private Result(T value, String error, boolean success) {
        this.value = value;
        this.error = error;
        this.success = success;
    }

    /**
     * Create a successful result with a value.
     */
    public static <T> Result<T> ok(T value) {
        return new Result<>(value, null, true);
    }

    /**
     * Create a failed result with an error message.
     */
    public static <T> Result<T> failure(String error) {
        return new Result<>(null, error, false);
    }

    /**
     * Check if the result is successful.
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Check if the result is a failure.
     */
    public boolean isFailure() {
        return !success;
    }

    /**
     * Get the success value. Throws if this is a failure.
     */
    public T getValue() {
        if (!success) {
            throw new IllegalStateException("Cannot get value from a failed result");
        }
        return value;
    }

    /**
     * Get the error message. Throws if this is a success.
     */
    public String getError() {
        if (success) {
            throw new IllegalStateException("Cannot get error from a successful result");
        }
        return error;
    }

    /**
     * Get the value as an Optional.
     */
    public Optional<T> toOptional() {
        return success ? Optional.ofNullable(value) : Optional.empty();
    }

    /**
     * Map the success value to another type.
     */
    public <U> Result<U> map(Function<T, U> mapper) {
        if (success) {
            return Result.ok(mapper.apply(value));
        } else {
            return Result.failure(error);
        }
    }

    /**
     * Flat map to chain results.
     */
    public <U> Result<U> flatMap(Function<T, Result<U>> mapper) {
        if (success) {
            return mapper.apply(value);
        } else {
            return Result.failure(error);
        }
    }

    /**
     * Execute a consumer if successful.
     */
    public Result<T> ifSuccess(Consumer<T> consumer) {
        if (success) {
            consumer.accept(value);
        }
        return this;
    }

    /**
     * Execute a consumer if failed.
     */
    public Result<T> ifFailure(Consumer<String> consumer) {
        if (!success) {
            consumer.accept(error);
        }
        return this;
    }

    /**
     * Get value or return a default.
     */
    public T orElse(T defaultValue) {
        return success ? value : defaultValue;
    }

    /**
     * Get value or throw an exception.
     */
    public T orElseThrow(Function<String, RuntimeException> exceptionMapper) {
        if (success) {
            return value;
        } else {
            throw exceptionMapper.apply(error);
        }
    }

    @Override
    public String toString() {
        return success
            ? "Result.Success[" + value + "]"
            : "Result.Failure[" + error + "]";
    }
}
