package com.example.ud08cp00oscarramireztoro

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class LibroAdapter(
    private val context: Context,
    private var listaLibros: MutableList<Libro>,
    private val onClick: (Libro) -> Unit
) : RecyclerView.Adapter<LibroAdapter.LibroViewHolder>() {

    var posicionSeleccionada: Int = -1
        private set

    inner class LibroViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPortada: ImageView = view.findViewById(R.id.ivPortada)
        val tvTitulo: TextView = view.findViewById(R.id.tvTitulo)
        val tvAutor: TextView = view.findViewById(R.id.tvAutor)
        val tvAnio: TextView = view.findViewById(R.id.tvAnio)

        init {
            view.setOnCreateContextMenuListener { menu, _, _ ->
                val libro = listaLibros[bindingAdapterPosition]
                posicionSeleccionada = bindingAdapterPosition
                menu.setHeaderTitle(libro.titulo)
                menu.add(0, R.id.menu_eliminar, 0, "Eliminar")
                menu.add(0, R.id.menu_editar, 1, "Editar")
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_libro, parent, false)
        return LibroViewHolder(view)
    }

    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        val libro = listaLibros[position]
        holder.tvTitulo.text = libro.titulo
        holder.tvAutor.text = libro.autor
        holder.tvAnio.text = libro.anio.toString()

        val resId = context.resources.getIdentifier(
            libro.portadaRes,
            "drawable",
            context.packageName
        )

        Glide.with(context)
            .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
            .into(holder.ivPortada)

        holder.itemView.setOnClickListener { onClick(libro) }
        holder.itemView.setOnLongClickListener {
            posicionSeleccionada = holder.bindingAdapterPosition
            false // Devuelve false para que se abra el menú contextual
        }
    }

    override fun getItemCount(): Int = listaLibros.size

    fun actualizarLista(nuevaLista: MutableList<Libro>) {
        listaLibros = nuevaLista
        notifyDataSetChanged()
    }

    fun getLibroEn(posicion: Int): Libro = listaLibros[posicion]
}
