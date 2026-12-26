package ru.sotber.onetapsound.domain.repository

import ru.sotber.onetapsound.domain.model.SystemPermissionsState

interface SystemPermissionChecker {
    fun getPermissionsState(): SystemPermissionsState
}
