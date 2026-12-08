package nl.galaxy.a56.optimizer

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.File
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private val bg = 0xFF0B1020.toInt()
    private val panel = 0xFF151E32.toInt()
    private val panel2 = 0xFF1D2942.toInt()
    private val accent = 0xFF55A7FF.toInt()
    private val green = 0xFF55D6A0.toInt()
    private val white = 0xFFF3F6FC.toInt()
    private val muted = 0xFFA8B4C8.toInt()
    private lateinit var content: LinearLayout
    private lateinit var headerStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        showHome()
    }

    private fun base(title: String, subtitle: String) {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg); isFillViewport = true }
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(28))
        }
        val brand = TextView(this).apply {
            text = "A56  /  ULTIMATE OPTIMIZER"
            textSize = 11f; letterSpacing = .16f; setTextColor(accent)
        }
        outer.addView(brand)
        outer.addView(TextView(this).apply {
            text = title; textSize = 27f; setTextColor(white); setPadding(0, dp(10), 0, dp(4))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        outer.addView(TextView(this).apply { text = subtitle; textSize = 13f; setTextColor(muted) })
        outer.addView(space(18))
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        outer.addView(content)
        scroll.addView(outer)
        setContentView(scroll)
    }

    private fun showHome() {
        base("Galaxy A56", "Energie, prestaties en systeembeheer")
        val battery = getSystemService(BATTERY_SERVICE) as BatteryManager
        val pct = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0,100)
        val bm = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val temp = (bm?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1) / 10f
        val status = if (bm?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0) "Aan het opladen" else "Op batterij"
        card {
            label("BATTERIJSTATUS", accent)
            row {
                TextView(this@MainActivity).apply {
                    text = "$pct%"
                    textSize = 42f; setTextColor(white)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
                spacer()
                TextView(this@MainActivity).apply {
                    text = "$status\n${if (temp >= 0) "Accutemperatuur: ${temp}°C" else "Temperatuur niet beschikbaar"}"
                    textSize = 12f; setTextColor(muted); gravity = Gravity.END or Gravity.CENTER_VERTICAL
                }
            }
            ProgressBar(this@MainActivity, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 100; progress = pct
                progressTintList = android.content.res.ColorStateList.valueOf(green)
                progressBackgroundTintList = android.content.res.ColorStateList.valueOf(panel2)
            }.also { content.addView(it, LinearLayout.LayoutParams(-1, dp(8))) }
        }
        card {
            label("SNELLE ACTIES", accent)
            action("Energiebesparing", "Open Samsung batterij- en energiemenu", "battery") { openBatterySettings() }
            action("App-energiebeheer", "Bekijk apps en beperk achtergrondgebruik", "apps") { openAppBatterySettings() }
            action("Opslag analyseren", "Bekijk vrije en gebruikte opslag", "storage") { showStorage() }
            action("Geheugeninformatie", "Bekijk RAM-gebruik en systeeminformatie", "memory") { showMemory() }
        }
        section("BEHEERONDERDELEN")
        menu("Accu & energie", "Accuduur, batterijbescherming en apps", "battery") { showBattery() }
        menu("Snelheid & prestaties", "Animaties, scherm en prestatie-instellingen", "speed") { showPerformance() }
        menu("Apps & achtergrond", "App-informatie en batterijgebruik", "apps") { showApps() }
        menu("Netwerk & verbindingen", "Wifi, mobiel netwerk, Bluetooth en locatie", "network") { showNetwork() }
        menu("Opslag & geheugen", "Opslagruimte en RAM-informatie", "storage") { showStorage() }
        menu("Automatisering & profielen", "Praktische profielen en routines", "profiles") { showProfiles() }
        menu("Over deze app", "Mogelijkheden en Android-beperkingen", "about") { showAbout() }
        content.addView(TextView(this).apply {
            text = "Model: SM-A566B/DS  •  Werkt zonder root\nSommige functies openen de officiële systeeminstellingen."
            textSize = 11f; setTextColor(muted); setPadding(4, dp(18), 4, 0)
        })
    }

    private fun showBattery() {
        base("Accu & energie", "Beheer de belangrijkste batterijfuncties")
        card {
            label("SAMSUNG EN ANDROID", accent)
            action("Batterij- en energiebesparing", "Energiebesparing, batterijbescherming en gebruik", "open") { openBatterySettings() }
            action("Achtergrondgebruik beperken", "Bekijk slaapstand- en diepe-slaapstand-apps", "open") { openBackgroundSettings() }
            action("Batterijgebruik per app", "Zoek apps die veel energie verbruiken", "open") { openAppBatterySettings() }
            action("Optimalisatie batterijgebruik", "Bekijk optimalisatie-instellingen", "open") { openBatteryOptimization() }
        }
        section("HANDIGE AANBEVELINGEN")
        info("Schakel energiebesparing in wanneer je de telefoon langer wilt gebruiken. Dit kan achtergrondgegevens, synchronisatie en prestaties beperken.")
        info("Gebruik slaapstand voor apps die je zelden nodig hebt. Zet belangrijke chat-, navigatie- en beveiligingsapps niet onbedoeld in diepe slaap.")
        info("Batterijbescherming en laadlimieten verschillen per One UI-versie. Pas deze aan in het Samsung-batterijmenu.")
    }

    private fun showPerformance() {
        base("Snelheid & prestaties", "Verbeter de bediening zonder root of riskante tweaks")
        card {
            label("SCHERM EN ANIMATIES", accent)
            action("Verversingssnelheid", "Open scherminstellingen voor Bewegingsvloeiendheid", "display") { openDisplaySettings() }
            action("Schermhelderheid", "Pas helderheid en adaptieve helderheid aan", "display") { openDisplaySettings() }
            action("Schermtime-out", "Stel in hoe snel het scherm uitgaat", "timeout") { editTimeout() }
            action("Animaties", "Open ontwikkelaarsopties indien beschikbaar", "developer") { openDeveloperSettings() }
        }
        card {
            label("SYSTEEMONDERHOUD", accent)
            action("Apparaatonderhoud", "Samsung-optimalisatie voor batterij, opslag en geheugen", "care") { openDeviceCare() }
            action("Geheugen vrijmaken", "Open geheugenbeheer van Samsung/Android", "memory") { openMemorySettings() }
            action("Opslag beheren", "Bekijk grote bestanden en ongebruikte apps", "storage") { openStorageSettings() }
        }
        info("De app verandert geen CPU-klok, GPU-limieten, thermische beveiliging of verborgen Samsung-prestatieparameters. Android staat dit zonder root of systeemrechten niet toe.")
    }

    private fun showApps() {
        base("Apps & achtergrond", "Beheer energieverbruik en apprechten")
        card {
            action("Alle geïnstalleerde apps", "Open Android-appbeheer", "apps") { openAppSettings() }
            action("Speciale app-toegang", "Bekijk speciale machtigingen", "apps") { openSpecialAccess() }
            action("Gebruikstoegang", "Bekijk apps met toegang tot gebruiksgegevens", "usage") { openUsageSettings() }
            action("Batterijgebruik", "Bekijk verbruik per app", "battery") { openAppBatterySettings() }
        }
        info("Per-app beperkingen zijn afhankelijk van de app en One UI-versie. Controleer meldingen en synchronisatie nadat je achtergrondgebruik beperkt.")
    }

    private fun showNetwork() {
        base("Netwerk & verbindingen", "Open de systeemschermen voor radio's en verbindingen")
        card {
            action("Wifi", "Wifi-netwerken en verbindingen beheren", "wifi") { openAction(Settings.Panel.ACTION_WIFI) }
            action("Internet / mobiel netwerk", "Mobiele data, 5G en netwerkvoorkeuren", "network") { openNetworkSettings() }
            action("Bluetooth", "Bluetooth-apparaten beheren", "bluetooth") { openAction(Settings.ACTION_BLUETOOTH_SETTINGS) }
            action("Locatie", "Locatietoegang en locatiegebruik beheren", "location") { openAction(Settings.ACTION_LOCATION_SOURCE_SETTINGS) }
            action("Verbindingspaneel", "Snelle instellingen openen", "panel") { openAction(Settings.Panel.ACTION_INTERNET_CONNECTIVITY) }
        }
        info("Android laat een gewone app wifi, mobiele data, Bluetooth en GPS niet stilzwijgend in- of uitschakelen. Je kunt dit veilig aanpassen in de systeemschermen.")
    }

    private fun showStorage() {
        base("Opslag & geheugen", "Live informatie van Android")
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes
        val free = stat.availableBytes
        val used = (total - free).coerceAtLeast(0)
        card {
            label("INTERNE OPSLAG", accent)
            TextView(this@MainActivity).apply {
                text = "${formatBytes(used)} gebruikt"
                textSize = 24f; setTextColor(white); typeface = android.graphics.Typeface.DEFAULT_BOLD
            }.also { content.addView(it) }
            TextView(this@MainActivity).apply {
                text = "${formatBytes(free)} beschikbaar van ${formatBytes(total)}"
                textSize = 12f; setTextColor(muted)
            }.also { content.addView(it) }
            ProgressBar(this@MainActivity, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 100; progress = if (total > 0) ((used * 100) / total).toInt() else 0
                progressTintList = android.content.res.ColorStateList.valueOf(accent)
            }.also { content.addView(it, LinearLayout.LayoutParams(-1, dp(8))) }
            action("Opslaginstellingen openen", "Apps, bestanden en opslagruimte beheren", "open") { openStorageSettings() }
        }
        showMemoryCard()
    }

    private fun showMemory() {
        base("Geheugeninformatie", "RAM-gegevens van het Android-systeem")
        showMemoryCard()
        actionStandalone("Geheugenbeheer openen", "Bekijk actieve apps en geheugenbeheer") { openMemorySettings() }
    }

    private fun showMemoryCard() {
        val am = getSystemService(ACTIVITY_SERVICE) as android.app.ActivityManager
        val mi = android.app.ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        card {
            label("RAM", accent)
            TextView(this@MainActivity).apply {
                text = "${formatBytes(mi.availMem)} beschikbaar"
                textSize = 24f; setTextColor(white); typeface = android.graphics.Typeface.DEFAULT_BOLD
            }.also { content.addView(it) }
            TextView(this@MainActivity).apply {
                text = "Totaal ${formatBytes(mi.totalMem)}  •  ${if (mi.lowMemory) "Weinig geheugen beschikbaar" else "Geen lage-geheugenwaarschuwing"}"
                textSize = 12f; setTextColor(muted)
            }.also { content.addView(it) }
        }
        info("Android beheert RAM automatisch. Het voortdurend geforceerd afsluiten van apps kan juist meer batterij kosten en apps trager maken.")
    }

    private fun showProfiles() {
        base("Profielen & routines", "Kies een werkwijze en pas de instellingen zelf toe")
        card {
            action("Maximale accuduur", "Open batterijbesparing en scherminstellingen", "battery") {
                AlertDialog.Builder(this@MainActivity).setTitle("Maximale accuduur")
                    .setMessage("Aanbevolen: schakel Energiebesparing in, verlaag helderheid, kies 60 Hz indien beschikbaar, verkort schermtime-out en beperk onnodige achtergrondactiviteit.")
                    .setPositiveButton("Batterij-instellingen") { _, _ -> openBatterySettings() }
                    .setNegativeButton("Sluiten", null).show()
            }
            action("Gebalanceerd", "Normale Samsung-instellingen behouden", "balance") {
                openDeviceCare()
            }
            action("Vlotte bediening", "Open scherm- en apparaatonderhoud", "speed") { openDisplaySettings() }
            action("Nacht / rust", "Open Android-instellingen voor Niet storen", "night") {
            openAction(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS, Settings.ACTION_SETTINGS)
}
        }
        info("Profielen wijzigen niet automatisch meerdere afgeschermde systeeminstellingen. Je krijgt per profiel een veilige route naar de juiste instellingen.")
    }

    private fun showAbout() {
        base("Over deze app", "Galaxy A56 Ultimate Optimizer • versie 1.0.0")
        info("Doelapparaat: Samsung Galaxy A56 5G (SM-A566B/DS). Ontworpen voor gebruik zonder root.")
        info("Privacy: deze app heeft geen internettoestemming en verstuurt geen gegevens. De app leest alleen lokale batterij-, opslag- en RAM-status voor het dashboard.")
        info("Android-beperkingen: een gewone app mag niet alle systeemschakelaars aanpassen. Voor beveiligde instellingen, CPU/GPU-tuning, 5G-radio, GPS, wifi en geforceerd app-beheer zijn systeemrechten of gebruikersinteractie nodig.")
        info("De app vraagt alleen speciale toegang wanneer je zelf een functie opent. Schermtime-out aanpassen vereist toestemming 'Systeeminstellingen wijzigen'.")
        actionStandalone("Android-versie en build", "Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT} • ${Build.MANUFACTURER} ${Build.MODEL}") {}
    }

    private fun editTimeout() {
        val options = arrayOf("15 seconden", "30 seconden", "1 minuut", "2 minuten", "5 minuten", "10 minuten")
        val values = arrayOf(15000, 30000, 60000, 120000, 300000, 600000)
        AlertDialog.Builder(this).setTitle("Schermtime-out")
            .setItems(options) { _, which ->
                if (!Settings.System.canWrite(this)) {
                    val i = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName"))
                    startActivity(i)
                    Toast.makeText(this, "Geef toestemming en probeer daarna opnieuw.", Toast.LENGTH_LONG).show()
                } else {
                    Settings.System.putInt(contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, values[which])
                    Toast.makeText(this, "Schermtime-out aangepast.", Toast.LENGTH_SHORT).show()
                }
            }.setNegativeButton("Annuleren", null).show()
    }

private fun openBatterySettings() =
    openAction(Settings.ACTION_BATTERY_SAVER_SETTINGS, Settings.ACTION_SETTINGS)
    private fun openAppBatterySettings() =
    openAction(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, Settings.ACTION_SETTINGS)
    private fun openBatteryOptimization() = openAction(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, Settings.ACTION_BATTERY_SAVER_SETTINGS)
    private fun openBackgroundSettings() = openAction(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, Settings.ACTION_APPLICATION_SETTINGS)
    private fun openDisplaySettings() = openAction(Settings.ACTION_DISPLAY_SETTINGS)
    private fun openDeveloperSettings() = openAction(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, Settings.ACTION_SETTINGS)
    private fun openDeviceCare() = openAction(Settings.ACTION_SETTINGS)
    private fun openMemorySettings() = openAction(Settings.ACTION_APPLICATION_SETTINGS, Settings.ACTION_SETTINGS)
    private fun openStorageSettings() = openAction(Settings.ACTION_INTERNAL_STORAGE_SETTINGS, Settings.ACTION_SETTINGS)
    private fun openAppSettings() = openAction(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
    private fun openSpecialAccess() = openAction(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Settings.ACTION_SETTINGS)
    private fun openUsageSettings() = openAction(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    private fun openNetworkSettings() = openAction(Settings.ACTION_NETWORK_OPERATOR_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS)

    private fun openAction(vararg actions: String) {
        for (action in actions) {
            try {
                startActivity(Intent(action))
                return
            } catch (_: Exception) {}
        }
        Toast.makeText(this, "Deze instelling is niet beschikbaar op deze Android-versie.", Toast.LENGTH_LONG).show()
    }

    private fun card(block: LinearLayout.() -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(panel, 18)
        }
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(13) })
        box.block()
    }

    private fun section(title: String) {
        content.addView(TextView(this).apply {
            text = title; textSize = 11f; letterSpacing = .12f; setTextColor(accent)
            setPadding(3, dp(8), 3, dp(8))
        })
    }

    private fun menu(title: String, desc: String, icon: String, click: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(15), dp(14), dp(15), dp(14))
            background = rounded(panel, 15); isClickable = true; isFocusable = true
            setOnClickListener { click() }
        }
        box.addView(TextView(this).apply { text = title; textSize = 16f; setTextColor(white); typeface = android.graphics.Typeface.DEFAULT_BOLD })
        box.addView(TextView(this).apply { text = desc; textSize = 12f; setTextColor(muted); setPadding(0, dp(4), 0, 0) })
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
    }

    
