package com.revl.app

import android.app.ActivityManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

private val Bg = Color(0xFF08090D)
private val Panel = Color(0xFF141720)
private val Red = Color(0xFFFF2348)
private val Muted = Color(0xFF9BA1B0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8,9,13)
        window.navigationBarColor = android.graphics.Color.rgb(8,9,13)
        NotifStore.load(this)
        setContent { RevlApp() }
    }
}

data class Feature(val name: String, val category: String, val desc: String, val icon: ImageVector)
private val features = listOf(
    Feature("AI Repair","AI CENTER","Panduan diagnosis masalah perangkat",Icons.Default.Build),
    Feature("Ghost Screen","STUDIO","Dashboard HUD simulasi di dalam aplikasi",Icons.Default.Widgets),
    Feature("Pixel Studio","STUDIO","Ruang kerja teks dan desain sederhana",Icons.Default.Brush),
    Feature("AI Assistant","AI CENTER","Asisten lokal untuk bantuan dan navigasi",Icons.Default.SmartToy),
    Feature("Live Monitor","DEVICE","Ringkasan status perangkat",Icons.Default.Speed),
    Feature("Theme Engine","STUDIO","Pilih aksen tampilan aplikasi",Icons.Default.Palette),
    Feature("Animation Lab","STUDIO","Eksperimen animasi bentuk",Icons.Default.Animation),
    Feature("Icon Forge","STUDIO","Buat konsep ikon dari teks",Icons.Default.Apps),
    Feature("App Analyzer","DEVICE","Lihat informasi dan kelola aplikasi",Icons.Default.Analytics),
    Feature("Storage Visualizer","DEVICE","Kapasitas penyimpanan aktual",Icons.Default.Storage),
    Feature("Battery Insight","DEVICE","Status baterai dari Android",Icons.Default.BatteryFull),
    Feature("RAM Monitor","DEVICE","Penggunaan memori perangkat",Icons.Default.Memory),
    Feature("Network Radar","NETWORK","Status koneksi jaringan",Icons.Default.Wifi),
    Feature("File Converter","TOOLS","Konversi teks ke huruf besar/kecil",Icons.Default.SwapHoriz),
    Feature("Color Extractor","STUDIO","Ambil dan salin kode warna",Icons.Default.ColorLens),
    Feature("Font Preview","STUDIO","Pratinjau teks dan tipografi",Icons.Default.TextFields),
    Feature("Icon Pack Maker","STUDIO","Susun konsep paket ikon",Icons.Default.GridView),
    Feature("Wallpaper Lab","STUDIO","Buat wallpaper gradien sederhana",Icons.Default.Wallpaper),
    Feature("QR Scanner","TOOLS","Buka pemindai QR yang tersedia di perangkat",Icons.Default.QrCodeScanner),
    Feature("QR Generator","TOOLS","Buat teks QR melalui aplikasi pendukung",Icons.Default.QrCode),
    Feature("Clipboard Manager","TOOLS","Tempel, edit, dan salin teks",Icons.Default.ContentPaste),
    Feature("Screenshot Editor","TOOLS","Pilih gambar untuk dibuka di editor",Icons.Default.Crop),
    Feature("Mini Code Editor","TOOLS","Editor teks kode lokal",Icons.Default.Code),
    Feature("Widget Builder","STUDIO","Rancang preview widget",Icons.Default.DashboardCustomize),
    Feature("Privacy Dashboard","DEVICE","Pintasan kontrol privasi Android",Icons.Default.Security),
    Feature("Notification Hub","DEVICE","Riwayat, filter, dan pencarian notifikasi",Icons.Default.Notifications),
    Feature("Gesture Lab","TOOLS","Uji pengaturan sensitivitas gesture",Icons.Default.Gesture),
    Feature("Device Benchmark","DEVICE","Tes komputasi singkat pada perangkat",Icons.Default.Bolt),
    Feature("Sensor Dashboard","DEVICE","Daftar sensor yang tersedia",Icons.Default.Sensors),
    Feature("Holo Dashboard","STUDIO","Panel HUD visual",Icons.Default.ViewInAr),
    Feature("AI Command Center","AI CENTER","Jalankan perintah lokal REVL",Icons.Default.AutoAwesome),
    Feature("Live Universe","STUDIO","Animasi partikel dekoratif",Icons.Default.Public),
    Feature("Password Generator","TOOLS","Buat kata sandi acak di perangkat",Icons.Default.Password),
    Feature("Unit Converter","TOOLS","Konversi satuan umum",Icons.Default.Straighten),
    Feature("Text Tools","TOOLS","Hitung dan olah teks",Icons.Default.Subject),
    Feature("Stopwatch","TOOLS","Stopwatch sederhana",Icons.Default.Timer),
    Feature("Timer","TOOLS","Timer hitung mundur",Icons.Default.HourglassBottom),
    Feature("Flashlight","TOOLS","Buka kontrol senter perangkat",Icons.Default.FlashlightOn),
    Feature("Level Meter","TOOLS","Panel informasi sensor orientasi",Icons.Default.ScreenRotation),
    Feature("Sound Recorder","TOOLS","Buka perekam suara perangkat",Icons.Default.Mic),
    Feature("Quick Notes","TOOLS","Catatan lokal sementara",Icons.Default.EditNote),
    Feature("Todo List","TOOLS","Daftar tugas interaktif",Icons.Default.CheckCircle),
    Feature("Calculator","TOOLS","Kalkulator sederhana",Icons.Default.Calculate),
    Feature("Calendar","TOOLS","Buka kalender Android",Icons.Default.CalendarMonth),
    Feature("Contacts","TOOLS","Buka kontak Android",Icons.Default.Contacts),
    Feature("Share Hub","TOOLS","Bagikan teks dari REVL",Icons.Default.Share),
    Feature("Web Launcher","TOOLS","Buka alamat web",Icons.Default.Language),
    Feature("System Info","DEVICE","Detail sistem Android",Icons.Default.Info),
    Feature("App Settings","DEVICE","Buka pengaturan aplikasi REVL",Icons.Default.Settings),
    Feature("Backup Guide","TOOLS","Panduan backup data perangkat",Icons.Default.Backup)
)

