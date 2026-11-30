package com.oreo.modulith.pagination.domain;

/** Page indices are zero-based and cannot be negative. */
public record PageIndex(int value) {
    public PageIndex { value = Math.max(0, value); }
}
