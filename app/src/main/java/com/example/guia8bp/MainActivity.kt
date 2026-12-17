package com.example.guia8bp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)

        val ll = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(56, 56, 56, 56)
        }

        ll.addView(TextView(this).apply {
            text = "1. Concede el permiso de superposición\n" +
                "2. Pulsa INICIAR\n" +
                "3. Abre 8 Ball Pool\n" +
                "4. Arrastra los puntos para alinear la guía\n" +
                "5. Botón azul: editar. Botón rojo: dejar pasar los toques"
            textSize = 16f
        })

        ll.addView(Button(this).apply {
            text = "Permiso de superposición"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        })

        ll.addView(Button(this).apply {
            text = "INICIAR"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startForegroundService(Intent(this@MainActivity, OverlayService::class.java))
                    finish()
                }
            }
        })

        ll.addView(Button(this).apply {
            text = "DETENER"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
            }
        })

        setContentView(ll)
    }
}
