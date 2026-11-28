package com.strings.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class Filter(
    val id: Long = 0L,
    val name: String,
    val priority: Int = 0,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val root: ConditionGroup = ConditionGroup(),
    val actions: List<FilterAction> = emptyList()
)

@Serializable
sealed interface ConditionNode

@Serializable
@SerialName("leaf")
data class ConditionLeaf(
    val field: ConditionField,
    val operator: ConditionOperator,
    val value: String
) : ConditionNode

/**
 * Matches on a boolean classification of the message (e.g. "is an OTP") rather than its
 * text. [isTrue] = false negates it ("is not an OTP").
 */
@Serializable
@SerialName("property")
data class PropertyCondition(
    val property: MessageProperty,
    val isTrue: Boolean = true
) : ConditionNode

@Serializable
@SerialName("group")
data class ConditionGroup(
    val logic: LogicGroup = LogicGroup.AND,
    val children: List<ConditionNode> = emptyList()
) : ConditionNode

data class FilterAction(
    val id: Long = 0L,
    val filterId: Long = 0L,
    val actionType: ActionType,
    val targetTagId: Long? = null
)

@Serializable
enum class ConditionField {
    SENDER, BODY, SENDER_NAME
}

@Serializable
enum class ConditionOperator {
    CONTAINS, EQUALS, MATCHES_REGEX, STARTS_WITH
}

/**
 * Every boolean classification the app derives for a message, filterable via
 * [PropertyCondition]. A new classification must be added here, resolved in
 * [MessageProperty.valueFor], and populated on [Message] wherever filters evaluate.
 */
@Serializable
enum class MessageProperty(val displayName: String) {
    OTP("OTP"),
    TRANSACTION("Transaction");

    fun valueFor(message: Message): Boolean = when (this) {
        OTP -> message.isOtp
        TRANSACTION -> message.isTransaction
    }
}

@Serializable
enum class LogicGroup {
    AND, OR
}

@Serializable
enum class ActionType {
    ASSIGN_TAG,
    REMOVE_FROM_INBOX,
    ARCHIVE,
    TRASH,
    MARK_READ,
    SUPPRESS_NOTIFICATION,
    NOTIFY_SILENTLY,
    STOP_PROCESSING;

    companion object {
        /** Tolerant decoder for the `.name` string stored in Room; null for unknown values. */
        fun fromStored(value: String): ActionType? = entries.firstOrNull { it.name == value }
    }
}
