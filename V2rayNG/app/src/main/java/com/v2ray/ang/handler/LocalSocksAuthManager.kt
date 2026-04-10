package com.v2ray.ang.handler

import com.v2ray.ang.AppConfig
import java.util.UUID

object LocalSocksAuthManager {
    data class Credentials(
        val username: String,
        val password: String,
    )

    @Volatile
    private var credentials: Credentials? = null

    fun prepare() {
        if (!shouldProtectLocalSocks()) {
            clear()
            return
        }

        if (credentials == null) {
            synchronized(this) {
                if (credentials == null) {
                    credentials = Credentials(
                        username = "vpn-" + UUID.randomUUID().toString().replace("-", ""),
                        password = UUID.randomUUID().toString().replace("-", ""),
                    )
                }
            }
        }
    }

    fun clear() {
        credentials = null
    }

    fun getCredentials(): Credentials? {
        if (!shouldProtectLocalSocks()) {
            return null
        }
        prepare()
        return credentials
    }

    fun shouldProtectLocalSocks(): Boolean {
        return SettingsManager.isVpnMode() && MmkvManager.decodeSettingsBool(AppConfig.PREF_PROXY_SHARING) != true
    }
}
