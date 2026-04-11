package com.example.util;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public class Result<T> {
    private final T value;
    private final String error;
    private final boolean success;

    private Result(T value, String error, boolean success) {
        this.value = value;
        this.error = error;
        this.success = success;
    }

    public static <T> Result<T> ok(T value) {
        return new Result<>(value, null, true);
    }

    public static <T> Result<T> failure(String error) {
        return new Result<>(null, error, false);
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isFailure() {
        return !success;
    }

    public T getValue() {
        if (!success) {
            throw new IllegalStateException("Cannot get value from a failed result");
        }
        return value;
    }

    public String getError() {
        if (success) {
            throw new IllegalStateException("Cannot get error from a successful result");
        }
        return error;
    }

    public Optional<T> toOptional() {
        return success ? Optional.ofNullable(value) : Optional.empty();
    }

    public <U> Result<U> map(Function<T, U> mapper) {
        if (success) {
            return Result.ok(mapper.apply(value));
        } else {
            return Result.failure(error);
        }
    }

    public <U> Result<U> flatMap(Function<T, Result<U>> mapper) {
        if (success) {
            return mapper.apply(value);
        } else {
            return Result.failure(error);
        }
    }

    public Result<T> ifSuccess(Consumer<T> consumer) {
        if (success) {
            consumer.accept(value);
        }
        return this;
    }

    public Result<T> ifFailure(Consumer<String> consumer) {
        if (!success) {
            consumer.accept(error);
        }
        return this;
    }

    public T orElse(T defaultValue) {
        return success ? value : defaultValue;
    }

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
