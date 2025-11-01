package org.light.challenge.model

data class Rule(
    val id: Int,
    val order: Int,
    val conditionExpression: String,
    val trueActionId: Int,
    val falseActionId: Int?)