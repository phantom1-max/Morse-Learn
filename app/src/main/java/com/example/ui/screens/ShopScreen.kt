package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CostumeCatalog
import com.example.ui.MorseViewModel
import com.example.ui.components.DuoBadge
import com.example.ui.components.DuoButton
import com.example.ui.components.DuoCard
import com.example.ui.components.DuoOutlinedButton
import com.example.ui.components.DuoSectionHeader
import com.example.ui.components.MascotCharacter
import com.example.ui.theme.DuoBlue
import com.example.ui.theme.DuoBlueLip
import com.example.ui.theme.DuoGreen
import com.example.ui.theme.DuoGreenLip
import com.example.ui.theme.DuoGreenSoftDark
import com.example.ui.theme.DuoGreenSoftLight
import com.example.ui.theme.DuoGreenTextDark
import com.example.ui.theme.DuoGreenTextLight

@Composable
fun ShopScreen(viewModel: MorseViewModel) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val userProfile by viewModel.userProfile.collectAsState()
    val costumes = CostumeCatalog.COSTUMES

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("costume_shop_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            DuoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                containerColor = DuoBlue,
                borderColor = DuoBlue,
                lipColor = DuoBlueLip,
                borderWidth = 0.dp,
                lipHeight = 5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Diamond, contentDescription = "Gems", tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${userProfile.gems} GEMS",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    MascotCharacter(
                        costumeId = userProfile.equippedCostumeId,
                        speechBubbleText = "Dress me up for your missions!",
                        size = 132.dp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "DASH & DOT",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )

                    val equippedCostume = costumes.firstOrNull { it.id == userProfile.equippedCostumeId }
                    Text(
                        text = "Wearing: ${equippedCostume?.name ?: "Classic Brass"}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.90f)
                    )
                }
            }
        }

        item {
            DuoSectionHeader(
                title = "Outfits",
                trailing = {
                    Text(
                        text = "${userProfile.unlockedCostumeIds.size} / ${costumes.size} owned",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
        }

        items(costumes) { costume ->
            val isOwned = userProfile.unlockedCostumeIds.contains(costume.id)
            val isEquipped = userProfile.equippedCostumeId == costume.id
            val canAfford = userProfile.gems >= costume.price
            val accent = Color(costume.primaryColorHex)

            DuoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("costume_card_${costume.id}"),
                shape = RoundedCornerShape(20.dp),
                containerColor = if (isEquipped) {
                    if (isDark) DuoGreenSoftDark else DuoGreenSoftLight
                } else null,
                borderColor = if (isEquipped) DuoGreen else null,
                lipColor = if (isEquipped) DuoGreenLip else null,
                lipHeight = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .border(2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        MascotCharacter(costumeId = costume.id, size = 62.dp)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = costume.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            DuoBadge(text = costume.badge, backgroundColor = accent)
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = costume.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (isEquipped) {
                            val equippedColor = if (isDark) DuoGreenTextDark else DuoGreenTextLight
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = equippedColor, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "EQUIPPED",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    color = equippedColor
                                )
                            }
                        } else if (isOwned) {
                            DuoOutlinedButton(
                                onClick = {
                                    viewModel.equipCostume(costume.id)
                                    Toast.makeText(context, "${costume.name} equipped!", Toast.LENGTH_SHORT).show()
                                },
                                accentColor = DuoGreen,
                                height = 42.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("equip_button_${costume.id}")
                            ) {
                                Text("EQUIP", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                            }
                        } else {
                            DuoButton(
                                onClick = {
                                    val success = viewModel.buyCostume(costume)
                                    if (success) {
                                        Toast.makeText(context, "Unlocked ${costume.name}!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Need more gems!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                enabled = canAfford,
                                containerColor = DuoBlue,
                                lipColor = DuoBlueLip,
                                height = 42.dp,
                                lipHeight = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("buy_button_${costume.id}")
                            ) {
                                Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("UNLOCK (${costume.price})", fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(108.dp))
        }
    }
}
