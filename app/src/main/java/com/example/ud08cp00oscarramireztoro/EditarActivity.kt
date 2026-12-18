package com.example.ud08cp00oscarramireztoro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class EditarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar)

        @Suppress("DEPRECATION")
        val libro = intent.getSerializableExtra("LIBRO") as? Libro ?: return

        val etTitulo = findViewById<EditText>(R.id.etEditarTitulo)
        val ivPortada = findViewById<ImageView>(R.id.ivEditarPortada)
        etTitulo.setText(libro.titulo)

        val resId = resources.getIdentifier(libro.portadaRes, "drawable", packageName)
        Glide.with(this)
            .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
            .into(ivPortada)

        findViewById<Button>(R.id.btnCambiar).setOnClickListener {
            val nuevoTitulo = etTitulo.text.toString().trim()
            if (nuevoTitulo.isNotEmpty()) {
                val data = Intent().apply {
                    putExtra("ID", libro.id)
                    putExtra("NUEVO_TITULO", nuevoTitulo)
                }
                setResult(Activity.RESULT_OK, data)
                finish()
            }
        }

        findViewById<Button>(R.id.btnCancelar).setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }
}
