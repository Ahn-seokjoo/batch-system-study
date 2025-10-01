package com.system.batch.batch_study

import org.springframework.batch.core.configuration.annotation.StepScope
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@StepScope
@Component
data class SystemInfiltrationParameters(
    @Value("#{jobParameters[missionName]}")
    val missionName: String,
    @Value("#{jobParameters[securityLevel]}")
    val securityLevel: Int,
    @Value("#{jobParameters[operationCommander]}")
    val operationCommander: String,
)
