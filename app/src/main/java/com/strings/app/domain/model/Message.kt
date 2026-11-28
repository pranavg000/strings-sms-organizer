package com.strings.app.domain.model

data class Message(
    val id: Long = 0L,
    val sender: String,
    val senderName: String,
    val body: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val isArchived: Boolean = false,
    val isTrashed: Boolean = false,
    val isOtp: Boolean = false,
    val otpCode: String? = null,
    val deviceMessageId: Long? = null,
    /**
     * User override: this message must never be treated as a transaction. The categorizer
     * skips parsing while it is set, so a batch re-categorization can't resurrect it.
     */
    val isTransactionExcluded: Boolean = false,
    /**
     * Derived, never stored: the message has a parsed or user-linked transaction (unaccounted
     * "sentinel" rows don't count). Like [tags], only queries that load relations populate it.
     */
    val isTransaction: Boolean = false,
    /** Free-text note the user attached to this message; null until they write one. */
    val description: String? = null,
    val tags: List<Tag> = emptyList()
)