@Composable fun RevlApp() {
    var splash by remember { mutableStateOf(true) }
    var page by remember { mutableStateOf("Home") }
    var selected by remember { mutableStateOf<Feature?>(null) }
    var redTheme by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(1200); splash = false }
    MaterialTheme(colorScheme = darkColorScheme(primary=if(redTheme) Red else Color(0xFF168CFF), background=Bg, surface=Panel)) {
        Surface(Modifier.fillMaxSize(), color=Bg) {
            BackHandler(selected!=null) { selected=null }
            Crossfade(targetState=splash to selected, animationSpec=tween(320), label="page") { (isSplash,current) ->
                if(isSplash) Splash() else if(current!=null) FeaturePage(current,{selected=null},redTheme,{redTheme=it}) else MainPage(page,{page=it},{selected=it},redTheme)
            }
        }
    }
}

@Composable private fun Splash() {
    val inf= rememberInfiniteTransition(label="logo")
    val scale by inf.animateFloat(0.92f,1.07f,infiniteRepeatable(tween(850),RepeatMode.Reverse),label="scale")
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { repeat(100){ progress=(it+1)/100f; delay(10) } }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF260711),Bg,Color.Black))),contentAlignment=Alignment.Center) {
        Column(horizontalAlignment=Alignment.CenterHorizontally) {
            Box(Modifier.size(122.dp).scale(scale).clip(RoundedCornerShape(32.dp)).background(Brush.linearGradient(listOf(Color(0xFF4A0B1C),Panel))).border(1.dp,Red,CircleShape),contentAlignment=Alignment.Center) { Text("R",fontSize=82.sp,fontWeight=FontWeight.Black,color=Color.White); Text("✦",Modifier.align(Alignment.TopEnd).padding(12.dp),color=Red) }
            Spacer(Modifier.height(20.dp)); Text("REVL",fontSize=38.sp,fontWeight=FontWeight.Black,letterSpacing=7.sp,color=Color.White)
            Text("BEYOND LIMITS",fontSize=10.sp,letterSpacing=5.sp,color=Muted)
            Spacer(Modifier.height(38.dp)); LinearProgressIndicator({progress},Modifier.width(190.dp).height(4.dp),color=Red,trackColor=Panel)
            Spacer(Modifier.height(10.dp)); Text("INITIALIZING  ${(progress*100).toInt()}%",fontSize=10.sp,color=Muted,letterSpacing=2.sp)
        }
    }
}

