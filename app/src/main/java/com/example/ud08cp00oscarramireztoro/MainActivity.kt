package com.example.ud08cp00oscarramireztoro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: LibroDBHelper
    private lateinit var adapter: LibroAdapter
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var searchView: SearchView

    private var listaCompleta = mutableListOf<Libro>()
    private var listaMostrada = mutableListOf<Libro>()

    private val editarLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val idEditado = result.data?.getIntExtra("ID", -1) ?: -1
                val nuevoTitulo = result.data?.getStringExtra("NUEVO_TITULO") ?: return@registerForActivityResult
                if (idEditado != -1) {
                    dbHelper.actualizarTitulo(idEditado, nuevoTitulo)
                    cargarDatosDesdeSQLite()
                    filtrar(searchView.query.toString())
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = LibroDBHelper(this)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        searchView = findViewById(R.id.searchView)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = LibroAdapter(this, listaMostrada) { libro ->
            val intent = Intent(this, DetalleActivity::class.java)
            intent.putExtra("LIBRO", libro)
            startActivity(intent)
        }
        recyclerView.adapter = adapter
        registerForContextMenu(recyclerView)

        cargarDatosDesdeSQLite()

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filtrar(newText.orEmpty())
                return true
            }
        })

        swipeRefresh.setOnRefreshListener {
            cargarDatosDesdeSQLite()
            filtrar(searchView.query.toString())
            swipeRefresh.isRefreshing = false
        }
    }

    private fun cargarDatosDesdeSQLite() {
        listaCompleta = dbHelper.obtenerTodosLosLibros()
        listaMostrada = listaCompleta.toMutableList()
        adapter.actualizarLista(listaMostrada)
    }

    private fun filtrar(texto: String) {
        val query = texto.trim().lowercase()
        listaMostrada = if (query.isEmpty()) {
            listaCompleta.toMutableList()
        } else {
            listaCompleta.filter {
                it.titulo.lowercase().contains(query) ||
                        it.autor.lowercase().contains(query)
            }.toMutableList()
        }
        adapter.actualizarLista(listaMostrada)
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val pos = adapter.posicionSeleccionada
        if (pos == -1 || pos >= adapter.itemCount) return super.onContextItemSelected(item)

        val libro = adapter.getLibroEn(pos)

        return when (item.itemId) {
            R.id.menu_eliminar -> {
                AlertDialog.Builder(this)
                    .setTitle("Eliminar ${libro.titulo}")
                    .setMessage("¿Estas seguro de que quieres eliminar ${libro.titulo}?")
                    .setNegativeButton("CERRAR", null)
                    .setPositiveButton("ACEPTAR") { _, _ ->
                        dbHelper.eliminarLibro(libro.id)
                        cargarDatosDesdeSQLite()
                        filtrar(searchView.query.toString())
                        Toast.makeText(this, "eliminado ${libro.titulo}", Toast.LENGTH_SHORT).show()
                    }
                    .show()
                true
            }
            R.id.menu_editar -> {
                val intent = Intent(this, EditarActivity::class.java)
                intent.putExtra("LIBRO", libro)
                editarLauncher.launch(intent)
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }
}
