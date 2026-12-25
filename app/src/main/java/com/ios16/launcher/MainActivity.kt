package com.ios16.launcher
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.MotionEvent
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
    var downX=0f; var downY=0f
    lateinit var cc: LinearLayout
    lateinit var notif: LinearLayout
    lateinit var lock: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        cc = findViewById(R.id.controlCenter)
        notif = findViewById(R.id.notifShade)
        lock = findViewById(R.id.lockScreen)
        val fmt = SimpleDateFormat("h:mm", Locale.getDefault())
        findViewById<TextView>(R.id.clockTop)?.text = fmt.format(Date())
        findViewById<TextView>(R.id.lockClock)?.text = fmt.format(Date())

        val root = findViewById<View>(R.id.root)
        root.setOnTouchListener { _, event ->
            when(event.action){
                MotionEvent.ACTION_DOWN -> { downX = event.x; downY = event.y }
                MotionEvent.ACTION_UP -> {
                    val dx = event.x - downX; val dy = event.y - downY
                    val screenW = resources.displayMetrics.widthPixels
                    if(dy > 250 && Math.abs(dy) > Math.abs(dx) && downY < 200){
                        if(downX > screenW / 2) cc.visibility = View.VISIBLE else notif.visibility = View.VISIBLE
                    }
                    if(dy < -250 && lock.visibility == View.VISIBLE && downY > 600){
                        lock.visibility = View.GONE
                        Toast.makeText(this,"Unlocked",Toast.LENGTH_SHORT).show()
                    }
                }
            }
            false
        }

        findViewById<Button>(R.id.btnUnlock)?.setOnClickListener { lock.visibility = View.GONE }
        findViewById<Button>(R.id.btnClose)?.setOnClickListener { cc.visibility = View.GONE }
        findViewById<Button>(R.id.btnCloseNotif)?.setOnClickListener { notif.visibility = View.GONE }
        fun refresh(){
            findViewById<TextView>(R.id.ccWifi)?.setBackgroundResource(if(wifiOn) R.drawable.circle_on else R.drawable.circle_off)
            findViewById<TextView>(R.id.ccBt)?.setBackgroundResource(if(btOn) R.drawable.circle_on else R.drawable.circle_off)
            findViewById<TextView>(R.id.ccAirplane)?.setBackgroundResource(if(airplaneOn) R.drawable.circle_on else R.drawable.circle_off)
            findViewById<TextView>(R.id.ccData)?.setBackgroundResource(if(dndOn) R.drawable.circle_on else R.drawable.circle_off)
        }
        findViewById<TextView>(R.id.ccWifi)?.setOnClickListener { wifiOn=!wifiOn; refresh() }
        findViewById<TextView>(R.id.ccBt)?.setOnClickListener { btOn=!btOn; refresh() }
        findViewById<TextView>(R.id.ccAirplane)?.setOnClickListener { airplaneOn=!airplaneOn; refresh() }
        findViewById<TextView>(R.id.ccData)?.setOnClickListener { dndOn=!dndOn; refresh() }
        findViewById<TextView>(R.id.ccPlay)?.setOnClickListener { Toast.makeText(this,"Music Play/Pause",Toast.LENGTH_SHORT).show() }
        findViewById<SeekBar>(R.id.brightnessBar)?.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(s:SeekBar?,p:Int,f:Boolean){ val lp = window.attributes; lp.screenBrightness = p/100f; window.attributes = lp }
            override fun onStartTrackingTouch(s:SeekBar?){} override fun onStopTrackingTouch(s:SeekBar?){}
        })
        findViewById<TextView>(R.id.btnFlash)?.setOnClickListener { Toast.makeText(this,"Flashlight",Toast.LENGTH_SHORT).show() }
        findViewById<TextView>(R.id.btnCalc)?.setOnClickListener { openApp("com.google.android.calculator") }
        findViewById<TextView>(R.id.btnCam)?.setOnClickListener { openApp("com.google.android.GoogleCamera") }
        findViewById<TextView>(R.id.btnTimer)?.setOnClickListener { Toast.makeText(this,"Timer",Toast.LENGTH_SHORT).show() }
        findViewById<TextView>(R.id.dockPhone)?.setOnClickListener { openApp("com.google.android.dialer") }
        findViewById<TextView>(R.id.dockSafari)?.setOnClickListener { openApp("com.android.chrome") }
        findViewById<TextView>(R.id.dockMsg)?.setOnClickListener { openApp("com.google.android.apps.messaging") }
        findViewById<TextView>(R.id.dockMusic)?.setOnClickListener { openApp("com.google.android.apps.youtube.music") }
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
    }
    fun openApp(pkg:String){
        try {
            if(pkg.startsWith("android.settings")){ startActivity(Intent(pkg)); return }
            val i = packageManager.getLaunchIntentForPackage(pkg)
            if(i!=null) startActivity(i) else Toast.makeText(this,"App not installed",Toast.LENGTH_SHORT).show()
        } catch(e:Exception){ Toast.makeText(this,"Cannot open",Toast.LENGTH_SHORT).show() }
    }
    override fun onBackPressed(){
        if(cc.visibility==View.VISIBLE) cc.visibility=View.GONE
        else if(notif.visibility==View.VISIBLE) notif.visibility=View.GONE
        else super.onBackPressed()
    }
}
