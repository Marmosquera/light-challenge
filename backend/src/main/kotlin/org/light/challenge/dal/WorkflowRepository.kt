package org.light.challenge.dal

import org.light.challenge.dal.entities.Workflow
import org.light.challenge.dal.entities.WorkflowAction
import org.light.challenge.dal.entities.WorkflowCondition
import org.light.challenge.dal.entities.WorkflowNode

interface WorkflowRepository {
     fun getWorkflow(id: Long): Workflow?
     fun getStartNode(workflowId: Long): WorkflowNode?
     fun getConditions(nodeId: Long): List<WorkflowCondition>
     fun getActions(nodeId: Long): List<WorkflowAction>
     fun findNextNode(currentNodeId: Long, conditionResult: Boolean?): WorkflowNode?
}