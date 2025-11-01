package org.light.challenge.dal.entities

data class Workflow(
    val id: Long,
    val name: String
)

data class WorkflowNode(
    val id: Long,
    val workflowId: Long,
    val nodeType: NodeType,
    val name: String,
    val orderIndex: Int,
    val metadata: Map<String, Any>? = null
)

enum class NodeType {
    START, CONDITION, ACTION, END
}

data class WorkflowCondition(
    val id: Long,
    val nodeId: Long,
    val field: String,
    val operator: ConditionOperator,
    val value: String,
    val conditionGroup: Int = 1
)

enum class ConditionOperator {
    LESS_THAN,
    LESS_THAN_OR_EQUAL,
    GREATER_THAN,
    GREATER_THAN_OR_EQUAL,
    EQUALS,
    NOT_EQUALS,
    IN,
    BETWEEN
}

data class WorkflowTransition(
    val id: Long,
    val fromNodeId: Long,
    val toNodeId: Long,
    val conditionResult: Boolean?,
    val priority: Int = 1
)

data class WorkflowAction(
    val id: Long,
    val nodeId: Long,
    val actionType: ActionType,
    val approver: String,
    val metadata: Map<String, Any>? = null
)

enum class ActionType {
    NOTIFY_SLACK,
    SEND_EMAIL,
}
