package com.ios16.launcher
import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.*
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_main)
            val controlCenter = findViewById<LinearLayout>(R.id.controlCenter)
            val lockScreen = findViewById<LinearLayout>(R.id.lockScreen)
            val notifShade = findViewById<LinearLayout>(R.id.notifShade)
            findViewById<Button>(R.id.btnCC)?.setOnClickListener { controlCenter.visibility = View.VISIBLE }
            findViewById<Button>(R.id.btnClose)?.setOnClickListener { controlCenter.visibility = View.GONE }
            findViewById<Button>(R.id.btnUnlock)?.setOnClickListener { lockScreen.visibility = View.GONE }
            findViewById<Button>(R.id.btnCloseNotif)?.setOnClickListener { notifShade.visibility = View.GONE }
            val grid = findViewById<GridView>(R.id.appGrid)
            val apps = arrayOf("Phone","Safari","Messages","Music","Camera","Photos","Settings","Clock","Maps","Weather","Notes","Calculator")
            grid.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, apps)
        } catch (e: Exception) {
            val tv = TextView(this)
            tv.text = "Error: " + e.toString()
            tv.setTextColor(android.graphics.Color.WHITE)
            setContentView(tv)
        }
    }
}
