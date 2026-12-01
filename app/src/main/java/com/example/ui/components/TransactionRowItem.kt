package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.data.model.SakuKuCatalog
import com.example.ui.theme.LocalSakuKuColors
import com.example.ui.theme.StatusDangerRed
import com.example.ui.theme.StatusDangerSoft
import com.example.util.Formatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionRowItem(
    transaction: TransactionEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSakuKuColors.current
    val catInfo = SakuKuCatalog.categoryByName(transaction.category)
    val parsed = Formatters.parseDateParts(transaction.date)
    val isToday = parsed != null && Formatters.isToday(parsed.year, parsed.month, parsed.day)

    val rowModifier = if (isToday) {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(ext.todayBg, Color.Transparent)
                )
            )
            .padding(horizontal = 8.dp, vertical = 10.dp)
    } else {
        modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    }

    Row(
        modifier = rowModifier.testTag("transaction_item_${transaction.id}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ext.bg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = catInfo.emoji, fontSize = 18.sp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.note.ifBlank { transaction.category },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "${transaction.category} • ${transaction.date}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isToday) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ext.todayBg)
                                .border(1.dp, ext.todayBorder, CircleShape)
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "Hari Ini",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.todayText,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (transaction.location.isNotBlank() || transaction.method.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (transaction.location.isNotBlank()) {
                            TagChip(text = "📍 ${transaction.location}")
                        }
                        if (transaction.method.isNotBlank()) {
                            TagChip(text = "💳 ${transaction.method}")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.size(8.dp))

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = Formatters.formatRupiah(transaction.amount),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ext.primaryLight)
                        .clickable(onClick = onEdit)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("edit_trx_${transaction.id}")
                ) {
                    Text(
                        text = "✏️ Edit",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(StatusDangerSoft)
                        .clickable(onClick = onDelete)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("delete_trx_${transaction.id}")
                ) {
                    Text(
                        text = "🗑️",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StatusDangerRed
                    )
                }
            }
        }
    }
}

@Composable
private fun TagChip(text: String) {
    val ext = LocalSakuKuColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(ext.bg)
            .border(1.dp, ext.border, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = ext.muted,
            maxLines = 1
        )
    }
}
