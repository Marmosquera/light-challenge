import org.junit.jupiter.api.Assertions.assertEquals
import org.light.challenge.business.WorkflowEngine
import org.light.challenge.dal.WorkflowRepository
import org.light.challenge.dal.WorkflowRepositoryImpl
import org.light.challenge.model.Invoice
import org.light.challenge.rest.WorkflowResource

class WorkflowEngineTest {

    private val repository: WorkflowRepository = WorkflowRepositoryImpl()
    private val sut : WorkflowEngine = WorkflowEngine(repository)


    @org.junit.jupiter.api.Test
    fun processWorkflow_tests() {
        // Arrange
        val testCases = listOf(
            TestCase (Invoice(10000.1, "Any", false), "approver=CFO"),
            TestCase (Invoice(10000.1, "Marketing", false), "approver=CMO"),
            TestCase (Invoice(5000.1, "Any", true), "approver=Manager"),
            TestCase (Invoice(5000.1, "Any", false), "approver=Team"),
            TestCase (Invoice(5000.0, "Any", true), "approver=Team"),
            TestCase (Invoice(5000.0, "Any", false), "approver=Team"),
        )

        for (testCase in testCases) {
            // Act
            val result = sut.processWorkflow(1,testCase.invoice)
            //Assert
            val log = result.logs.any { it.contains(testCase.expected) }
            assertEquals(true, log)
        }
    }

    class TestCase(val invoice: Invoice, val expected: String )

}