package com.android.geto.framework.shizuku

import javax.inject.Inject

/** Public door to [ShizukuPermission.putSetting] for the secure-settings module. */
class ShizukuSettingsWriter @Inject constructor() {
    fun put(namespace: String, key: String, value: String): Boolean =
        ShizukuPermission.putSetting(namespace, key, value)

    fun get(namespace: String, key: String): String? = ShizukuPermission.getSetting(namespace, key)
}
