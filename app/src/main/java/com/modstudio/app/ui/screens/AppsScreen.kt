package com.modstudio.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.modstudio.app.data.BuiltInCatalog
import com.modstudio.app.model.AppTarget
import com.modstudio.app.model.TargetCategory
import com.modstudio.app.model.TargetStatus
import com.modstudio.app.ui.components.SectionTitle
import com.modstudio.app.ui.components.StatusChip
import com.modstudio.app.ui.components.TargetAvatar
import com.modstudio.app.ui.theme.Amber
import com.modstudio.app.ui.theme.Mint

@Composable
fun AppsScreen(onOpenTarget: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<TargetCategory?>(null) }

    val filtered = BuiltInCatalog.targets.filter { target ->
        (category == null || target.category == category) &&
            (query.isBlank() || target.name.contains(query, ignoreCase = true) ||
                target.tagline.contains(query, ignoreCase = true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("App library", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text(
                    "Universal patches for any APK, with app-specific adapters planned.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search apps") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = category == null,
                    onClick = { category = null },
                    label = { Text("All") },
                )
                FilterChip(
                    selected = category == TargetCategory.Social,
                    onClick = { category = TargetCategory.Social },
                    label = { Text("Social") },
                )
                FilterChip(
                    selected = category == TargetCategory.Games,
                    onClick = { category = TargetCategory.Games },
                    label = { Text("Games & other") },
                )
            }
        }
        item { SectionTitle("${filtered.size} targets", "Select a target to inspect patches and import an APK.") }
        items(filtered, key = { it.id }) { target ->
            TargetCard(target = target, onClick = { onOpenTarget(target.id) })
        }
    }
}

@Composable
private fun TargetCard(target: AppTarget, onClick: () -> Unit) {
    val statusColor = when (target.status) {
        TargetStatus.Foundation -> Mint
        TargetStatus.Experimental -> Amber
        TargetStatus.Planned -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusLabel = when (target.status) {
        TargetStatus.Foundation -> "Foundation"
        TargetStatus.Experimental -> "Experimental"
        TargetStatus.Planned -> "Planned"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TargetAvatar(target)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        target.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    StatusChip(statusLabel, statusColor)
                }
                Text(
                    target.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 3.dp),
                )
                Text(
                    if (target.acceptsAnyPackage) "Any package name" else target.packageNames.joinToString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}
