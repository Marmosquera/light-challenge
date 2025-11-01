package org.light.challenge.rest

import org.light.challenge.business.WorkflowEngine
import org.light.challenge.dal.WorkflowRepository
import org.light.challenge.dal.WorkflowRepositoryImpl
import org.light.challenge.dal.entities.Workflow
import org.light.challenge.model.Invoice
import org.light.challenge.model.WorkflowExecutionResult
import javax.ws.rs.Consumes
import javax.ws.rs.POST
import javax.ws.rs.Path
import javax.ws.rs.Produces
import javax.ws.rs.core.MediaType

@Path("/workflow")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class WorkflowResource {

    @POST
    fun executeWorkflow(invoice: Invoice) : WorkflowExecutionResult {
        val repository: WorkflowRepository = WorkflowRepositoryImpl()
        val engine = WorkflowEngine( repository)

        return engine.processWorkflow(1,invoice)
    }
}
