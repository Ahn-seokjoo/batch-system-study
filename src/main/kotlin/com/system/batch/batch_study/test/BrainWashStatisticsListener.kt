package com.system.batch.batch_study.test

import org.springframework.batch.core.ExitStatus
import org.springframework.batch.core.StepExecution
import org.springframework.batch.core.StepExecutionListener
import org.springframework.stereotype.Component

@Component
class BrainWashStatisticsListener : StepExecutionListener {
    override fun afterStep(stepExecution: StepExecution): ExitStatus {
        val writeCount = stepExecution.writeCount
        val filterCount = stepExecution.filterCount

        stepExecution.executionContext.putLong("brainwashedVictimCount", writeCount)
        stepExecution.executionContext.putLong("brainwashResistanceCount", filterCount)

        return stepExecution.exitStatus
    }
}
