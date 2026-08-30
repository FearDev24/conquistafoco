package com.conquistafoco.app.core.notifications

import com.conquistafoco.app.core.data.UsageAlertRuntimeState
import com.conquistafoco.app.core.usage.CurrentUsageSession

data class UsageAlertDecision(
    val thresholdMinutes: Int,
    val sessionDurationMillis: Long,
)

data class UsageAlertEvaluation(
    val state: UsageAlertRuntimeState,
    val decision: UsageAlertDecision?,
)

fun evaluateUsageAlert(
    session: CurrentUsageSession,
    previous: UsageAlertRuntimeState,
    thresholdsMinutes: List<Int>,
    nowMillis: Long,
): UsageAlertEvaluation {
    val sameSession = previous.packageName == session.packageName &&
        previous.sessionStartedAtMillis == session.startedAtMillis
    val base = if (sameSession) previous else UsageAlertRuntimeState(
        packageName = session.packageName,
        sessionStartedAtMillis = session.startedAtMillis,
    )
    if (nowMillis < base.snoozedUntilMillis) return UsageAlertEvaluation(base, null)

    val crossed = thresholdsMinutes.filter { session.durationMillis >= it * 60_000L }
    val pending = crossed.filterNot { it in base.triggeredThresholdsMinutes }
    if (pending.isEmpty()) return UsageAlertEvaluation(base, null)

    val threshold = pending.max()
    return UsageAlertEvaluation(
        state = base.copy(triggeredThresholdsMinutes = base.triggeredThresholdsMinutes + crossed),
        decision = UsageAlertDecision(threshold, session.durationMillis),
    )
}

