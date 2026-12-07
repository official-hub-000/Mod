package com.modstudio.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.modstudio.app.ui.components.LogoMark
import com.modstudio.app.ui.components.SectionTitle
import com.modstudio.app.ui.components.StatusChip
import com.modstudio.app.ui.theme.Mint
import com.modstudio.app.ui.theme.Sky

@Composable
fun SettingsScreen(onClearFinished: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LogoMark(size = 52.dp)
                Column(modifier = Modifier.padding(start = 14.dp)) {
                    Text("Mod Studio", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text(
                        "Version 0.1.0 · Prototype",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item { SectionTitle("Privacy & safety") }
        item {
            SettingsCard(
                icon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = Mint) },
                title = "Local-only by design",
                body = "APK import, inspection, patching, signing, and job history stay in app-private storage. This version contains no analytics, account login, or upload endpoint.",
            )
        }
        item {
            SettingsCard(
                icon = { Icon(Icons.Outlined.Warning, contentDescription = null, tint = Sky) },
                title = "Signature changes are expected",
                body = "Any modified APK must be re-signed. A locally signed build may not update over the developer-signed app and can require uninstalling the original first. Back up app data before doing so.",
            )
        }
        item {
            SettingsCard(
                icon = { Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
                title = "Install hand-off",
                body = "The Install button opens Android's package installer. Android may require you to allow Mod Studio to install unknown apps for this source.",
            )
        }
        item {
            SettingsCard(
                icon = { Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
                title = "Use responsibly",
                body = "Only modify apps and accounts you are authorized to use. Review platform terms and local law. Mod Studio is not affiliated with Meta, X, game developers, Morphe, or ReVanced.",
            )
        }

        item { SectionTitle("Prototype status") }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StatusChip("Implemented", Mint)
                    Text(
                        "Binary manifest parsing, APK and APKM import, split bundles, permission removal, safe assets/ overlays, signature stripping, ZIP alignment, provenance metadata, local signing, signature verification, install hand-off, and persistent build history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                    StatusChip("Experimental", Sky, modifier = Modifier.padding(top = 14.dp))
                    Text(
                        "Facebook 589.0.0.103.55 build 707827135 has 132 independently selectable modules backed by Hushfacebook 0.27.0. The Android 9+ Superpack store is unpacked and verified on-device before patching. This integration is not yet device-validated. Other app/version-specific adapters remain planned.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        }

        item { SectionTitle("Storage") }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Finished build history", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Remove completed, failed, and cancelled jobs plus their output APKs. Active builds are kept.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    OutlinedButton(
                        onClick = onClearFinished,
                        modifier = Modifier.padding(top = 12.dp),
                    ) {
                        Text("Clear finished builds")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    icon: @Composable () -> Unit,
    title: String,
    body: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            icon()
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
