package org.light.challenge.business

import org.light.challenge.dal.WorkflowRepository
import org.light.challenge.dal.entities.ActionType
import org.light.challenge.dal.entities.ConditionOperator
import org.light.challenge.dal.entities.NodeType
import org.light.challenge.dal.entities.WorkflowAction
import org.light.challenge.dal.entities.WorkflowCondition
import  org.light.challenge.model.*

class WorkflowEngine(private val repository: WorkflowRepository)
{

    fun processWorkflow(workflowId: Long, invoiceData: Invoice): WorkflowExecutionResult {
        val logs =mutableListOf<String>()

        val workflow = repository.getWorkflow(workflowId)
            ?: throw IllegalArgumentException("Workflow $workflowId not found or inactive")

        var currentNode = repository.getStartNode(workflowId)
            ?: throw IllegalStateException("No START node found for workflow $workflowId")

        // Traverse the workflow graph
        var stepCount = 0
        while (currentNode.nodeType != NodeType.END) {
            stepCount++
            if (stepCount > 100) {
                throw IllegalStateException("Workflow execution exceeded maximum steps")
            }

            when (currentNode.nodeType) {
                NodeType.CONDITION -> {
                    val conditions = repository.getConditions(currentNode.id)
                    val result = evaluateNodeConditions(conditions, invoiceData)

                    logs.add("Evaluating: ${currentNode.name} = $result")

                    currentNode = repository.findNextNode(currentNode.id, result)
                        ?: throw IllegalStateException("No transition found from node ${currentNode.id}")
                }

                NodeType.ACTION -> {
                    val actions = repository.getActions(currentNode.id)
                    actions.forEach { action ->
                        executeAction(action, invoiceData)
                        logs.add("Executing: $action")
                    }

                    currentNode = repository.findNextNode(currentNode.id, null)
                        ?: throw IllegalStateException("No transition found from node ${currentNode.id}")
                }

                NodeType.START -> {
                    currentNode = repository.findNextNode(currentNode.id, null)
                        ?: throw IllegalStateException("No transition found from START node")
                }

                NodeType.END -> break
            }
        }
        logs.add("End")
        val result = WorkflowExecutionResult(logs)

        return result
    }


    private fun evaluateCondition(
        condition: WorkflowCondition,
        invoice: Invoice
    ): Boolean {
        val fieldValue = when (condition.field) {
            "amount" -> invoice.amount.toString()
            "department" -> invoice.department
            "requires_manager_approval" -> invoice.requiresManagerApproval.toString()
            else -> throw IllegalArgumentException("Unknown field: ${condition.field}")
        }

        return when (condition.operator) {
            ConditionOperator.LESS_THAN ->
                fieldValue.toDouble() < condition.value.toDouble()

            ConditionOperator.LESS_THAN_OR_EQUAL ->
                fieldValue.toDouble() <= condition.value.toDouble()

            ConditionOperator.GREATER_THAN ->
                fieldValue.toDouble() > condition.value.toDouble()

            ConditionOperator.GREATER_THAN_OR_EQUAL ->
                fieldValue.toDouble() >= condition.value.toDouble()

            ConditionOperator.EQUALS ->
                fieldValue.equals(condition.value, ignoreCase = true)

            ConditionOperator.NOT_EQUALS ->
                !fieldValue.equals(condition.value, ignoreCase = true)

            ConditionOperator.IN -> {
                val values = condition.value.split(",").map { it.trim().lowercase() }
                values.contains(fieldValue.lowercase())
            }

            ConditionOperator.BETWEEN -> {
                val (min, max) = condition.value.split(",").map { it.trim().toBigDecimal() }
                val numValue = fieldValue.toBigDecimal()
                numValue in min..max
            }
        }
    }

    private fun evaluateNodeConditions(
        conditions: List<WorkflowCondition>,
        invoice: Invoice
    ): Boolean {
        if (conditions.isEmpty()) return false

        val groups = conditions.groupBy { it.conditionGroup }

        return groups.values.any { group ->
            group.all { condition ->
                evaluateCondition(condition, invoice)
            }
        }
    }

    private fun executeAction(action: WorkflowAction, invoice: Invoice) {
        when (action.actionType) {
            ActionType.NOTIFY_SLACK ->
                println("Sending approval slack message to ${action.approver}")

            ActionType.SEND_EMAIL ->
                println("Sending approval email to ${action.approver}")
        }
    }

}