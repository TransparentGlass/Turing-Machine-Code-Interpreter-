package com.tmci.runtime;

public enum ExecutionStatus {
    RUNNING,
    ERROR,
    HALTED,
    LIMIT_REACHED,
    IDLE,
    // Retained as an API alias for existing code.
    SUCCESS
}
