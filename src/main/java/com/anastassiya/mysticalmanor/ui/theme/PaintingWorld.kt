package com.anastassiya.mysticalmanor.ui.theme
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
@Composable fun PaintingWorld(id: String, entering: Boolean) {
 val accent = when(id) { "garden" -> Color(0xFF77C8A0); "kingdom" -> Color(0xFFE3A65D); else -> Color(0xFF9D9AF7) }
 val phase by rememberInfiniteTransition(label="world").animateFloat(0f, 6.28318f, infiniteRepeatable(tween(6500,easing=LinearEasing)),label="orbit")
 val scale by animateFloatAsState(if(entering) 1.35f else 1f,label="portal")
 val shape = RoundedCornerShape(18.dp)
 Box(Modifier.fillMaxWidth().height(160.dp).clip(shape).background(Brush.verticalGradient(listOf(Color(0xFF171224),accent.copy(alpha=.35f)))).border(2.dp,ManorGold,shape),contentAlignment=Alignment.Center) {
  Canvas(Modifier.matchParentSize()) {
   repeat(32) { i -> val angle = phase + i * 2.399f; val radius = size.minDimension * (.12f + (i%8)*.045f)*scale
    drawCircle(accent.copy(alpha=.45f), (2+i%3).dp.toPx(), Offset(center.x+cos(angle)*radius*1.7f,center.y+sin(angle)*radius)) }
   drawCircle(accent.copy(alpha=.25f),size.minDimension*.32f*scale,style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
  }
  Text(when(id){"garden"->"❧";"kingdom"->"♜";else->"☾"},color=ManorGold,fontSize=52.sp)
 }
}
