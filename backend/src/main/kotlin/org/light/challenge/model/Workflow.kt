package org.light.challenge.model

data class Workflow (
    val id: Int,
    val name: String,
    val rules: List<Rule>
)