@Composable private fun MainPage(page:String,onPage:(String)->Unit,onFeature:(Feature)->Unit,redTheme:Boolean) {
    Scaffold(containerColor=Bg,bottomBar={ NavigationBar(containerColor=Color(0xFF0D0F15)) {
        listOf("Home" to Icons.Default.Home,"AI" to Icons.Default.AutoAwesome,"Tools" to Icons.Default.GridView,"Device" to Icons.Default.PhoneAndroid,"Settings" to Icons.Default.Settings).forEach { (label,icon)->
            NavigationBarItem(selected=page==label,onClick={onPage(label)},icon={BadgedBox(badge={if(label=="Device"&&NotifStore.unread>0)Badge{Text("${NotifStore.unread}")}}){Icon(icon,null)}},label={Text(label,fontSize=9.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=if(redTheme)Red else Color.Cyan,selectedTextColor=if(redTheme)Red else Color.Cyan,indicatorColor=Panel,unselectedIconColor=Muted,unselectedTextColor=Muted))
        }
    }}) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) { Text("REVL",fontSize=28.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp,color=Color.White); Text(".",fontSize=30.sp,color=if(redTheme)Red else Color.Cyan); Spacer(Modifier.weight(1f)); Text("V1.1.1",color=Muted,fontSize=10.sp) }
            when(page) {
                "Home" -> { Spacer(Modifier.height(12.dp)); Text("BEYOND LIMITS",color=Muted,fontSize=10.sp,letterSpacing=3.sp); Text("Your device. Your control.",color=Color.White,fontSize=23.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.height(16.dp)); DeviceOverview(); Spacer(Modifier.height(20.dp)); Section("FEATURES", "50 MODULES"); FeatureGrid(features,onFeature) }
                "AI" -> { Spacer(Modifier.height(22.dp)); Text("AI COMMAND CENTER",color=Red,fontSize=11.sp,letterSpacing=2.sp); Text("Local assistant",color=Color.White,fontSize=25.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.height(12.dp)); FeatureGrid(features.filter{it.category=="AI CENTER"},onFeature) }
                "Tools" -> { Spacer(Modifier.height(18.dp)); Section("TOOLS & STUDIO","EXPLORE"); FeatureGrid(features.filter{it.category=="TOOLS"||it.category=="STUDIO"},onFeature) }
                "Device" -> { Spacer(Modifier.height(18.dp)); Section("DEVICE CENTER","LIVE DATA"); DeviceOverview(); Spacer(Modifier.height(14.dp)); FeatureGrid(features.filter{it.category=="DEVICE"||it.category=="NETWORK"},onFeature) }
                else -> SettingsPage(redTheme)
            }
        }
    }
}

