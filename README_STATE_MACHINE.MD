I'm not expert on kotlin, but I wanted to try it. Say that, I not familiar with where the dtos, entities, repositories, and business class should be on the folder structure and where I should set up the DI, so I tried to keep it as simple as possible.

This implementation use a graph or state machine approach to define the workflow. The benefits are that allows to have multiple actions and conditions to process. It's more complex than the Rule engine approach but much more powerful and flexible.
The concept is: the workflow has an start and end nodes, in the middle are conditions and actions nodes. Each node is linked with other nodes by transitions. 
Each condition is evaluated and the transition indicate which is the next node to process. 


## Database Model (Conceptual)
1. Workflow : Define the overall process (e.g., "Invoice approval")
* id (PK)
* name (e.g., "Invoice approval")

2. Workflow_Node: each individual step in the workflow
* id (PK)
* workflow_id (FK)
* type (START, CONDITION, ACTION, END)
* name (a description for the node)
* order_index (the order of the nodes in the workflow)
* metadata (A JSON field to hold parameters)

3. Workflow_Condition: Rules to evaluate (amount, department, manager approval)
* id (PK)
* node_id (FK)
* field (field from the invoice to evaluate)
* operator (the operation to apply on the field)
* value (value to compare)
* condition_group (id of the group conditions)

4.Workflow_transition:  Defines paths between nodes based on condition results
* id (PK)
* from_node_id (FK)
* to_node_id (FK)
* condition_result (result of the condition to evaluate the path)

5.Workflow_action: actions to execute (notification to approvers)
* id (PK)
* node_id (FK)
* action_type (EMAIL, SLACK)
* approver (slack user, email address, etc)
* metadata (A JSON field to hold parameters)


Also, we could add some audit tables to track the executions of each flow:
* Workflow_Execution: Tracks an instance of the workflow.
    * id, workflow_id (FK), start_time, end_time, status

* Execution_Log: Detailed history of the run.
    * id, execution_id (FK), rule_id, outcome, action_taken, timestamp

To keep this challenge simple I'm not going to implement it.


## Implementation

The definition of the workflow is on the WorkflowRepositoryImpl. This class should be use to access the DB, but In this case I used to get the data from the memory.

The WorkflowEngine class so the Workflow controller gets clean for this logic.  


## UI
There is a small form on http://localhost:3000/ to test the workflow results.

