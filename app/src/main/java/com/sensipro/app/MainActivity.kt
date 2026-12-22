package com.sensipro.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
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

    private val BANNER_TEST_ID = "ca-app-pub-3940256099942544/6300978111"
    private val INTERSTITIAL_TEST_ID = "ca-app-pub-3940256099942544/1033173712"
    private val REWARDED_TEST_ID = "ca-app-pub-3940256099942544/5224354917"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val spinnerDevice = findViewById<Spinner>(R.id.spinnerDevice)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val btnCopyNormal = findViewById<Button>(R.id.btnCopyNormal)
        val btnCopyVip = findViewById<Button>(R.id.btnCopyVip)
        val adContainer = findViewById<FrameLayout>(R.id.adContainer)

        val devices = arrayOf("Infinix Smart 9 / Hot", "Xiaomi Redmi Note", "Samsung Galaxy A", "Motorola Moto G")
        spinnerDevice.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, devices)

        adContainer.post {
            try {
                MobileAds.initialize(this) {
                    loadInterstitial()
                    loadRewarded()
                }
                val adView = AdView(this)
                adView.adUnitId = BANNER_TEST_ID
                adView.setAdSize(AdSize.BANNER)
                adContainer.addView(adView)
                adView.loadAd(AdRequest.Builder().build())
            } catch (e: Exception) { }
        }

        btnCopyNormal.setOnClickListener {
            val sensi = "Juego: Free Fire / Blood Strike\nDispositivo: ${spinnerDevice.selectedItem}\nGeneral: 180 | Punto Rojo: 165 | Mira 2x: 150 | Botón: 48%"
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
            val vipSensi = "VIP PRO - ${spinnerDevice.selectedItem}\nGeneral: 195 | Punto Rojo: 182 | Mira 2x: 170 | Mira 4x: 160 | DPI: 540"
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
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("SensiPro", text))
        Toast.makeText(this, "¡Sensibilidad copiada!", Toast.LENGTH_SHORT).show()
    }

    private fun loadInterstitial() {
        try {
            InterstitialAd.load(this, INTERSTITIAL_TEST_ID, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { mInterstitialAd = ad }
            })
        } catch (e: Exception) { }
    }

    private fun loadRewarded() {
        try {
            RewardedAd.load(this, REWARDED_TEST_ID, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { mRewardedAd = ad }
            })
        } catch (e: Exception) { }
    }
}