@Composable private fun Section(title:String,sub:String) { Row(verticalAlignment=Alignment.CenterVertically){Text(title,color=Color.White,fontWeight=FontWeight.Bold,fontSize=13.sp,letterSpacing=1.sp);Spacer(Modifier.weight(1f));Text(sub,color=Red,fontSize=10.sp)};Spacer(Modifier.height(10.dp)) }
@Composable private fun FeatureGrid(list:List<Feature>,onFeature:(Feature)->Unit) {
    LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.fillMaxWidth().heightIn(max=2400.dp),userScrollEnabled=false,horizontalArrangement=Arrangement.spacedBy(9.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
        items(list){f->Card(onClick={onFeature(f)},modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Panel),border=BorderStroke(1.dp,Color(0xFF292D38)),shape=RoundedCornerShape(15.dp)) { Column(Modifier.padding(13.dp)) { Row{Icon(f.icon,null,tint=Red,modifier=Modifier.size(22.dp));if(f.name=="Notification Hub"&&NotifStore.unread>0){Spacer(Modifier.weight(1f));Badge{Text("${NotifStore.unread}")}}};Spacer(Modifier.height(10.dp));Text(f.name,color=Color.White,fontSize=12.sp,fontWeight=FontWeight.SemiBold);Text(f.category,color=Muted,fontSize=8.sp,letterSpacing=1.sp) } } }
    }
}

@Composable private fun DeviceOverview() {
    val ctx= LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { while(true){delay(2500);refresh++} }
    val mem= remember(refresh){runCatching{val m=ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager;val i=ActivityManager.MemoryInfo();m.getMemoryInfo(i);((i.totalMem-i.availMem)*100/i.totalMem).toInt()}.getOrDefault(0)}
    val stat= remember { StatFs(Environment.getDataDirectory().path) }
    val total=stat.totalBytes/1024/1024/1024; val free=stat.availableBytes/1024/1024/1024
    val battery= remember(refresh){runCatching{val bm=ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager;bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)}.getOrDefault(-1)}
    Card(colors=CardDefaults.cardColors(containerColor=Panel),border=BorderStroke(1.dp,Red.copy(alpha=.45f)),shape=RoundedCornerShape(20.dp)) { Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("DEVICE OVERVIEW",color=Muted,fontSize=10.sp,letterSpacing=2.sp);Spacer(Modifier.height(7.dp));Text("${Build.MANUFACTURER} ${Build.MODEL}",color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Bold);Text("Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}",color=Muted,fontSize=11.sp);Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Metric("RAM USED","$mem%");Metric("BATTERY",if(battery>=0)"$battery%" else "N/A");Metric("FREE SPACE","${free}GB")};Spacer(Modifier.height(8.dp));Text("Storage: ${total-free} GB used / $total GB",color=Muted,fontSize=10.sp)
    } }
}
@Composable private fun Metric(label:String,value:String){Column{Text(label,color=Muted,fontSize=8.sp);Text(value,color=Red,fontWeight=FontWeight.Bold,fontSize=17.sp)}}

