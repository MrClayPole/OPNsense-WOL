package com.opnsense.wol.ui.settings

data class SettingsUiState(
    val firewalls: List<FirewallItem> = emptyList(),
    val isLoading: Boolean = true
)

data class FirewallItem(
    val id: Long,
    val name: String,
    val url: String,
    val apiKey: String,
    val apiSecret: String,
    val allowUntrusted: Boolean
)

data class AddFirewallFormState(
    val editingId: Long? = null,
    val name: String = "",
    val url: String = "",
    val apiKey: String = "",
    val apiSecret: String = "",
    val allowUntrusted: Boolean = false,
    val nameError: String? = null,
    val urlError: String? = null,
    val apiKeyError: String? = null,
    val apiSecretError: String? = null
) {
    val isValid: Boolean
        get() = name.isNotBlank() && url.isNotBlank() &&
                apiKey.isNotBlank() && apiSecret.isNotBlank() &&
                nameError == null && urlError == null &&
                apiKeyError == null && apiSecretError == null
}