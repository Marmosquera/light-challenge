import org.light.challenge.rest.WorkflowResource
import org.junit.jupiter.api.Assertions.*
import org.light.challenge.model.*
import kotlin.collections.listOf

class WorkflowResourceTest {
    private val sut : WorkflowResource = WorkflowResource()

    @org.junit.jupiter.api.Test
    fun executeWorkflow() {
        // Arrange
        val testCases = listOf(
            TestCase (Invoice(10000.1, "Any", false), "SEND_CFO_APPROVAL"),
            TestCase (Invoice(10000.1, "Marketing", false), "SEND_CMO_APPROVAL"),
            TestCase (Invoice(5000.1, "Any", true), "SEND_FINANCE_MANAGER_APPROVAL"),
            TestCase (Invoice(5000.1, "Any", false), "SEND_FINANCE_TEAM_APPROVAL"),
            TestCase (Invoice(5000.0, "Any", true), "SEND_FINANCE_TEAM_APPROVAL"),
            TestCase (Invoice(5000.0, "Any", false), "SEND_FINANCE_TEAM_APPROVAL"),
        )

        for (testCase in testCases) {
            // Act
            val response = sut.executeWorkflow(testCase.invoice)
            //Assert
            assertEquals(testCase.expected, response.result)
        }
    }

    @org.junit.jupiter.api.Test
    fun processWorkflow_tests() {
        // Arrange
        val testCases = listOf(
            TestCase (Invoice(10000.1, "Any", false), "SEND_CFO_APPROVAL"),
            TestCase (Invoice(10000.1, "Marketing", false), "SEND_CMO_APPROVAL"),
            TestCase (Invoice(5000.1, "Any", true), "SEND_FINANCE_MANAGER_APPROVAL"),
            TestCase (Invoice(5000.1, "Any", false), "SEND_FINANCE_TEAM_APPROVAL"),
            TestCase (Invoice(5000.0, "Any", true), "SEND_FINANCE_TEAM_APPROVAL"),
            TestCase (Invoice(5000.0, "Any", false), "SEND_FINANCE_TEAM_APPROVAL"),
        )

        for (testCase in testCases) {
            // Act
            val result = sut.processWorkflow(testCase.invoice)
            //Assert
            assertEquals(testCase.expected, result)
        }
    }

    @org.junit.jupiter.api.Test
    fun evaluateCondition() {
        // Arrange
        val testCases = listOf(
            EvaluateConditionTestCase (Conditions.MORE_THAN_10000 ,Invoice(10000.1, "Any", false), true),
            EvaluateConditionTestCase (Conditions.MORE_THAN_10000 ,Invoice(10000.0, "Any", false), false),
            EvaluateConditionTestCase (Conditions.MORE_THAN_10000_AND_MARKETING ,Invoice(10000.1, "Marketing", false), true),
            EvaluateConditionTestCase (Conditions.MORE_THAN_10000_AND_MARKETING ,Invoice(10000.0, "Marketing", false), false),
            EvaluateConditionTestCase (Conditions.MORE_THAN_10000_AND_MARKETING ,Invoice(10000.1, "Any", false), false),
            EvaluateConditionTestCase (Conditions.MORE_THAN_10000_AND_MARKETING ,Invoice(10000.0, "Any", false), false),
            EvaluateConditionTestCase (Conditions.MORE_THAN_5000_AND_REQUIRES_MANAGER_APPROVAL ,Invoice(10000.1, "Any", true), true),
            EvaluateConditionTestCase (Conditions.MORE_THAN_5000_AND_REQUIRES_MANAGER_APPROVAL ,Invoice(10000.1, "Any", false), false),
            EvaluateConditionTestCase (Conditions.MORE_THAN_5000_AND_REQUIRES_MANAGER_APPROVAL ,Invoice(5000.0, "Any", true), false),
            EvaluateConditionTestCase (Conditions.MORE_THAN_5000_AND_REQUIRES_MANAGER_APPROVAL ,Invoice(5000.0, "Any", false), false),
        )

        for (testCase in testCases) {
            // Act
            val result = sut.evaluateCondition(testCase.condition, testCase.invoice)
            //Assert
            assertEquals(testCase.expected, result)
        }
    }

    @org.junit.jupiter.api.Test
    fun executeAction_should_return_actionType() {
        // Arrange
        val action = Action(1, "TEST", "TEST_DETAILS")

        // Act
        val result = sut.executeAction(action)
        //Assert
        assertEquals(action.type, result)
    }

    @org.junit.jupiter.api.Test
    fun executeAction_null_action_should_return_message() {
        // Arrange
        val expected = "Action not found"
        val action = null

        // Act
        val result = sut.executeAction(action)
        //Assert
        assertEquals(expected, result)
    }

    class TestCase(val invoice: Invoice, val expected: String )
    class EvaluateConditionTestCase(val condition: String, val invoice: Invoice, val expected: Boolean )

}