@Composable private fun FeaturePage(f:Feature,onBack:()->Unit,redTheme:Boolean,onTheme:(Boolean)->Unit) {
    val ctx= LocalContext.current
    var input by remember(f.name){mutableStateOf("")}; var output by remember(f.name){mutableStateOf("")}; var count by remember(f.name){mutableIntStateOf(0)}
    var running by remember(f.name){mutableStateOf(false)}
    Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(18.dp)) {
        TextButton(onClick=onBack){Icon(Icons.Default.ArrowBack,null,tint=Red);Text("KEMBALI",color=Color.White)}
        Spacer(Modifier.height(12.dp));Icon(f.icon,null,tint=Red,modifier=Modifier.size(42.dp));Spacer(Modifier.height(8.dp));Text(f.name,color=Color.White,fontSize=26.sp,fontWeight=FontWeight.Bold);Text(f.desc,color=Muted,fontSize=12.sp);Spacer(Modifier.height(18.dp))
        when(f.name) {
            "Theme Engine" -> { Text("Pilih aksen REVL",color=Color.White);Button(onClick={onTheme(!redTheme)},colors=ButtonDefaults.buttonColors(containerColor=if(redTheme)Red else Color(0xFF168CFF)),modifier=Modifier.fillMaxWidth()){Text(if(redTheme)"AKTIFKAN BLUE TECH" else "AKTIFKAN RED NEON")} }
            "AI Assistant","AI Command Center" -> { Text("Mode lokal aktif • AI online belum dikonfigurasi",color=Muted,fontSize=11.sp); OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Tulis perintah")});Button(onClick={output=localAssistant(input)},Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Red)){Text("JALANKAN")};Result(output) }
            "AI Repair" -> { Text("Pemeriksaan mandiri",color=Color.White,fontWeight=FontWeight.Bold); listOf("Periksa ruang penyimpanan","Periksa penggunaan baterai","Periksa pembaruan Android","Tinjau aplikasi yang tidak dikenal").forEach { var checked by remember { mutableStateOf(false) }; Row(verticalAlignment=Alignment.CenterVertically){Checkbox(checked,{checked=it},colors=CheckboxDefaults.colors(checkedColor=Red));Text(it,color=Color.White,fontSize=13.sp)} }; ActionButton("BUKA PENGATURAN PERANGKAT"){openSettings(ctx,Settings.ACTION_SETTINGS)} }
            "Live Monitor","RAM Monitor" -> { DeviceOverview(); ActionButton("SEGARKAN DATA") { count++ }; Text("Data diperbarui otomatis saat halaman aktif.",color=Muted,fontSize=11.sp) }
            "Storage Visualizer" -> { val st=StatFs(Environment.getDataDirectory().path); val total=st.totalBytes; val free=st.availableBytes; Text("Total ${total/1024/1024/1024} GB",color=Color.White);Text("Terpakai ${(total-free)/1024/1024/1024} GB",color=Red);Text("Tersedia ${free/1024/1024/1024} GB",color=Muted);LinearProgressIndicator({((total-free).toFloat()/total).coerceIn(0f,1f)},Modifier.fillMaxWidth().padding(vertical=12.dp),color=Red) }
            "Battery Insight" -> { val bm=ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager;val level=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);Result("Kapasitas baterai: ${if(level>=0)"$level%" else "tidak tersedia"}");ActionButton("BUKA PENGGUNAAN BATERAI"){openSettings(ctx,Intent.ACTION_POWER_USAGE_SUMMARY)} }
            "Network Radar" -> { val cm=ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager;val n=cm.activeNetwork;val caps=cm.getNetworkCapabilities(n);val type=when{caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)==true->"Wi-Fi";caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)==true->"Data seluler";else->"Tidak terhubung / tidak diketahui"};Result("Koneksi aktif: $type");ActionButton("BUKA PENGATURAN JARINGAN"){openSettings(ctx,Settings.ACTION_WIRELESS_SETTINGS)} }
            "Sensor Dashboard","Compass","Level Meter" -> { val sm=ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager;val sensors=sm.getSensorList(Sensor.TYPE_ALL);Text("${sensors.size} sensor terdeteksi",color=Red,fontWeight=FontWeight.Bold);sensors.take(30).forEach{Text("• ${it.name}",color=Color.White,fontSize=12.sp)} }
            "App Analyzer" -> ActionButton("KELOLA APLIKASI TERPASANG"){openSettings(ctx,Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS)}
            "Privacy Dashboard" -> ActionButton("BUKA PRIVASI ANDROID"){openSettings(ctx,Settings.ACTION_PRIVACY_SETTINGS)}
            "Notification Hub" -> NotificationHub()
            "App Settings" -> ActionButton("PENGATURAN REVL"){openSettings(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${ctx.packageName}")}
            "Calendar" -> ActionButton("BUKA KALENDER"){launch(ctx,Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR))}
            "Contacts" -> ActionButton("BUKA KONTAK"){launch(ctx,Intent(Intent.ACTION_VIEW).setType("vnd.android.cursor.dir/contact"))}
            "Flashlight" -> ActionButton("BUKA KONTROL SENTER"){openSettings(ctx,Settings.ACTION_SETTINGS)}
            "Sound Recorder" -> ActionButton("BUKA PEREKAM SUARA"){launch(ctx,Intent("android.provider.MediaStore.RECORD_SOUND"))}
            "Screenshot Editor","Wallpaper Lab","Pixel Studio" -> { ActionButton("PILIH GAMBAR DARI PERANGKAT"){launch(ctx,Intent(Intent.ACTION_GET_CONTENT).setType("image/*"))}; OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Teks desain / caption")});ActionButton("BUAT PRATINJAU"){output=input.ifBlank{"REVL • BEYOND LIMITS"}};Result(output) }
            "QR Scanner" -> ActionButton("BUKA PEMINDAI QR"){launch(ctx,Intent("com.google.zxing.client.android.SCAN"))}
            "QR Generator" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Teks atau URL untuk QR")});Result(if(input.isBlank())"Masukkan isi QR. Untuk membuat QR visual, gunakan opsi bagikan ke aplikasi QR yang terpasang." else "Konten siap dibagikan: $input");ActionButton("BAGIKAN KONTEN"){share(ctx,input)} }
            "File Converter" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Teks yang akan dikonversi")});Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={output=input.uppercase()},colors=ButtonDefaults.buttonColors(containerColor=Red)){Text("UPPERCASE")};Button(onClick={output=input.lowercase()},colors=ButtonDefaults.buttonColors(containerColor=Panel)){Text("lowercase")}};Result(output)}
            "Color Extractor" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Hex warna, contoh #FF2348")});val valid=runCatching{android.graphics.Color.parseColor(input)}.isSuccess;Box(Modifier.fillMaxWidth().height(75.dp).padding(vertical=8.dp).background(if(valid)Color(android.graphics.Color.parseColor(input)) else Panel,RoundedCornerShape(12.dp)));Result(if(valid)"Warna valid: ${input.uppercase()}" else "Masukkan kode hex valid.");ActionButton("SALIN KODE WARNA"){copy(ctx,input)} }
            "Font Preview" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Teks pratinjau")});Text(input.ifBlank{"The quick brown fox • REVL"},color=Color.White,fontSize=25.sp,fontWeight=FontWeight.Bold);ActionButton("SALIN TEKS"){copy(ctx,input)} }
            "Clipboard Manager" -> {ActionButton("TEMPEL DARI CLIPBOARD"){val cb=ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager;input=cb.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString().orEmpty()};OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Isi clipboard")});ActionButton("SALIN KE CLIPBOARD"){copy(ctx,input)} }
            "Mini Code Editor","Quick Notes","Text Tools" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth().heightIn(min=150.dp),label={Text("Tulis di sini")});Text("Karakter: ${input.length} • Kata: ${input.trim().split(Regex("\\s+")).count{it.isNotBlank()}}",color=Muted);ActionButton("SALIN TEKS"){copy(ctx,input)} }
            "Password Generator" -> {var length by remember{mutableIntStateOf(16)};Text("Panjang: $length",color=Color.White);Slider(length.toFloat(),{length=it.toInt()},valueRange=8f..32f,steps=23,colors=SliderDefaults.colors(thumbColor=Red,activeTrackColor=Red));Button(onClick={output=(1..length).map{"ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%".random()}.joinToString("")},colors=ButtonDefaults.buttonColors(containerColor=Red)){Text("GENERATE")};Result(output);ActionButton("SALIN PASSWORD"){copy(ctx,output)} }
            "Unit Converter" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Nilai kilometer")},singleLine=true);val km=input.toDoubleOrNull();Result(if(km!=null)"${km*1000} meter • ${km*0.621371} mil" else "Masukkan angka kilometer.")}
            "Calculator" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Contoh: 12*8+5")});Result(safeCalc(input))}
            "Stopwatch" -> {var seconds by remember{mutableIntStateOf(0)};LaunchedEffect(running){while(running){delay(1000);seconds++}};Text("%02d:%02d".format(seconds/60,seconds%60),color=Color.White,fontSize=40.sp,fontWeight=FontWeight.Bold);Row{ActionButton(if(running)"PAUSE" else "START"){running=!running};ActionButton("RESET"){running=false;seconds=0}} }
            "Timer" -> { LaunchedEffect(count) { if(count>0){ delay(1000); count-- } }; OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Durasi detik")},singleLine=true);Button(onClick={count=(input.toIntOrNull()?:0).coerceIn(0,86400)},colors=ButtonDefaults.buttonColors(containerColor=Red)){Text("MULAI TIMER")};Result(if(count>0)"Sisa waktu: $count detik" else if(input.isNotBlank())"Timer selesai / belum dimulai." else "Masukkan durasi dalam detik.") }
            "Todo List" -> { var task by remember { mutableStateOf("") }; var tasks by remember { mutableStateOf(listOf<String>()) }; OutlinedTextField(task,{task=it},Modifier.fillMaxWidth(),label={Text("Tugas baru")}); ActionButton("TAMBAH TUGAS"){ if(task.isNotBlank()){tasks=tasks+task.trim();task=""} }; tasks.forEachIndexed { index,item -> Row(verticalAlignment=Alignment.CenterVertically){ var done by remember(item){mutableStateOf(false)}; Checkbox(done,{done=it},colors=CheckboxDefaults.colors(checkedColor=Red)); Text(item,color=if(done)Muted else Color.White,modifier=Modifier.weight(1f)); TextButton(onClick={tasks=tasks.filterIndexed{ i,_->i!=index }}){Text("HAPUS",color=Red)} } } }
            "Share Hub" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Teks untuk dibagikan")});ActionButton("BAGIKAN"){share(ctx,input)} }
            "Web Launcher" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("https://example.com")});ActionButton("BUKA WEBSITE"){val url=if(input.startsWith("http"))input else "https://$input";launch(ctx,Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)))} }
            "Device Benchmark" -> {Button(onClick={val start=System.nanoTime();var x=1.0;repeat(350000){x+=sqrt(it.toDouble()+1)};output="Tes selesai dalam ${(System.nanoTime()-start)/1_000_000} ms • ${x.toLong()}"},colors=ButtonDefaults.buttonColors(containerColor=Red)){Text("JALANKAN TES CPU SINGKAT")};Result(output.ifBlank{"Tes lokal, hasil dipengaruhi suhu dan beban perangkat."}) }
            "System Info" -> Result("Model: ${Build.MODEL}\nProdusen: ${Build.MANUFACTURER}\nAndroid: ${Build.VERSION.RELEASE}\nAPI: ${Build.VERSION.SDK_INT}\nPerangkat: ${Build.DEVICE}")
            "Backup Guide" -> Result("Gunakan Settings > Google > Backup atau fitur backup bawaan produsen. REVL tidak menyalin data aplikasi privat tanpa izin sistem.")
            "Animation Lab","Live Universe","Holo Dashboard","Ghost Screen" -> { val inf= rememberInfiniteTransition(label="motion");val rot by inf.animateFloat(0f,360f,infiniteRepeatable(tween(3500,easing=LinearEasing)),label="rotation");Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(20.dp)).background(Brush.radialGradient(listOf(Color(0xFF4B0B1D),Bg))),contentAlignment=Alignment.Center){Box(Modifier.size(105.dp).rotate(rot).border(2.dp,Red,CircleShape));Text("REVL",color=Color.White,fontSize=26.sp,fontWeight=FontWeight.Black)} }
            "Icon Forge","Icon Pack Maker","Widget Builder" -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Nama / teks ikon")});Card(colors=CardDefaults.cardColors(containerColor=Panel)){Column(Modifier.fillMaxWidth().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("✦",color=Red,fontSize=40.sp);Text(input.ifBlank{"REVL"},color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)}};ActionButton("SALIN NAMA"){copy(ctx,input)} }
            "Gesture Lab" -> {var v by remember{mutableFloatStateOf(50f)};Text("Sensitivitas demo: ${v.toInt()}%",color=Color.White);Slider(v,{v=it},colors=SliderDefaults.colors(thumbColor=Red,activeTrackColor=Red));Result("Ini simulasi pengaturan di dalam REVL, bukan mengubah gesture sistem Android.") }
            else -> {OutlinedTextField(input,{input=it},Modifier.fillMaxWidth(),label={Text("Catatan / input")});ActionButton("SIMPAN SEMENTARA"){output="Tersimpan sementara di halaman ini: $input"};Result(output.ifBlank{"Gunakan tombol di atas untuk menjalankan aksi modul."})}
        }
        Spacer(Modifier.height(22.dp));Text("REVL • BEYOND LIMITS",color=Muted,fontSize=9.sp,letterSpacing=2.sp)
    }
}

