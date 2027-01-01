package com.romhub.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Rom(val name: String, val tag: String, val description: String, val url: String, val category: String)

private val roms = listOf(
    Rom("LineageOS", "MINIMALISTA", "Android de código abierto; se puede usar sin Google Apps para una instalación más ligera.", "https://lineageos.org/", "Ligera"),
    Rom("crDroid", "PERSONALIZABLE", "ROM basada en Android con muchas opciones de personalización.", "https://crdroid.net/", "Popular"),
    Rom("PixelOS", "ESTILO PIXEL", "Experiencia Android inspirada en los teléfonos Pixel.", "https://pixelos.net/", "Popular"),
    Rom("/e/OS", "PRIVACIDAD", "Sistema Android centrado en privacidad y servicios alternativos.", "https://e.foundation/e-os/", "Popular"),
    Rom("GrapheneOS", "SEGURIDAD", "Sistema centrado en seguridad, para dispositivos oficialmente compatibles.", "https://grapheneos.org/", "Popular")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RomHubApp() }
    }
}

@Composable
private fun RomHubApp() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf("Sistemas") }
    var selectedImage by remember { mutableStateOf<VmImage?>(null) }
    val vmEngine = remember { UnavailableVirtualMachineEngine() }
    val hostCapabilities = remember { VirtualizationCapabilities.inspect(context) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            selectedImage = VmImage(uri.lastPathSegment?.substringAfterLast('/') ?: "Imagen del sistema", uri.toString(), "Imagen/archivo")
            tab = "Máquina"
        }
    }
    val picked = remember { mutableStateListOf<Pair<String, Uri>>() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "Archivo ZIP"
            picked.add(name to uri)
            tab = "Mis ZIP"
        }
    }
    val bg = Color(0xFF080B12)
    val panel = Color(0xFF121A27)
    val neon = Color(0xFF42F5C5)
    MaterialTheme(colorScheme = darkColorScheme(
        primary = neon, secondary = Color(0xFFB36BFF), background = bg,
        surface = panel, onPrimary = Color.Black, onBackground = Color(0xFFEAF2FF),
        onSurface = Color(0xFFEAF2FF)
    )) {
        Scaffold(containerColor = bg, bottomBar = {
            NavigationBar(containerColor = panel) {
                listOf("Sistemas", "Máquina", "Mis ZIP", "Info").forEach { item ->
                    NavigationBarItem(selected = tab == item, onClick = { tab = item },
                        icon = { Icon(if (item == "Mis ZIP") Icons.Default.Download else if (item == "Info") Icons.Default.Security else if (item == "Máquina") Icons.Default.PowerSettingsNew else Icons.Default.Memory, null) },
                        label = { Text(item) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(18.dp))
                Text("ROM-HUB", fontSize = 29.sp, fontWeight = FontWeight.Black, color = neon)
                Text("ANDROID SYSTEM EXPLORER  •  v1.0", color = Color(0xFF8A9BB2), fontSize = 11.sp)
                Spacer(Modifier.height(18.dp))
                when (tab) {
                    "Sistemas" -> {
                        Text("Explora sistemas", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Los ZIP de instalación de ROM no son discos virtuales arrancables.", color = Color(0xFF9EACC0), fontSize = 13.sp)
                        Text("Las descargas directas se habilitarán cuando haya imágenes virtuales compatibles y verificables.", color = Color(0xFF9EACC0), fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(roms) { rom ->
                                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(rom.name, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            Surface(color = Color(0xFF183C3A), shape = RoundedCornerShape(8.dp)) {
                                                Text(rom.tag, color = neon, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(7.dp))
                                            }
                                        }
                                        Spacer(Modifier.height(7.dp))
                                        Text(rom.description, color = Color(0xFFB3C0D0), fontSize = 13.sp)
                                        Spacer(Modifier.height(12.dp))
                                        Button(onClick = {}, enabled = false) {
                                            Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(7.dp))
                                            Text("Descarga integrada próximamente")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "Máquina" -> {
                        Text("MÁQUINA VIRTUAL", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = neon)
                        Spacer(Modifier.height(8.dp))
                        Text("Prepara una imagen de sistema para ejecutarla dentro de ROM-HUB.", color = Color(0xFFB3C0D0), fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Memory, null, tint = neon)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Motor de virtualización", fontWeight = FontWeight.Bold)
                                }
                                Text("Motor QEMU: pendiente de integración", color = Color(0xFFFFC66D), fontWeight = FontWeight.Bold)
                                Text("Diagnóstico de este móvil", fontWeight = FontWeight.SemiBold)
                                Text("Arquitectura: ${hostCapabilities.abi} · 64 bits: ${if (hostCapabilities.is64Bit) "Sí" else "No"}", color = Color(0xFFB3C0D0), fontSize = 12.sp)
                                Text("Aceleración: ${hostCapabilities.acceleration}", color = neon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(hostCapabilities.explanation, color = Color(0xFFB3C0D0), fontSize = 12.sp)
                                Text("RAM disponible ahora: ${hostCapabilities.availableMemoryMb} MB", color = Color(0xFFB3C0D0), fontSize = 12.sp)
                                Text("Shizuku: no es necesario para QEMU en modo TCG y no puede crear /dev/kvm si el kernel no lo ofrece.", color = Color(0xFF9EACC0), fontSize = 12.sp)
                                Text("La app todavía no arranca Android invitado. No simula un arranque ni modifica tu Android.", color = Color(0xFFB3C0D0), fontSize = 13.sp)
                                Divider(color = Color(0xFF263448))
                                Text("Imagen seleccionada", fontWeight = FontWeight.SemiBold)
                                Text(selectedImage?.displayName ?: "Ninguna imagen importada", color = Color(0xFF9EACC0), fontSize = 13.sp)
                                OutlinedButton(onClick = { imagePicker.launch(arrayOf("application/octet-stream", "application/x-iso9660-image", "application/x-qemu-disk", "*/*")) }) {
                                    Icon(Icons.Default.Add, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Importar imagen")
                                }
                                Button(onClick = { selectedImage?.let { vmEngine.start(it) } }, enabled = selectedImage != null && vmEngine.isAvailable, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.PowerSettingsNew, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("ARRANCAR SISTEMA")
                                }
                                Text("El arranque estará disponible cuando se integre un motor ARM64 compatible con Android invitado.", color = Color(0xFF8192A8), fontSize = 11.sp)
                            }
                        }
                    }
                    "Mis ZIP" -> {
                        Text("Mis archivos ZIP", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Selecciona archivos locales para tenerlos organizados. No se instalan ni se flashean.", color = Color(0xFF9EACC0), fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { picker.launch(arrayOf("application/zip", "application/octet-stream")) }) {
                            Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Añadir ZIP")
                        }
                        Spacer(Modifier.height(12.dp))
                        if (picked.isEmpty()) Text("Todavía no has añadido ningún archivo.", color = Color(0xFF9EACC0))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(picked) { file ->
                                Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Memory, null, tint = neon)
                                        Spacer(Modifier.width(10.dp))
                                        Text(file.first, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                        Text("ZIP", color = neon, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Text("Acerca de ROM-HUB", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Text("ROM-HUB es un catálogo y organizador de archivos. No instala sistemas operativos, no desbloquea el bootloader y no modifica particiones.", color = Color(0xFFB3C0D0))
                        Spacer(Modifier.height(12.dp))
                        Text("Antes de instalar una ROM por otros medios:", color = neon, fontWeight = FontWeight.Bold)
                        Text("• Comprueba que el modelo exacto aparece en la lista oficial de dispositivos compatibles.\n• Lee las instrucciones del proyecto.\n• Haz una copia de seguridad.\n• Ten en cuenta que el proceso puede borrar datos o dejar el dispositivo inutilizable si se usa un archivo incorrecto.", color = Color(0xFFB3C0D0))
                    }
                }
            }
        }
    }
}
