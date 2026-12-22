package com.sensipro.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class MainActivity : AppCompatActivity() {

    private var mInterstitialAd: InterstitialAd? = null
    private var mRewardedAd: RewardedAd? = null
    private var copyCounter = 0
    private var crosshairView: TextView? = null

    // REEMPLAZA ESTOS 3 IDs POR TUS UNIDADES REALES DE ADMOB CUANDO PUBLIQUES
    private val BANNER_ID = "ca-app-pub-2904109700977128/3639093453"
    private val INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    private val REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val spinnerGame = findViewById<Spinner>(R.id.spinnerGame)
        val spinnerDevice = findViewById<Spinner>(R.id.spinnerDevice)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val btnCopyNormal = findViewById<Button>(R.id.btnCopyNormal)
        val btnCopyVip = findViewById<Button>(R.id.btnCopyVip)
        val etCurrentDpi = findViewById<EditText>(R.id.etCurrentDpi)
        val btnCalcDpi = findViewById<Button>(R.id.btnCalcDpi)
        val tvDpiResult = findViewById<TextView>(R.id.tvDpiResult)
        val btnCrosshair = findViewById<Button>(R.id.btnCrosshair)
        val adContainer = findViewById<FrameLayout>(R.id.adContainer)

        val games = arrayOf("Free Fire", "Blood Strike")
        val devices = arrayOf(
            "Infinix Smart 9 / Smart 8",
            "Infinix Hot 40 / Note 30",
            "Tecno Spark 20 / Pova 5",
            "Xiaomi Redmi Note 12 / 13",
            "Poco X6 / M6 Pro",
            "Samsung Galaxy A15 / A34",
            "Samsung Galaxy A54 / S23",
            "Motorola Moto G54 / G84",
            "Realme C55 / C67",
            "iPhone 11 / 13 / 15"
        )

        spinnerGame.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, games)
        spinnerDevice.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, devices)

        adContainer.post {
            try {
                MobileAds.initialize(this) {
                    loadInterstitial()
                    loadRewarded()
                }
                val adView = AdView(this)
                adView.adUnitId = BANNER_ID
                adView.setAdSize(AdSize.BANNER)
                adContainer.addView(adView)
                adView.loadAd(AdRequest.Builder().build())
            } catch (e: Exception) { }
        }

        btnCopyNormal.setOnClickListener {
            val game = spinnerGame.selectedItem.toString()
            val dev = spinnerDevice.selectedItem.toString()
            val offset = spinnerDevice.selectedItemPosition * 2
            val sensi = if (game == "Free Fire") {
                "FREE FIRE (NORMAL) - $dev\nGeneral: ${175 + offset} | Punto Rojo: ${162 + offset} | Mira 2x: ${150 + offset} | Mira 4x: ${140 + offset} | Botón: 48%"
            } else {
                "BLOOD STRIKE (NORMAL) - $dev\nCámara: ${72 + offset}% | Apuntado (ADS): ${64 + offset}% | Giroscopio: Off | FOV: 105"
            }

            tvResult.text = sensi
            copyCounter++

            try {
                if (copyCounter % 2 == 0 && mInterstitialAd != null) {
                    mInterstitialAd?.show(this)
                    loadInterstitial()
                }
            } catch (e: Exception) { }
            copyToClipboard(sensi)
        }

        btnCopyVip.setOnClickListener {
            val game = spinnerGame.selectedItem.toString()
            val dev = spinnerDevice.selectedItem.toString()
            val offset = spinnerDevice.selectedItemPosition * 2
            val vipSensi = if (game == "Free Fire") {
                "FREE FIRE (VIP PRO) - $dev\nGeneral: ${180 + offset} | Punto Rojo: ${176 + offset} | Mira 2x: ${168 + offset} | Mira 4x: ${158 + offset} | AWM: 95 | Botón: 42% | DPI: ${520 + offset * 5}"
            } else {
                "BLOOD STRIKE (VIP PRO) - $dev\nCámara: ${84 + offset}% | Mira Punto: ${76 + offset}% | Mira x3: ${65 + offset}% | Aceleración: Velocidad fija | FOV: 115"
            }

            try {
                if (mRewardedAd != null) {
                    mRewardedAd?.show(this) {
                        tvResult.text = vipSensi
                        copyToClipboard(vipSensi)
                        loadRewarded()
                    }
                } else {
                    tvResult.text = vipSensi
                    copyToClipboard(vipSensi)
                    loadRewarded()
                }
            } catch (e: Exception) {
                tvResult.text = vipSensi
                copyToClipboard(vipSensi)
            }
        }

        btnCalcDpi.setOnClickListener {
            val base = etCurrentDpi.text.toString().toIntOrNull()
            if (base == null || base < 200) {
                Toast.makeText(this, "Ingresa tu DPI actual (ej. 360)", Toast.LENGTH_SHORT).show()
            } else {
                val headshotDpi = (base * 1.45).toInt().coerceAtMost(720)
                tvDpiResult.text = "DPI recomendado para pegar todo rojo: $headshotDpi (Sube de 40 en 40 para probar)"
            }
        }

        btnCrosshair.setOnClickListener {
            toggleCrosshair()
        }
    }

    private fun toggleCrosshair() {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        if (crosshairView != null) {
            try { wm.removeView(crosshairView) } catch (e: Exception) { }
            crosshairView = null
            Toast.makeText(this, "Mira flotante desactivada", Toast.LENGTH_SHORT).show()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Activa el permiso 'Mostrar sobre otras apps'", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            return
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.CENTER

        crosshairView = TextView(this).apply {
            text = "⊕"
            textSize = 24f
            setTextColor(Color.parseColor("#00FF00"))
        }

        try {
            wm.addView(crosshairView, params)
            Toast.makeText(this, "Mira flotante activada en el centro", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            crosshairView = null
            Toast.makeText(this, "No se pudo dibujar la mira: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("SensiPro", text))
        Toast.makeText(this, "¡Sensibilidad copiada!", Toast.LENGTH_SHORT).show()
    }

    private fun loadInterstitial() {
        try {
            InterstitialAd.load(this, INTERSTITIAL_ID, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { mInterstitialAd = ad }
            })
        } catch (e: Exception) { }
    }

    private fun loadRewarded() {
        try {
            RewardedAd.load(this, REWARDED_ID, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { mRewardedAd = ad }
            })
        } catch (e: Exception) { }
    }
}