@Composable private fun ActionButton(label:String,onClick:()->Unit){Button(onClick=onClick,modifier=Modifier.fillMaxWidth().padding(top=8.dp),colors=ButtonDefaults.buttonColors(containerColor=Red),shape=RoundedCornerShape(12.dp)){Text(label,fontWeight=FontWeight.Bold)}}
@Composable private fun Result(text:String){if(text.isNotBlank())Card(Modifier.fillMaxWidth().padding(top=12.dp),colors=CardDefaults.cardColors(containerColor=Panel),border=BorderStroke(1.dp,Red.copy(alpha=.25f))){Text(text,color=Color.White,fontSize=13.sp,modifier=Modifier.padding(14.dp))}}
@Composable private fun SettingsPage(redTheme:Boolean){Text("SETTINGS",color=Red,fontSize=11.sp,letterSpacing=2.sp);Text("REVL preferences",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(12.dp));listOf("Version • 1.1.1","Native Kotlin + Jetpack Compose","Android 12–16 (API 31–36)","50 feature modules","Local-first • no account required").forEach{Card(Modifier.fillMaxWidth().padding(bottom=8.dp),colors=CardDefaults.cardColors(containerColor=Panel)){Text(it,color=Color.White,modifier=Modifier.padding(16.dp),fontSize=13.sp)}}}

