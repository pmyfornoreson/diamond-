package com.diamond.feature.pill

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diamond.core.ui.PillState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun PillRoot(
    state: StateFlow<PillState>,
    onTap: () -> Unit,
    onMediaToggle: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onMediaPrev: () -> Unit = {},
    onOpenPhone: () -> Unit = {}
) {
    val s by state.collectAsState()
    AnimatedContent(
        targetState = s,
        transitionSpec = {
            (scaleIn(spring(stiffness = Spring.StiffnessMedium)) + fadeIn()) togetherWith
                (scaleOut(spring(stiffness = Spring.StiffnessMedium)) + fadeOut())
        },
        label = "pill"
    ) { st ->
        Box(
            modifier = Modifier
                .shadow(6.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF1C1C1E))
                .clickable { onTap() }
                .padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            when (st) {
                is PillState.Clock -> Text(
                    st.time,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
                is PillState.Notification -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF7C4DFF))
                    )
                    Text(
                        st.app,
                        color = Color(0xFFB388FF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        st.title.ifBlank { st.text },
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (st.count > 1) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x33FFFFFF))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("+${st.count - 1}", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
                is PillState.Media -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(st.title.ifBlank { "No media" }, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (st.artist.isNotBlank()) Text(st.artist, color = Color(0xFFB388FF), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("⏮", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { onMediaPrev() }.padding(4.dp))
                    Text(if (st.playing) "⏸" else "▶", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onMediaToggle() }.padding(4.dp))
                    Text("⏭", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { onMediaNext() }.padding(4.dp))
                }
                is PillState.Call -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("📞", fontSize = 14.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(st.caller.ifBlank { "Unknown" }, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(st.status, color = Color(0xFFEF5350), fontSize = 11.sp)
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF7C4DFF)).clickable { onOpenPhone() }.padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text("Open", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                PillState.Expanded -> Text("Diamond ✨", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}