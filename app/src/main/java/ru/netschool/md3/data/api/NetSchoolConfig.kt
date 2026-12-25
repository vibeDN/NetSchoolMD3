package ru.netschool.md3.data.api

object NetSchoolConfig {
    const val GATEWAY_URL = "https://mobile.ir-tech.ru/api/v1"
    const val IDENTITY_URL = "https://identity.ir-tech.ru"
    const val CLIENT_ID = "parent-mobile"
    const val CLIENT_SECRET = "04064338-13df-4747-8dea-69849f9ecdf0"
    const val DEEPLINK_SCHEME = "irtech"
    const val DEEPLINK_HOST = "mobile-app"
    const val APP_VERSION = "2.0.6"
    const val DEFAULT_LOCALE = "ru"

    fun buildLoginUrl(endpointApiUrl: String, accessToken: String? = null): String {
        val base = endpointApiUrl.trimEnd('/').removeSuffix("/api/mobile")
        return if (accessToken.isNullOrBlank()) {
            "$base/login?mobile"
        } else {
            "$base/login?mobile&access_token=$accessToken"
        }
    }
}
