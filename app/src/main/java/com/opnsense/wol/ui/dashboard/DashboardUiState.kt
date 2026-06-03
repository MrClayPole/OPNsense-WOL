package com.opnsense.wol.ui.dashboard

import com.opnsense.wol.data.model.FirewallWolHost

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(
        val hosts: List<FirewallWolHost>,
        val errors: List<FirewallError> = emptyList(),
        val sendingHost: String? = null,
        val sentHost: String? = null,
        val failedHost: String? = null
    ) : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}

data class FirewallError(
    val firewallName: String,
    val message: String
)