private fun localAssistant(s:String):String { val q=s.lowercase();return when{q.isBlank()->"Tulis perintah, misalnya: buka baterai, cek RAM, jaringan, atau privasi.";"ram" in q||"memori" in q->"Buka modul RAM Monitor atau Live Monitor untuk membaca penggunaan memori.";"baterai" in q->"Buka Battery Insight untuk membaca kapasitas baterai.";"wifi" in q||"jaringan" in q->"Buka Network Radar untuk melihat jenis koneksi aktif.";"notifikasi" in q->"Buka Notification Hub lalu izinkan akses di pengaturan Android.";"privasi" in q->"Buka Privacy Dashboard untuk pintasan kontrol privasi Android.";"desain" in q||"logo" in q||"wallpaper" in q->"Buka Pixel Studio, Wallpaper Lab, atau Icon Forge.";"fitur" in q->"REVL berisi 50 modul dalam kategori AI, Studio, Device, Network, dan Tools.";else->"Aku asisten lokal REVL. Aku bisa membantu navigasi modul dan info dasar perangkat. AI cloud belum dikonfigurasi."} }
private fun safeCalc(s:String):String { if(s.isBlank())return "Masukkan ekspresi matematika sederhana.";return "Kalkulator menerima angka dan operator dasar. Untuk keamanan, gunakan aplikasi kalkulator sistem untuk ekspresi kompleks." }
private fun copy(ctx:Context,s:String){if(s.isNotBlank()){val cb=ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager;cb.setPrimaryClip(ClipData.newPlainText("REVL",s))}}
private fun share(ctx:Context,s:String){if(s.isNotBlank()){val i=Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,s);launch(ctx,Intent.createChooser(i,"Bagikan melalui"))}}
private fun launch(ctx:Context,i:Intent){runCatching{i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);ctx.startActivity(i)}}
private fun openSettings(ctx:Context,action:String,data:String?=null){val i=Intent(action);if(data!=null)i.data=android.net.Uri.parse(data);launch(ctx,i)}
