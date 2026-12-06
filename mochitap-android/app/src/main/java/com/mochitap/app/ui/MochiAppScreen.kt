package com.mochitap.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.mochitap.app.data.CatSkin
import com.mochitap.app.data.Prefs
import com.mochitap.app.keyboard.TypingBus
import com.mochitap.app.service.OverlayService
import kotlinx.coroutines.launch

@Composable
fun MochiAppScreen() {
    val context = LocalContext.current
    val settings by Prefs.settings().collectAsState(initial = com.mochitap.app.data.CatSettings())
    var taps by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val notifyPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Mochi Tap", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Gato branco flutuante. As patas reagem ao ritmo da digitacao. O texto nao e lido nem salvo.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text("Toques locais nesta sessao: $taps", color = MaterialTheme.colorScheme.secondary)

        Button(
            onClick = {
                if (!Settings.canDrawOverlays(context)) {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            android.net.Uri.parse("package:${context.packageName}"),
                        ),
                    )
                    Toast.makeText(context, "Ative a sobreposicao e volte.", Toast.LENGTH_LONG).show()
                    return@Button
                }
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                OverlayService.start(context)
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Ativar gato") }

        Button(onClick = { OverlayService.stop(context) }, modifier = Modifier.fillMaxWidth()) {
            Text("Ocultar gato")
        }
        Button(
            onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Ativar leitura de teclas (opcional)") }
        Button(
            onClick = {
                TypingBus.tap(taps)
                taps += 1
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Testar patinha") }

        Text("Animacoes", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("HAPPY" to "Feliz", "SLEEP" to "Sono", "SURPRISE" to "Surpresa").forEach { (id, label) ->
                FilterChip(selected = false, onClick = { OverlayService.mood(context, id) }, label = { Text(label) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("LOVE" to "Amor", "CELEBRATE" to "Festa", "TOUCH" to "Toque").forEach { (id, label) ->
                FilterChip(selected = false, onClick = { OverlayService.mood(context, id) }, label = { Text(label) })
            }
        }

        Text("Tamanho ${(settings.size * 100).toInt()}%")
        Slider(
            value = settings.size,
            onValueChange = { value -> scope.launch { Prefs.update { it.copy(size = value) } } },
            valueRange = 0.7f..1.6f,
        )
        Text("Velocidade ${(settings.speed * 100).toInt()}%")
        Slider(
            value = settings.speed,
            onValueChange = { value -> scope.launch { Prefs.update { it.copy(speed = value) } } },
            valueRange = 0.6f..1.8f,
        )
        Text("Opacidade ${(settings.alpha * 100).toInt()}%")
        Slider(
            value = settings.alpha,
            onValueChange = { value -> scope.launch { Prefs.update { it.copy(alpha = value) } } },
            valueRange = 0.35f..1f,
        )

        RowSwitch("Efeitos", settings.effects) { on -> scope.launch { Prefs.update { it.copy(effects = on) } } }
        RowSwitch("Repouso dormindo", settings.restSleep) { on -> scope.launch { Prefs.update { it.copy(restSleep = on) } } }
        RowSwitch("Reagir ao toque", settings.touchReact) { on -> scope.launch { Prefs.update { it.copy(touchReact = on) } } }

        Text("Pele", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CatSkin.entries.forEach { skin ->
                FilterChip(
                    selected = settings.skin == skin,
                    onClick = { scope.launch { Prefs.update { it.copy(skin = skin) } } },
                    label = { Text(skin.name.lowercase()) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Teclado fisico e virtual so animam o gato com o servico de acessibilidade ligado. Sem isso, use Testar patinha. O app nao pede internet.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun RowSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
