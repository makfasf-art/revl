package com.revl.app

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Notif(val id: String, val app: String, val title: String, val text: String, val time: Long)

/** Local only; noBackupFilesDir keeps history out of cloud backup. */
object NotifStore {
    var items by mutableStateOf(listOf<Notif>()); private set
    var seen by mutableLongStateOf(0L); private set
    val unread get() = items.count { it.time > seen }
    private var loaded = false
    private fun file(c: Context) = File(c.noBackupFilesDir, "notif.json")
    private fun prefs(c: Context) = c.getSharedPreferences("notif", Context.MODE_PRIVATE)

    fun load(c: Context) {
        if (loaded) return
        loaded = true
        seen = prefs(c).getLong("seen", 0L)
        items = runCatching {
            val a = JSONArray(file(c).readText())
            List(a.length()) { a.getJSONObject(it).run { Notif(getString("i"), getString("a"), getString("t"), getString("x"), getLong("w")) } }
        }.getOrDefault(emptyList())
    }
    private fun save(c: Context, list: List<Notif>) {
        items = list
        val a = JSONArray()
        list.forEach { a.put(JSONObject().put("i", it.id).put("a", it.app).put("t", it.title).put("x", it.text).put("w", it.time)) }
        runCatching { file(c).writeText(a.toString()) }
    }
    fun add(c: Context, n: Notif) { load(c); save(c, (listOf(n) + items.filterNot { it.id == n.id }).sortedByDescending { it.time }.take(300)) }
    fun clear(c: Context) = save(c, emptyList())
    fun markSeen(c: Context) { seen = System.currentTimeMillis(); prefs(c).edit().putLong("seen", seen).apply() }
}

class RevlNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        runCatching { activeNotifications?.forEach { onNotificationPosted(it) } }
    }
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val s = sbn ?: return
        val n = s.notification
        if (s.packageName == packageName || s.isOngoing || n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val e = n.extras
        val title = e.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = (e.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: e.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
        val app = runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(s.packageName, 0)).toString() }.getOrDefault(s.packageName)
        NotifStore.add(this, Notif("${s.key}|${s.postTime}", app, title, text, s.postTime))
    }
}

private fun hasAccess(c: Context): Boolean {
    val me = ComponentName(c, RevlNotificationListener::class.java)
    return Settings.Secure.getString(c.contentResolver, "enabled_notification_listeners")
        .orEmpty().split(':').any { ComponentName.unflattenFromString(it) == me }
}

@Composable fun NotificationHub() {
    val c = LocalContext.current
    var access by remember { mutableStateOf(hasAccess(c)) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) { access = hasAccess(c); onPauseOrDispose {} }
    LaunchedEffect(NotifStore.items) { NotifStore.markSeen(c) }

    Text(if (access) "Akses notifikasi aktif" else "Akses belum diizinkan. Aktifkan REVL di Pengaturan. Data hanya disimpan di perangkat.", color = Color.White, fontSize = 13.sp)
    TextButton(onClick = { runCatching { c.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } }) { Text("KELOLA AKSES NOTIFIKASI") }
    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Cari notifikasi") }, singleLine = true)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(filter == null, { filter = null }, { Text("Semua") })
        NotifStore.items.map { it.app }.distinct().forEach { a -> FilterChip(filter == a, { filter = a }, { Text(a) }) }
    }
    val shown = NotifStore.items.filter { (filter == null || it.app == filter) && "${it.app} ${it.title} ${it.text}".contains(query, true) }
    Text("${shown.size} notifikasi", color = Color.Gray, fontSize = 11.sp)
    if (NotifStore.items.isNotEmpty()) TextButton(onClick = { confirm = true }) { Text("HAPUS RIWAYAT") }
    if (shown.isEmpty()) Text("Belum ada notifikasi untuk ditampilkan.", color = Color.Gray, modifier = Modifier.padding(vertical = 24.dp))
    val format = remember { SimpleDateFormat("dd MMM, HH:mm", Locale("id", "ID")) }
    shown.forEach { n ->
        Card(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(Modifier.padding(12.dp)) {
                Text("${n.app} • ${format.format(Date(n.time))}", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                Text(n.title.ifBlank { "(tanpa judul)" }, color = Color.White, fontWeight = FontWeight.Bold)
                Text(n.text.ifBlank { "(isi tidak tersedia)" }, color = Color.LightGray, fontSize = 13.sp)
            }
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Hapus semua riwayat?") },
        confirmButton = { TextButton(onClick = { NotifStore.clear(c); filter = null; confirm = false }) { Text("HAPUS") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("BATAL") } })
}
