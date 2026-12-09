package com.lukeneedham.bikemode.permission

interface PermissionsGateway {
    fun isGranted(permission: Permission): Boolean

    /** Opens the system screen where the user grants [permission]. */
    fun openSettings(permission: Permission)
}
