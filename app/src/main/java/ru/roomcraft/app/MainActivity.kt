package ru.roomcraft.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

private val Navy = Color(0xFF142B4A)
private val Blue = Color(0xFF3478F6)
private val Pale = Color(0xFFF2F6FC)
private val Ink = Color(0xFF18263A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RoomCraftApp() }
    }
}

@Composable
fun RoomCraftApp() {
    var view by remember { mutableStateOf("2D") }
    var mode by remember { mutableStateOf("Планировка") }
    var width by remember { mutableIntStateOf(5) }
    var length by remember { mutableIntStateOf(4) }
    var selected by remember { mutableStateOf("Диван") }
    val furniture = listOf("Диван", "Кровать", "Стол", "Шкаф", "Растение")

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Pale)) {
        Column(Modifier.fillMaxSize().background(Pale).verticalScroll(rememberScrollState()).padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(Blue, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Text("RC", color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp)
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("RoomCraft", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("Дизайн пространства", color = Color.Gray, fontSize = 12.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("ПРОТОТИП", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(22.dp))
            Text("Мой проект", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("Создайте комнату и расставьте мебель", color = Color.Gray, fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)).padding(5.dp)) {
                listOf("2D", "3D").forEach { item ->
                    Box(Modifier.weight(1f).background(if (view == item) Blue else Color.Transparent, RoundedCornerShape(10.dp)).clickable { view = item }.padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                        Text(item, color = if (view == item) Color.White else Navy, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (view == "2D") "План комнаты" else "Объёмный просмотр", fontWeight = FontWeight.SemiBold, color = Ink)
                        Spacer(Modifier.weight(1f))
                        Text("$width × $length м", color = Blue, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    RoomPreview(view, width, length, furniture.indexOf(selected))
                    Text(if (view == "2D") "Вид сверху · условная визуализация" else "Упрощённая 3D-перспектива", color = Color.Gray, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Размеры комнаты", fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            DimensionControl("Ширина", width, { if (width > 2) width-- }, { if (width < 10) width++ })
            DimensionControl("Длина", length, { if (length > 2) length-- }, { if (length < 10) length++ })
            Spacer(Modifier.height(18.dp))
            Text("Режим работы", fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Планировка", "Интерьер").forEach { item ->
                    FilterChip(selected = mode == item, onClick = { mode = item }, label = { Text(item) })
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Добавить мебель", fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            furniture.chunked(3).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { item ->
                        FilterChip(selected = selected == item, onClick = { selected = item }, label = { Text(item, fontSize = 12.sp) })
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F0FF)), shape = RoundedCornerShape(14.dp)) {
                Text("Выбрано: $selected. Это стартовый прототип — размеры и режимы уже переключаются, а визуализация обновляется автоматически.", Modifier.padding(14.dp), color = Navy, fontSize = 12.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DimensionControl(title: String, value: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(Color.White, RoundedCornerShape(13.dp)).padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Ink, modifier = Modifier.weight(1f))
        IconButton(onClick = onMinus) { Icon(Icons.Default.Remove, contentDescription = "Уменьшить") }
        Text("$value м", color = Navy, fontWeight = FontWeight.Bold)
        IconButton(onClick = onPlus) { Icon(Icons.Default.Add, contentDescription = "Увеличить") }
    }
}

@Composable
private fun RoomPreview(view: String, width: Int, length: Int, furnitureIndex: Int) {
    Canvas(Modifier.fillMaxWidth().height(260.dp).background(Color(0xFFF7F9FD), RoundedCornerShape(12.dp)).padding(12.dp)) {
        val scale = min((size.width - 30f) / width, (size.height - 30f) / length)
        val rw = width * scale
        val rh = length * scale
        val left = (size.width - rw) / 2f
        val top = (size.height - rh) / 2f
        if (view == "2D") {
            drawRect(Color(0xFFE9EFF8), Offset(left, top), Size(rw, rh))
            drawRect(Navy, Offset(left, top), Size(rw, rh), style = Stroke(7f))
            val cell = scale / 2
            for (x in 1 until width * 2) drawLine(Color(0xFFD8E1EE), Offset(left + x * cell, top), Offset(left + x * cell, top + rh), 1f)
            for (y in 1 until length * 2) drawLine(Color(0xFFD8E1EE), Offset(left, top + y * cell), Offset(left + rw, top + y * cell), 1f)
            val colors = listOf(Color(0xFF77A8F5), Color(0xFF91B7A2), Color(0xFFD7B58A), Color(0xFF9C91C8), Color(0xFF6FAE8A))
            val fw = rw * .30f; val fh = rh * .22f
            drawRoundRect(colors[furnitureIndex.coerceIn(0,4)], Offset(left + rw*.12f, top + rh*.15f), Size(fw, fh), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f))
            drawRoundRect(Color(0xFFB7C9E2), Offset(left + rw*.55f, top + rh*.62f), Size(fw*.9f, fh*.85f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f))
        } else {
            val floor = Path().apply {
                moveTo(left + rw*.15f, top + rh*.25f); lineTo(left + rw*.85f, top + rh*.25f)
                lineTo(left + rw, top + rh*.78f); lineTo(left + rw*.3f, top + rh*.78f); close()
            }
            drawPath(floor, Color(0xFFE8DCCB))
            val back = Path().apply {
                moveTo(left + rw*.15f, top + rh*.25f); lineTo(left + rw*.15f, top - rh*.12f)
                lineTo(left + rw*.85f, top - rh*.12f); lineTo(left + rw*.85f, top + rh*.25f); close()
            }
            drawPath(back, Color(0xFFE8F0FA))
            drawPath(back, Navy, style = Stroke(5f))
            drawLine(Navy, Offset(left + rw*.15f, top + rh*.25f), Offset(left + rw*.3f, top + rh*.78f), 5f)
            drawLine(Navy, Offset(left + rw*.85f, top + rh*.25f), Offset(left + rw, top + rh*.78f), 5f)
            drawLine(Navy, Offset(left + rw*.3f, top + rh*.78f), Offset(left + rw, top + rh*.78f), 5f)
            drawRoundRect(Color(0xFF77A8F5), Offset(left + rw*.27f, top + rh*.08f), Size(rw*.25f, rh*.17f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f))
            drawRoundRect(Color(0xFFB7C9E2), Offset(left + rw*.56f, top + rh*.43f), Size(rw*.23f, rh*.17f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f))
        }
    }
}
