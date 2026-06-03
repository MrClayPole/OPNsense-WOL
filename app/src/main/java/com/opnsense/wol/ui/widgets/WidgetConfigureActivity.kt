package com.opnsense.wol.ui.widgets

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.opnsense.wol.data.local.FirewallDao
import com.opnsense.wol.data.local.FirewallEntity
import com.opnsense.wol.data.model.FirewallWolHost
import com.opnsense.wol.data.remote.OpnsenseClientFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Widget configuration activity — launched by the Android widget framework
 * when the user places a WOL widget on the home screen.
 *
 * Step 1: Pick a firewall (from Room DB)
 * Step 2: Pick a WOL host (fetched from that firewall's API)
 * → Widget config saved to SharedPreferences
 */
@AndroidEntryPoint
class WidgetConfigureActivity : ComponentActivity() {

    @Inject
    lateinit var firewallDao: FirewallDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)

        setContent {
            MaterialTheme(
                colorScheme = dynamicLightColorScheme(this)
            ) {
                ConfigureScreen(
                    firewallDao = firewallDao,
                    appWidgetId = appWidgetId,
                    onConfigured = {
                        setResult(RESULT_OK, resultValue)
                        finish()
                    },
                    onCancelled = {
                        setResult(RESULT_CANCELED, resultValue)
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConfigureScreen(
    firewallDao: FirewallDao,
    appWidgetId: Int,
    onConfigured: () -> Unit,
    onCancelled: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var selectedFirewall by remember { mutableStateOf<FirewallEntity?>(null) }
    var firewalls by remember { mutableStateOf<List<FirewallEntity>>(emptyList()) }
    var hosts by remember { mutableStateOf<List<FirewallWolHost>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Load firewalls on first composition
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                firewalls = firewallDao.getAll()
            } catch (e: Exception) {
                errorMessage = "Failed to load firewalls: ${e.message}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (step == 0) "Select Firewall" else "Select Host") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (step == 1) {
                            step = 0
                            selectedFirewall = null
                            hosts = emptyList()
                        } else {
                            onCancelled()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text("Loading hosts...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = errorMessage ?: "", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onCancelled) { Text("Cancel") }
                    }
                }

                step == 0 -> {
                    if (firewalls.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No firewalls configured.\nAdd one in the app Settings first.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(firewalls) { firewall ->
                                FirewallSelectCard(
                                    firewall = firewall,
                                    onClick = {
                                        selectedFirewall = firewall
                                        step = 1
                                        isLoading = true
                                        errorMessage = null
                                        scope.launch {
                                            val result = withContext(Dispatchers.IO) {
                                                try {
                                                    val api = OpnsenseClientFactory.create(
                                                        baseUrl = firewall.url,
                                                        apiKey = firewall.apiKey,
                                                        apiSecret = firewall.apiSecret,
                                                        allowUntrusted = firewall.allowUntrusted
                                                    )
                                                    val response = api.searchHost()
                                                    response.rows.map { dto ->
                                                        FirewallWolHost(
                                                            uuid = dto.uuid,
                                                            mac = dto.mac,
                                                            description = dto.descr,
                                                            interfaceName = dto.interfaceName,
                                                            firewallId = firewall.id,
                                                            firewallName = firewall.name
                                                        )
                                                    }
                                                } catch (e: Exception) {
                                                    null
                                                }
                                            }
                                            isLoading = false
                                            if (result != null) {
                                                hosts = result
                                            } else {
                                                errorMessage = "Failed to load hosts from ${firewall.name}"
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                step == 1 -> {
                    if (hosts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No WOL hosts found on\n${selectedFirewall?.name ?: ""}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Text(
                                    text = "Firewall: ${selectedFirewall?.name ?: ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                            items(hosts) { host ->
                                HostSelectCard(host = host, onClick = {
                                    val config = WidgetDataStore.WidgetConfig(
                                        firewallUrl = selectedFirewall?.url ?: "",
                                        apiKey = selectedFirewall?.apiKey ?: "",
                                        apiSecret = selectedFirewall?.apiSecret ?: "",
                                        allowUntrusted = selectedFirewall?.allowUntrusted ?: false,
                                        hostUuid = host.uuid,
                                        hostName = host.description.ifEmpty { host.mac },
                                        hostInterface = host.interfaceName,
                                        firewallName = selectedFirewall?.name ?: ""
                                    )
                                    WidgetDataStore.saveConfig(context, appWidgetId, config)
                                    HostWolWidgetProvider.updateWidget(context, appWidgetId)
                                    onConfigured()
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FirewallSelectCard(firewall: FirewallEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = firewall.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = firewall.url, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.PowerSettingsNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun HostSelectCard(host: FirewallWolHost, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = host.description.ifEmpty { host.mac },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "${host.mac} · ${host.interfaceName}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Default.PowerSettingsNew, contentDescription = "Select", tint = MaterialTheme.colorScheme.primary)
        }
    }
}