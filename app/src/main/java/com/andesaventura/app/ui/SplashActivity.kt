package com.andesaventura.app.ui

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import com.andesaventura.app.data.SessionManager
import com.andesaventura.app.databinding.ActivitySplashBinding

/** Pantalla de bienvenida animada (≈2,8 s). */
class SplashActivity : BaseActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val handler = Handler(Looper.getMainLooper())
    private val irSiguiente = Runnable {
        val sesion = SessionManager(this)
        val destino = if (sesion.haySesion) MainActivity::class.java else LoginActivity::class.java
        startActivity(Intent(this, destino))
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        animar()
        handler.postDelayed(irSiguiente, DURACION_MS)
    }

    private fun animar() = with(binding) {
        val suave = DecelerateInterpolator(2f)

        ivFondo.animate().alpha(0.55f).setDuration(900).start()
        overlay.animate().alpha(1f).setDuration(900).start()
        ivFondo.scaleX = 1f; ivFondo.scaleY = 1f
        ivFondo.animate().scaleX(1.12f).scaleY(1.12f)
            .setDuration(DURACION_MS).setInterpolator(LinearInterpolator()).start()

        ivLogo.scaleX = 0.85f; ivLogo.scaleY = 0.85f
        ivLogo.animate().alpha(1f).scaleX(1f).scaleY(1f)
            .setStartDelay(200).setDuration(800).setInterpolator(suave).start()

        lineaAcento.scaleX = 0f
        lineaAcento.animate().alpha(1f).scaleX(1f)
            .setStartDelay(800).setDuration(500).setInterpolator(suave).start()

        tvEslogan.translationY = 24f
        tvEslogan.animate().alpha(1f).translationY(0f)
            .setStartDelay(1000).setDuration(600).setInterpolator(suave).start()

        ObjectAnimator.ofInt(progreso, "progress", 0, 100).apply {
            duration = DURACION_MS - 200
            interpolator = DecelerateInterpolator(1.2f)
            start()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(irSiguiente)
        super.onDestroy()
    }

    companion object {
        private const val DURACION_MS = 2800L
    }
}