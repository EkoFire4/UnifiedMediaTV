package com.ekofire4.unifiedmediatv.interfaceui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class VeloraNavItem(val id: String, val label: String, val symbol: String)

@Composable
fun VeloraSidebar(items: List<VeloraNavItem>, selectedId: String, expanded: Boolean,
                  motionEnabled: Boolean, onSelect: (String) -> Unit,
                  modifier: Modifier = Modifier, profileHeader: @Composable () -> Unit = {}) {
    val width by animateDpAsState(if (expanded) 220.dp else 64.dp,
        tween(if (motionEnabled) 180 else 0), label = "Velora sidebar")
    Column(modifier.width(width).fillMaxHeight().background(Color(0xFF100D20)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth().height(36.dp), verticalAlignment = Alignment.CenterVertically) {
            if (expanded) Text("Velora", color = Color(0xFFC5A5FF), fontSize = 20.sp, modifier = Modifier.weight(1f))
            Text(if (expanded) "«" else "»", color = Color.White, fontSize = 22.sp,
                modifier = Modifier.clickable { onSelect("toggle") }.padding(horizontal = 12.dp))
        }
        profileHeader()
        items.forEach { item ->
            key(item.id) {
                var focused by remember { mutableStateOf(false) }
                val active = focused || selectedId == item.id
                Row(Modifier.fillMaxWidth().height(40.dp)
                    .onFocusChanged { focused = it.isFocused }
                    .background(if (active) Color(0xFF53309B) else Color.Transparent, RoundedCornerShape(10.dp))
                    .clickable { onSelect(item.id) }.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(item.symbol, color = Color.White, fontSize = 20.sp)
                    if (expanded) {
                        Spacer(Modifier.width(12.dp))
                        Text(item.label, color = Color.White, fontSize = 15.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}
