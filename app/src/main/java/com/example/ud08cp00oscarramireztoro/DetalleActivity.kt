package com.example.ud08cp00oscarramireztoro

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class DetalleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        @Suppress("DEPRECATION")
        val libro = intent.getSerializableExtra("LIBRO") as? Libro ?: return

        findViewById<TextView>(R.id.tvDetalleTitulo).text = libro.titulo
        findViewById<TextView>(R.id.tvDetalleSinopsis).text = libro.sinopsis
        findViewById<TextView>(R.id.tvDetalleAnio).text = "Año: ${libro.anio}"
        findViewById<TextView>(R.id.tvDetalleAutor).text = "Autor: ${libro.autor}"
        findViewById<TextView>(R.id.tvDetalleGenero).text = libro.genero
        findViewById<TextView>(R.id.tvDetalleIsbn).text = "ISBN: ${libro.isbn}"

        val resId = resources.getIdentifier(libro.portadaRes, "drawable", packageName)
        Glide.with(this)
            .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
            .into(findViewById<ImageView>(R.id.ivDetallePortada))
    }
}
