package com.writeup.miner.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SourceFilterChips(
    selectedSource: String?,
    selectedTag: String?,
    onSourceSelected: (String?) -> Unit,
    onTagSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val sources = listOf(
        "All Sources" to null,
        "Medium" to "medium",
        "PortSwigger" to "portswigger",
        "Hacker News" to "hacker-news",
        "Reddit" to "reddit",
        "HackRead" to "hackread",
        "BleepingComputer" to "bleepingcomputer"
    )

    val tags = listOf(
        "All Categories",
        "bug-bounty",
        "xss",
        "ctf",
        "hacking",
        "pentesting",
        "red-team",
        "malware",
        "reverse-engineering",
        "active-directory",
        "api-security",
        "cloud-security"
    )

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Sources row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sources.forEach { (label, value) ->
                val isSelected = if (value == null) {
                    selectedSource == null
                } else {
                    selectedSource?.lowercase() == value.lowercase()
                }

                FilterChip(
                    selected = isSelected,
                    onClick = {
                        onSourceSelected(value)
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        // Tags row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tags.forEach { tag ->
                val isSelected = if (tag == "All Categories") {
                    selectedTag == null
                } else {
                    selectedTag?.lowercase() == tag.lowercase()
                }

                FilterChip(
                    selected = isSelected,
                    onClick = {
                        onTagSelected(if (tag == "All Categories") null else tag)
                    },
                    label = {
                        Text(
                            text = if (tag == "All Categories") tag else "#$tag",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiary,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
