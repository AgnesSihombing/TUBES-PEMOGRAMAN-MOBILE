package com.sigap.mobile.data

import android.content.Context
import android.content.SharedPreferences

object Preferensi {

    private var pref: SharedPreferences? = null

    fun siapkan(context: Context) {
        pref = context.applicationContext.getSharedPreferences("sigap_pref", Context.MODE_PRIVATE)
    }

    var ingatSaya: Boolean
        get() = pref?.getBoolean("ingat_saya", false) ?: false
        set(nilai) { pref?.edit()?.putBoolean("ingat_saya", nilai)?.apply() }

    var onboardingSelesai: Boolean
        get() = pref?.getBoolean("onboarding_selesai", false) ?: false
        set(nilai) { pref?.edit()?.putBoolean("onboarding_selesai", nilai)?.apply() }

    var fasilitasUmumDilengkapi: Boolean
        get() = pref?.getBoolean("fasilitas_umum_dilengkapi", false) ?: false
        set(nilai) { pref?.edit()?.putBoolean("fasilitas_umum_dilengkapi", nilai)?.apply() }

    var fibDilengkapi: Boolean
        get() = pref?.getBoolean("fib_dilengkapi", false) ?: false
        set(nilai) { pref?.edit()?.putBoolean("fib_dilengkapi", nilai)?.apply() }
}