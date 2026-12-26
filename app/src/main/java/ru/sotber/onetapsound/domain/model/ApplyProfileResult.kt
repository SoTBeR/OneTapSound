package ru.sotber.onetapsound.domain.model

sealed interface ApplyProfileResult {
    data class Success(
        val appliedParametersCount: Int,
    ) : ApplyProfileResult

    data class PartialSuccess(
        val appliedParametersCount: Int,
        val missingPermissions: Set<MissingPermission>,
        val failedParametersCount: Int,
    ) : ApplyProfileResult

    data object NoEnabledSections : ApplyProfileResult

    data object Failure : ApplyProfileResult
}
