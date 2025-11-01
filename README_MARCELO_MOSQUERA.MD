I'm not expert on kotlin, but I wanted to try it. Say that, I not familiar with where the dtos, entities, repositories, and business class should be on the folder structure, so I tried to keep it as simple as possible.

To implement this workflow I choose the Rule Engine design pattern. This pattern allows us to pre define the decision logic, making it easy to change.
The concept is simple: a workflow has a list of rules with conditions, if the condition is true execute the action. If the condition is false and the false_action_id is null then continues with the next rule, but, if the false_action_id has a value execute that action.

For really complex workflows with several approvers or gateways we could use a BPMN dedicated software or a State Machine approach. 

Notes: The core logic requires a way to dynamically execute the condition strings. In a secure production environment, I'd use a dedicated library (like one built on top of Kotlin Scripting/KScript or a simple expression language library). For this challenge, I'll use a simplified expression evaluator. Another option could be create a Condition evaluator with the invoice field and an operator to apply (e.g., {field:"amount", operator:"LESS_THAN", value:10000})

## Database Model (Conceptual)
1. Workflow : Define the overall process (e.g., "Invoice approval")
* id (PK)
* name (e.g., "Invoice approval")
* description

2. Action: Defines what happens when a rule is triggered (a step in the workflow).
* id (PK)
* type (e.g., 'SEND_APPROVAL' to run the action)
* details (A JSON field to hold parameters)

3. Rule: Defines the path for each step on the workflow. Links the rule to either and Action (and stop the flow) or to the Next Rule.
* id (PK)
* workflow_id (FK)
* order
* condition_expression: it is a string that will be evaluated (e.g. "Is the invoice amount more than 10000?")
* true_action_id (FK)
* false_action_id (FK)


Also, we could add some audit tables to track the executions of each flow:
* Workflow_Execution: Tracks an instance of the workflow.
  * id, workflow_id (FK), start_time, end_time, status

* Execution_Log: Detailed history of the run.
  * id, execution_id (FK), rule_id, outcome, action_taken, timestamp

To keep this challenge simple I'm not going to implement it.


## Implementation

First let's define the possible actions to take:
```
Action(1, "SEND_CMO_APPROVAL", "{'type':'email', 'to':'cmo@light.com'}"),
Action(2, "SEND_CFO_APPROVAL", "{'type':'slack', 'role': 'cfo','channel':'financial_invoice_approvals'}"),
Action(3, "SEND_FINANCE_MANAGER_APPROVAL", "{'type':'email', 'to':'finance.manager@light.com'}"),
Action(4, "SEND_FINANCE_TEAM_APPROVAL", "{'type':'slack', 'role':'team','channel':'financial_invoice_approvals'}"
```

Then let's set up the workflow configuration with the rules to apply
```
Workflow (1, "Invoice approval",
    Rule(1, 1, 1, "amount > 10000 && department==Marketing", 1, null),
    Rule(2, 1, 2, "amount > 10000", 2, null),
    Rule(3, 1, 3, "amount > 5000 and requiresManagerApproval", 3, 4)
)
```

## UI
There is a small form on http://localhost:3000/ to test the workflow results.


## Real-World Improvements (Beyond Scope)
1. Secure Rule Condition Evaluation: In a production environment, one should use a dedicated Rule Engine library or a domain-specific language parser to prevent arbitrary code execution via the rule configuration.

2. Explicit GOTO Action: In the current implementation, jumping to the next rule is implicit (next rule in order). A cleaner design would be to have an explicit Next_Rule field that points to the next rule ID, making the flow even clearer and easier to map to the database.

3. Approver Resolution: The current logic sends approval to a role (e.g., 'CEO', 'Finance Director'). A real application requires an Approver Resolution Service to map that role/title to an actual employee ID, Slack ID, or email address based on an organizational chart (an external service or database table).

4. Sequential/Parallel Approval: The current flow assumes a single recipient. A robust system would need to support sending approval to a group where all must approve (parallel) or one after the other (sequential).

5. Audit Trail: The Execution_Log table from the schema would be crucial for debugging and compliance to show exactly why an invoice went to a specific approver.