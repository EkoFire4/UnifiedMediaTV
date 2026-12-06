package com.ekofire4.unifiedmediatv.portal

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Avatar(val id: String, val name: String, val glyph: String, val color: Long)
private val avatars = listOf(
    Avatar("lion", "Lion", "🦁", 0xFF67412D), Avatar("wolf", "Wolf", "🐺", 0xFF343D66),
    Avatar("fox", "Fox", "🦊", 0xFF713A43), Avatar("dragon", "Dragon", "🐉", 0xFF31554A),
    Avatar("robot", "Robot", "🤖", 0xFF483A79), Avatar("owl", "Owl", "🦉", 0xFF51435D),
    Avatar("panda", "Panda", "🐼", 0xFF39434D), Avatar("astronaut", "Astronaut", "🧑‍🚀", 0xFF273D65)
)

@Composable
fun VeloraAvatarPicker(selectedId: String?, animations: Boolean, onSelect: (String) -> Unit) {
    val motion = animations && (android.os.Build.VERSION.SDK_INT < 26 || android.animation.ValueAnimator.areAnimatorsEnabled())
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Choose your avatar", color = Color.White, fontSize = 24.sp)
        avatars.chunked(4).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                group.forEach { avatar ->
                    key(avatar.id) {
                        var focused by remember { mutableStateOf(false) }
                        val scale = remember { Animatable(1f) }
                        LaunchedEffect(focused, motion) {
                            if (focused && motion) {
                                scale.animateTo(1.10f, tween(250))
                                scale.animateTo(1.04f, tween(450))
                            } else scale.snapTo(1f)
                        }
                        val shape = RoundedCornerShape(16.dp)
                        Column(
                            Modifier.width(104.dp).onFocusChanged { focused = it.isFocused }
                                .clickable { onSelect(avatar.id) }
                                .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
                                .background(Color(avatar.color), shape)
                                .border(2.dp, if (focused || selectedId == avatar.id) Color(0xFFB78AFF) else Color.Transparent, shape)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(avatar.glyph, fontSize = 38.sp)
                            Text(avatar.name, color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
