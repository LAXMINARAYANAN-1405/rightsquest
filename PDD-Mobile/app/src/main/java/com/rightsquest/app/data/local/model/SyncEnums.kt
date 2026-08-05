package com.rightsquest.app.data.local.model

enum class SyncOperationType {
    CREATE,
    UPDATE,
    DELETE
}

enum class SyncEntityType {
    COMPLETED_SCENARIO,
    SAVED_SUMMARY,
    CLAIMED_BOOKMARK_XP,
    ACHIEVEMENT,
    USER_PROFILE,
    SETTINGS
}

enum class SyncQueueStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED
}
