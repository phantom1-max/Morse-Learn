package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CostumeCatalog
import com.example.ui.MorseViewModel
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotCharacter
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.liquidGlass

@Composable
fun ShopScreen(viewModel: MorseViewModel) {
    val context = LocalContext.current
    val userProfile by viewModel.userProfile.collectAsState()
    val costumes = CostumeCatalog.COSTUMES

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("costume_shop_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // TOP STAGE: FROSTED GLASS MASCOT SHOWCASE & GEM WALLET
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                tintColor = Color(0xFF1CB0F6),
                glassAlpha = 0.72f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Glass Gem Wallet Pill
                    Box(
                        modifier = Modifier.liquidGlass(
                            shape = RoundedCornerShape(22.dp),
                            tintColor = Color(0xFF1CB0F6),
                            accentBorderColor = Color(0xFF81D4FA),
                            glassAlpha = 1.6f
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Diamond,
                                contentDescription = "Gems",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${userProfile.gems} GEMS",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mascot Display with speech bubble
                    MascotCharacter(
                        costumeId = userProfile.equippedCostumeId,
                        speechBubbleText = "Dress me up for your Morse missions!",
                        size = 140.dp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "DASH & DOT",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    val equippedCostume = costumes.firstOrNull { it.id == userProfile.equippedCostumeId }
                    Text(
                        text = "Current Outfit: ${equippedCostume?.name ?: "Classic"}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Outfits & Costumes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${userProfile.unlockedCostumeIds.size} / ${costumes.size} Owned",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // COSTUME ITEMS LIST
        items(costumes) { costume ->
            val isOwned = userProfile.unlockedCostumeIds.contains(costume.id)
            val isEquipped = userProfile.equippedCostumeId == costume.id
            val canAfford = userProfile.gems >= costume.price

            val cardInteraction = remember { MutableInteractionSource() }
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .bouncyPressScale(cardInteraction, pressedScale = 0.96f)
                    .testTag("costume_card_${costume.id}"),
                shape = RoundedCornerShape(22.dp),
                accentBorderColor = if (isEquipped) Color(0xFF58CC02) else null,
                borderWidth = if (isEquipped) 2.dp else 1.dp,
                tintColor = if (isEquipped) Color(0xFF58CC02) else null,
                glassAlpha = if (isEquipped) 0.55f else 1f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mini Mascot Preview in Costume
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(costume.primaryColorHex).copy(alpha = 0.15f))
                            .border(1.dp, Color(costume.primaryColorHex).copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        MascotCharacter(
                            costumeId = costume.id,
                            size = 64.dp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = costume.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(costume.primaryColorHex).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = costume.badge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(costume.primaryColorHex),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = costume.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Action Button
                        if (isEquipped) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF58CC02), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "EQUIPPED",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    color = Color(0xFF58CC02)
                                )
                            }
                        } else if (isOwned) {
                            FilledTonalButton(
                                onClick = {
                                    viewModel.equipCostume(costume.id)
                                    Toast.makeText(context, "${costume.name} equipped!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("equip_button_${costume.id}")
                            ) {
                                Text("Equip Outfit")
                            }
                        } else {
                            Button(
                                onClick = {
                                    val success = viewModel.buyCostume(costume)
                                    if (success) {
                                        Toast.makeText(context, "Unlocked and equipped ${costume.name}!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Need more gems! Earn gems by completing lessons.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                enabled = canAfford,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1CB0F6)
                                ),
                                modifier = Modifier.testTag("buy_button_${costume.id}")
                            ) {
                                Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Unlock (${costume.price} 💎)")
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(104.dp))
        }
    }
}