private fun LinearLayout.action(
    title: String,
    desc: String,
    icon: String,
    click: () -> Unit
) {
    val item = LinearLayout(this@MainActivity).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(10), 0, dp(10))
        isClickable = true
        isFocusable = true
        setOnClickListener { click() }
    }

    item.addView(TextView(this@MainActivity).apply {
        text = "›  $title"
        textSize = 15f
        setTextColor(white)
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    })

    item.addView(TextView(this@MainActivity).apply {
        text = desc
        textSize = 12f
        setTextColor(muted)
        setPadding(dp(20), dp(3), 0, 0)
    })

    addView(item)
}


    private fun actionStandalone(title: String, desc: String, click: () -> Unit) {
        card { action(title, desc, "open", click) }
    }

    private fun info(text: String) {
        val t = TextView(this).apply {
            this.text = text; textSize = 13f; setTextColor(muted)
            setPadding(dp(14), dp(13), dp(14), dp(13)); background = rounded(panel, 14)
        }
        content.addView(t, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    private fun LinearLayout.label(text: String, color: Int) {
        addView(TextView(this@MainActivity).apply {
            this.text = text; textSize = 10f; letterSpacing = .12f; setTextColor(color)
            setPadding(0, 0, 0, dp(8))
        })
    }

    private fun LinearLayout.row(block: LinearLayout.() -> Unit) {
    val r = LinearLayout(this@MainActivity).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    addView(r)
    r.block()
}
    private fun LinearLayout.spacer() { addView(Space(this@MainActivity), LinearLayout.LayoutParams(0, 1, 1f)) }
    private fun space(h: Int) = Space(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()
    private fun rounded(color: Int, radius: Int) = android.graphics.drawable.GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun formatBytes(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1) String.format("%.1f GB", gb) else String.format("%.0f MB", bytes / (1024.0 * 1024.0))
    }
}
