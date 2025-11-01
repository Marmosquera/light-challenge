package org.light.challenge.dal

import org.light.challenge.dal.entities.ActionType
import org.light.challenge.dal.entities.ConditionOperator
import org.light.challenge.dal.entities.NodeType
import org.light.challenge.dal.entities.Workflow
import org.light.challenge.dal.entities.WorkflowAction
import org.light.challenge.dal.entities.WorkflowCondition
import org.light.challenge.dal.entities.WorkflowNode
import org.light.challenge.dal.entities.WorkflowTransition

class WorkflowRepositoryImpl : WorkflowRepository {

    private val workflows = listOf(
        Workflow(1, "Invoice Approvals")
    )

    private val workflowNodes = listOf(
        WorkflowNode(1,1, NodeType.START, "Start",1),
        WorkflowNode(2,1, NodeType.CONDITION, "Check amount > 10000",2),
        WorkflowNode(3,1, NodeType.CONDITION, "Check Mkt department",3),
        WorkflowNode(4,1, NodeType.ACTION, "Notify CMO",4),
        WorkflowNode(5,1, NodeType.ACTION, "Notify CFO",5),
        WorkflowNode(6,1, NodeType.CONDITION, "Check amount > 5000",6),
        WorkflowNode(7,1, NodeType.CONDITION, "Check Manager Approval",7),
        WorkflowNode(8,1, NodeType.ACTION, "Notify Finance Manager",8),
        WorkflowNode(9,1, NodeType.ACTION, "Notify Finance Team",9),
        WorkflowNode(10,1, NodeType.END, "End",10)
    )

    private val workflowConditions = listOf(
        WorkflowCondition(1,2, "amount", ConditionOperator.GREATER_THAN,"10000"),
        WorkflowCondition(2,3, "department", ConditionOperator.EQUALS,"Marketing"),
        WorkflowCondition(1,6, "amount", ConditionOperator.GREATER_THAN,"5000"),
        WorkflowCondition(2,7, "requires_manager_approval", ConditionOperator.EQUALS,"true"),
    )

    private val workflowTransitions = listOf(
        WorkflowTransition(1,1, 2, null),
        WorkflowTransition(2,2, 3, true),
        WorkflowTransition(3,3, 4, true),
        WorkflowTransition(4,4, 10, null),
        WorkflowTransition(5,3, 5, false),
        WorkflowTransition(6,5, 10, null),
        WorkflowTransition(7,2, 6, false),
        WorkflowTransition(8,6, 7, true),
        WorkflowTransition(9,7, 8, true),
        WorkflowTransition(10,8, 10, null),
        WorkflowTransition(11,7, 9, false),
        WorkflowTransition(12,9, 10, null),
        WorkflowTransition(13,6, 9, false),
        WorkflowTransition(14,9, 10, null)
    )

    private val workflowActions = listOf(
        WorkflowAction(1,4, ActionType.SEND_EMAIL, "CMO"),
        WorkflowAction(1,5, ActionType.NOTIFY_SLACK, "CFO"),
        WorkflowAction(1,8, ActionType.SEND_EMAIL, "Manager"),
        WorkflowAction(1,9, ActionType.NOTIFY_SLACK, "Team"),
    )


    override fun getWorkflow(id: Long): Workflow?
        = workflows.firstOrNull{it.id == id}

    override fun getStartNode(workflowId: Long): WorkflowNode?
        = workflowNodes.firstOrNull { it.workflowId == workflowId &&  it.nodeType == NodeType.START }

    override fun getConditions(nodeId: Long): List<WorkflowCondition>
        = workflowConditions.filter { it.nodeId == nodeId }

    override fun getActions(nodeId: Long): List<WorkflowAction>
        = workflowActions.filter{ it.nodeId == nodeId}

    override fun findNextNode(
            currentNodeId: Long,
            conditionResult: Boolean?
        ): WorkflowNode? {
        val transition = workflowTransitions.find {
            it.fromNodeId == currentNodeId && (it.conditionResult == null || it.conditionResult == conditionResult)
        };

        return if (transition != null)  workflowNodes.firstOrNull {it.id == transition.toNodeId} else null
    }
}