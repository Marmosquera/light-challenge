package org.light.challenge.rest

import org.light.challenge.model.Action
import org.light.challenge.model.Conditions
import org.light.challenge.model.Invoice
import org.light.challenge.model.Rule
import org.light.challenge.model.Workflow
import org.light.challenge.model.WorkflowResponse
import javax.ws.rs.Consumes
import javax.ws.rs.POST
import javax.ws.rs.Path
import javax.ws.rs.Produces
import javax.ws.rs.core.MediaType

@Path("/workflow")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class WorkflowResource {

    private val _actions = listOf(
        Action(1, "SEND_CMO_APPROVAL", "{'type':'email', 'to':'cmo@light.com'}"),
        Action(2, "SEND_CFO_APPROVAL", "{'type':'slack', 'role': 'cfo','channel':'financial_invoice_approvals'}"),
        Action(3, "SEND_FINANCE_MANAGER_APPROVAL", "{'type':'email', 'to':'finance.manager@light.com'}"),
        Action(4, "SEND_FINANCE_TEAM_APPROVAL", "{'type':'slack', 'role':'team','channel':'financial_invoice_approvals'}"
        )
    )

    private val _workflowConfiguration: Workflow = Workflow(
        1,
        "Invoice Approval",
        listOf(
            Rule(1, 1, Conditions.MORE_THAN_10000_AND_MARKETING, 1, null),
            Rule(2, 2, Conditions.MORE_THAN_10000, 2, null),
            Rule(3, 3, Conditions.MORE_THAN_5000_AND_REQUIRES_MANAGER_APPROVAL, 3, 4)
        )
    )

    @POST
    fun executeWorkflow(invoice: Invoice): WorkflowResponse {
        val response = processWorkflow(invoice)
        return WorkflowResponse(response)
    }

    fun processWorkflow(invoice: Invoice): String{
        var result: String = ""
        var currentRuleIndex : Int? = 0

        while (currentRuleIndex != null){
            val rule = _workflowConfiguration.rules[currentRuleIndex]

            val conditionMet = evaluateCondition(rule.conditionExpression, invoice)
            if (conditionMet) {
                val action = _actions.firstOrNull{it.id == rule.trueActionId }
                result = executeAction(action)
                break
            } else {
                if (rule.falseActionId != null) {
                    val action = _actions.firstOrNull { it.id == rule.falseActionId }
                    result = executeAction(action)
                    break
                }
                else {
                    currentRuleIndex = if (_workflowConfiguration.rules.size > currentRuleIndex + 1)  currentRuleIndex + 1 else null
                }
            }
        }
        return result
    }

    fun evaluateCondition(condition: String, input: Invoice): Boolean {
        return when {
            condition.contains(Conditions.MORE_THAN_10000_AND_MARKETING) ->
                input.amount > 10000.0 && input.department =="Marketing"
            condition.contains(Conditions.MORE_THAN_10000) ->
                input.amount > 10000.0
            condition.contains(Conditions.MORE_THAN_5000_AND_REQUIRES_MANAGER_APPROVAL) ->
                input.amount > 5000.0 && input.requiresManagerApproval
            else -> false // Catch-all for unknown conditions
        }
    }

    fun executeAction (action: Action?): String{
        return action?.type ?: "Action not found"
    }
}
