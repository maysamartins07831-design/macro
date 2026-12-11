package com.macromaster.mobile

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090D18)
private val Panel = Color(0xFF151C2D)
private val Purple = Color(0xFF8B5CF6)
private val Muted = Color(0xFF98A2B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MacroMasterScreen { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } }
    }
}

@Composable
private fun MacroMasterScreen(openAccessibility: () -> Unit) {
    var hold by remember { mutableFloatStateOf(80f) }
    var interval by remember { mutableFloatStateOf(250f) }
    var repeats by remember { mutableFloatStateOf(50f) }
    var x by remember { mutableStateOf("540") }
    var y by remember { mutableStateOf("960") }
    var infinite by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Pronto para configurar") }
    var enabled by remember { mutableStateOf(false) }

    fun refreshService() {
        val expected = "com.macromaster.mobile/" + MacroAccessibilityService::class.java.name
        val list = Settings.Secure.getString(MacroMasterApp.context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
        enabled = list.split(':').any { it.equals(expected, true) }
    }

    LaunchedEffect(Unit) { refreshService() }

    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, secondary = Color(0xFF38BDF8), background = Bg, surface = Panel)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17142B), Bg, Color(0xFF080B13))))) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(16.dp), color = Purple.copy(alpha = .18f)) {
                        Icon(Icons.Default.Bolt, null, tint = Color(0xFFC4B5FD), modifier = Modifier.padding(12.dp).size(28.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("MACROMASTER", fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        Text("AUTOMAÇÃO NA PONTA DOS DEDOS", fontSize = 9.sp, color = Muted, letterSpacing = 1.1.sp)
                    }
                    Surface(color = Color(0xFF16352F), shape = RoundedCornerShape(50)) {
                        Text(if (running && !paused) "ATIVO" else "PRONTO", color = Color(0xFF6EE7B7), modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("PAINEL DE CONTROLE", Icons.Default.TouchApp)
                        Text(message, color = Muted, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                refreshService()
                                if (!enabled) { message = "Ative o serviço nas configurações de acessibilidade."; openAccessibility() }
                                else {
                                    MacroAccessibilityService.instance?.startMacro(
                                        x.toIntOrNull() ?: 540, y.toIntOrNull() ?: 960,
                                        hold.toLong(), interval.toLong(), if (infinite) 0 else repeats.toInt()
                                    )
                                    running = true; paused = false; message = "Macro em execução"
                                }
                            }, modifier = Modifier.weight(1f).height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(14.dp)) {
                                Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(5.dp)); Text("Iniciar")
                            }
                            OutlinedButton(onClick = {
                                if (paused) { MacroAccessibilityService.instance?.resumeMacro(); paused = false; message = "Macro retomado" }
                                else { MacroAccessibilityService.instance?.pauseMacro(); paused = true; message = "Macro pausado" }
                            }, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
                                Icon(if (paused) Icons.Default.PlayArrow else Icons.Default.Pause, null); Spacer(Modifier.width(4.dp)); Text(if (paused) "Retomar" else "Pausar")
                            }
                            OutlinedButton(onClick = {
                                MacroAccessibilityService.instance?.stopMacro()
                                running = false; paused = false; message = "Macro interrompido"
                            }, modifier = Modifier.height(50.dp), shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(horizontal = 12.dp)) {
                                Icon(Icons.Default.Stop, null, tint = Color(0xFFF87171))
                            }
                        }
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("AJUSTES DO CLIQUE", Icons.Default.Tune)
                        SettingSlider("Duração do toque", hold.toInt().toString() + " ms", hold, 20f, 2000f, "Tempo que o dedo permanece pressionado") { hold = it }
                        SettingSlider("Intervalo entre ações", interval.toInt().toString() + " ms", interval, 50f, 5000f, "Pausa antes do próximo toque") { interval = it }
                        HorizontalDivider(color = Color.White.copy(alpha = .08f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Repetições", fontWeight = FontWeight.SemiBold)
                                Text(if (infinite) "Execução contínua" else repeats.toInt().toString() + " ciclos", color = Muted, fontSize = 12.sp)
                            }
                            Switch(checked = infinite, onCheckedChange = { infinite = it })
                        }
                        if (!infinite) Slider(value = repeats, onValueChange = { repeats = it }, valueRange = 1f..500f, steps = 498)
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("POSIÇÃO NA TELA", Icons.Default.MyLocation)
                        Text("Informe as coordenadas em pixels da tela do aparelho.", color = Muted, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(value = x, onValueChange = { x = it.filter(Char::isDigit) }, label = { Text("Eixo X") }, modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = y, onValueChange = { y = it.filter(Char::isDigit) }, label = { Text("Eixo Y") }, modifier = Modifier.weight(1f), singleLine = true)
                        }
                        Text("As coordenadas variam conforme a resolução e a orientação do aparelho.", color = Muted, fontSize = 11.sp)
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF18253A)), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, tint = Color(0xFF38BDF8), contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Permissão de acessibilidade", fontWeight = FontWeight.Bold)
                            Text(if (enabled) "Serviço habilitado" else "Necessária para tocar em outros apps", color = Muted, fontSize = 12.sp)
                        }
                        TextButton(onClick = openAccessibility) { Text("Configurar") }
                    }
                }
                Text("Use somente onde a automação for permitida. A ativação do serviço é manual e controlada pelo Android.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFFA78BFA), modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, fontWeight = FontWeight.Bold, letterSpacing = .7.sp, fontSize = 13.sp)
    }
}

@Composable
private fun SettingSlider(title: String, valueText: String, value: Float, min: Float, max: Float, hint: String, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(valueText, color = Color(0xFFC4B5FD), fontWeight = FontWeight.Bold)
        }
        Text(hint, color = Muted, fontSize = 11.sp)
        Slider(value = value, onValueChange = onChange, valueRange = min..max)
    }
}
