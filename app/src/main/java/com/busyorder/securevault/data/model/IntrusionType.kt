package com.busyorder.securevault.data.model

enum class IntrusionType {
    FAILED_BIOMETRIC,
    WRONG_PIN,
    UNAUTHORIZED_ACCESS,
    SESSION_TIMEOUT_BYPASS,
    UNKNOWN_ATTEMPT
}