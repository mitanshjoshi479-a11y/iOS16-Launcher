package com.ios16.launcher
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    data class App(val name:String, val emoji:String, val color:String, val pkg:String)
    val apps = listOf(
        App("Phone","📞","#34C759","com.google.android.dialer"),
        App("Safari","🧭","#FFFFFF","com.android.chrome"),
        App("Messages","💬","#34C759","com.google.android.apps.messaging"),
        App("Music","🎵","#FA2D48","com.google.android.apps.youtube.music"),
        App("Camera","📷","#8E8E93","com.google.android.GoogleCamera"),
        App("Photos","🌸","#FFFFFF","com.google.android.apps.photos"),
        App("Settings","⚙️","#8E8E93",Settings.ACTION_SETTINGS),
        App("Clock","🕐","#000000","com.google.android.deskclock"),
        App("Maps","🗺️","#FFFFFF","com.google.android.apps.maps"),
        App("Weather","☀️","#007AFF","com.google.android.apps.weather"),
        App("Notes","📝","#FFFFFF","com.google.android.keep"),
        App("Calculator","🧮","#FF9F0A","com.google.android.calculator"),
        App("App Store","🅰️","#007AFF","com.android.vending"),
        App("Wallet","💳","#000000","com.google.android.apps.walletnfcrel"),
        App("Health","❤️","#FFFFFF","com.google.android.apps.healthdata"),
        App("Files","📁","#007AFF","com.google.android.apps.nbu.files")
    )
    var wifiOn=true; var btOn=true; var airplaneOn=false; var dndOn=false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val cc = findViewById<LinearLayout>(R.id.controlCenter)
        val lock = findViewById<LinearLayout>(R.id.lockScreen)
        val notif = findViewById<LinearLayout>(R.id.notifShade)

        // Clock
        val fmt = SimpleDateFormat("h:mm", Locale.getDefault())
        findViewById<TextView>(R.id.clockTop)?.text = fmt.format(Date())
        findViewById<TextView>(R.id.lockClock)?.text = fmt.format(Date())

        // Lock / CC / Notif buttons
        findViewById<Button>(R.id.btnUnlock)?.setOnClickListener { lock.visibility = View.GONE; Toast.makeText(this,"Unlocked 🔓",Toast.LENGTH_SHORT).show() }
        findViewById<Button>(R.id.btnCC)?.setOnClickListener { cc.visibility = View.VISIBLE }
        findViewById<Button>(R.id.btnClose)?.setOnClickListener { cc.visibility = View.GONE }
        findViewById<Button>(R.id.btnNotif)?.setOnClickListener { notif.visibility = View.VISIBLE }
        findViewById<Button>(R.id.btnCloseNotif)?.setOnClickListener { notif.visibility = View.GONE }
        findViewById<Button>(R.id.btnClearNotif)?.setOnClickListener { Toast.makeText(this,"Notifications Cleared",Toast.LENGTH_SHORT).show() }
        findViewById<TextView>(R.id.searchBar)?.setOnClickListener { Toast.makeText(this,"Search - Type app name",Toast.LENGTH_SHORT).show() }

        // Control Center toggles
        fun updateToggles(){
            findViewById<Button>(R.id.tglWifi)?.text = if(wifiOn) "📶 WiFi\nON" else "📶 WiFi\nOFF"
            findViewById<Button>(R.id.tglBt)?.text = if(btOn) "🔵 Bluetooth\nON" else "🔵 Bluetooth\nOFF"
            findViewById<Button>(R.id.tglAirplane)?.text = if(airplaneOn) "✈️ Airplane\nON" else "✈️ Airplane\nOFF"
            findViewById<Button>(R.id.tglDnd)?.text = if(dndOn) "🌙 DND\nON" else "🌙 DND\nOFF"
        }
        findViewById<Button>(R.id.tglWifi)?.setOnClickListener { wifiOn=!wifiOn; updateToggles() }
        findViewById<Button>(R.id.tglBt)?.setOnClickListener { btOn=!btOn; updateToggles() }
        findViewById<Button>(R.id.tglAirplane)?.setOnClickListener { airplaneOn=!airplaneOn; updateToggles() }
        findViewById<Button>(R.id.tglDnd)?.setOnClickListener { dndOn=!dndOn; updateToggles() }
        findViewById<SeekBar>(R.id.brightnessBar)?.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(s:SeekBar?,p:Int,f:Boolean){ val lp = window.attributes; lp.screenBrightness = p/100f; window.attributes = lp }
            override fun onStartTrackingTouch(s:SeekBar?){} override fun onStopTrackingTouch(s:SeekBar?){}
        })
        findViewById<Button>(R.id.btnFlash)?.setOnClickListener { Toast.makeText(this,"Flashlight Toggled 🔦",Toast.LENGTH_SHORT).show() }
        findViewById<Button>(R.id.btnCalc)?.setOnClickListener { openApp("com.google.android.calculator") }
        findViewById<Button>(R.id.btnCam)?.setOnClickListener { openApp("com.google.android.GoogleCamera") }

        // Dock
        findViewById<TextView>(R.id.dockPhone)?.setOnClickListener { openApp("com.google.android.dialer") }
        findViewById<TextView>(R.id.dockSafari)?.setOnClickListener { openApp("com.android.chrome") }
        findViewById<TextView>(R.id.dockMsg)?.setOnClickListener { openApp("com.google.android.apps.messaging") }
        findViewById<TextView>(R.id.dockMusic)?.setOnClickListener { openApp("com.google.android.apps.youtube.music") }

        // Grid
        val grid = findViewById<GridView>(R.id.appGrid)
        grid.adapter = object : BaseAdapter() {
            override fun getCount() = apps.size
            override fun getItem(p:Int) = apps[p]
            override fun getItemId(p:Int) = p.toLong()
            override fun getView(p:Int, v:View?, parent:ViewGroup): View {
                val view = layoutInflater.inflate(R.layout.item_app, parent, false)
                val icon = view.findViewById<TextView>(R.id.iconView)
                val name = view.findViewById<TextView>(R.id.nameView)
                icon.text = apps[p].emoji; name.text = apps[p].name
                icon.setBackgroundColor(android.graphics.Color.parseColor(apps[p].color))
                return view
            }
        }
        grid.setOnItemClickListener { _,_,pos,_ -> openApp(apps[pos].pkg) }
        grid.setOnItemLongClickListener { _,_,pos,_ -> Toast.makeText(this, apps[pos].name+" - Jiggle Mode (iOS Style)", Toast.LENGTH_SHORT).show(); true }
    }
    fun openApp(pkg:String){
        try {
            if(pkg.startsWith("android.settings")){ startActivity(Intent(pkg)); return }
            val i = packageManager.getLaunchIntentForPackage(pkg)
            if(i!=null) startActivity(i) else Toast.makeText(this,"App not installed, opening Play Store",Toast.LENGTH_SHORT).show()
        } catch(e:Exception){ Toast.makeText(this,"Cannot open: $pkg",Toast.LENGTH_SHORT).show() }
    }
    override fun onBackPressed(){ 
        findViewById<LinearLayout>(R.id.controlCenter)?.visibility = View.GONE
        findViewById<LinearLayout>(R.id.notifShade)?.visibility = View.GONE
    }
}
