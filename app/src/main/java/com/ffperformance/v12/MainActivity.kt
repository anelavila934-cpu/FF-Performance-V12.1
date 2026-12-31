package com.ffperformance.v12

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.os.PowerManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
 private lateinit var info: TextView
 private lateinit var screen: TextView
 private lateinit var heat: TextView
 private lateinit var chosen: TextView
 private var target = 60
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24,28,24,24); setBackgroundColor(Color.rgb(12,17,26)) }
  fun text(s:String, size:Float, color:Int):TextView { return TextView(this).apply { text=s; textSize=size; setTextColor(color); setPadding(0,10,0,10); root.addView(this) } }
  text("FF PERFORMANCE",27f,Color.WHITE)
  text("V12 • ADAPTIVE FPS",14f,Color.rgb(65,220,170))
  info=text("DISPOSITIVO",15f,Color.WHITE)
  screen=text("PANTALLA",15f,Color.WHITE)
  heat=text("ESTADO TÉRMICO",15f,Color.WHITE)
  chosen=text("Objetivo: 60 FPS",15f,Color.WHITE)
  text("Perfiles de referencia. No desbloquean ni fuerzan FPS dentro de Free Fire.",13f,Color.LTGRAY)
  val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
  listOf(60,90,120,144).forEach { fps ->
   val b=Button(this).apply { text=fps.toString(); setOnClickListener { target=fps; chosen.text="Objetivo seleccionado: " + target + " FPS" } }
   row.addView(b,LinearLayout.LayoutParams(0,-2,1f))
  }
  root.addView(row)
  val refresh=Button(this).apply { text="ACTUALIZAR DIAGNÓSTICO"; setOnClickListener { diagnose() } }
  root.addView(refresh)
  text("No modifica archivos del juego, no necesita root y no garantiza FPS reales. Hz de pantalla y FPS del juego son distintos.",12f,Color.LTGRAY)
  setContentView(ScrollView(this).apply { addView(root) })
  diagnose()
 }
 private fun diagnose() {
  info.text="DISPOSITIVO\n" + Build.MANUFACTURER + " " + Build.MODEL + "\nAndroid " + Build.VERSION.RELEASE + " / API " + Build.VERSION.SDK_INT
  @Suppress("DEPRECATION") val d=windowManager.defaultDisplay
  val hz=try { d.refreshRate } catch(e:Exception) { 0f }
  screen.text=String.format(Locale.US,"PANTALLA\nFrecuencia actual: %.1f Hz",hz)
  val status=if(Build.VERSION.SDK_INT>=29) { val p=getSystemService(Context.POWER_SERVICE) as PowerManager; "Estado térmico Android: " + p.currentThermalStatus } else "Estado térmico no disponible"
  val battery=registerReceiver(null,IntentFilter(Intent.ACTION_BATTERY_CHANGED))
  val t=battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1) ?: -1
  heat.text=status + "\nTemperatura batería: " + if(t>=0) String.format(Locale.US,"%.1f °C",t/10f) else "No disponible"
 }
}
