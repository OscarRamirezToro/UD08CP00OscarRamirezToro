package com.example.ud08cp00oscarramireztoro

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LibroDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "libros.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_LIBROS = "libros"
        const val COL_ID = "id"
        const val COL_TITULO = "titulo"
        const val COL_AUTOR = "autor"
        const val COL_ANIO = "anio"
        const val COL_GENERO = "genero"
        const val COL_ISBN = "isbn"
        const val COL_SINOPSIS = "sinopsis"
        const val COL_PORTADA = "portada"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_LIBROS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITULO TEXT NOT NULL,
                $COL_AUTOR TEXT NOT NULL,
                $COL_ANIO INTEGER NOT NULL,
                $COL_GENERO TEXT NOT NULL,
                $COL_ISBN TEXT NOT NULL,
                $COL_SINOPSIS TEXT NOT NULL,
                $COL_PORTADA TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
        insertarDatosIniciales(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LIBROS")
        onCreate(db)
    }

    private fun insertarDatosIniciales(db: SQLiteDatabase) {
        val libros = listOf(
            Libro(
                0, "Cien años de soledad", "Gabriel García Márquez", 1967, "Realismo mágico",
                "978-0307474728", "Historia de la familia Buendía a lo largo de siete generaciones en el pueblo ficticio de Macondo.", "cien_anhos_de_soledad"
            ),
            Libro(
                0, "Don Quijote de la Mancha", "Miguel de Cervantes", 1605, "Novela",
                "978-8420412146", "Las aventuras del hidalgo que pierde la cordura por leer libros de caballería.", "don_quijote_de_la_mancha"
            ),
            Libro(
                0, "El Hobbit", "J.R.R. Tolkien", 1937, "Fantasía",
                "978-8445073803", "Bilbo Bolsón es arrastrado a una épica aventura para reclamar el reino perdido de Erebor.", "el_hobbit"
            ),
            Libro(
                0, "Orgullo y prejuicio", "Jane Austen", 1813, "Romance",
                "978-8491051329", "La historia de Elizabeth Bennet y el orgulloso Sr. Darcy en la Inglaterra georgiana.", "orgullo_y_prejuicio"
            ),
            Libro(
                0, "Fahrenheit 451", "Ray Bradbury", 1953, "Ciencia ficción",
                "978-8445076361", "En un futuro distópico donde los libros están prohibidos, un bombero empieza a cuestionar su labor.", "fahrenheit_451"
            ),
            Libro(
                0, "Crónica de una muerte anunciada", "Gabriel García Márquez", 1981, "Novela",
                "978-8497592437", "Un pueblo entero sabe que van a matar a Santiago Nasar, pero nadie logra impedirlo.", "cronica_muerte_anunciada"
            ),
            Libro(
                0, "El código Da Vinci", "Dan Brown", 2003, "Thriller",
                "978-8408093206", "Un asesinato en el Museo del Louvre desencadena una búsqueda de secretos ocultos durante siglos.", "codigo_da_vinci"
            ),
            Libro(
                0, "El principito", "Antoine de Saint-Exupéry", 1943, "Fábula",
                "978-8498381498", "Un piloto varado en el desierto conoce a un joven príncipe proveniente de otro planeta.", "el_principito"
            )
        )

        for (libro in libros) {
            val values = ContentValues().apply {
                put(COL_TITULO, libro.titulo)
                put(COL_AUTOR, libro.autor)
                put(COL_ANIO, libro.anio)
                put(COL_GENERO, libro.genero)
                put(COL_ISBN, libro.isbn)
                put(COL_SINOPSIS, libro.sinopsis)
                put(COL_PORTADA, libro.portadaRes)
            }
            db.insert(TABLE_LIBROS, null, values)
        }
    }

    fun obtenerTodosLosLibros(): MutableList<Libro> {
        val lista = mutableListOf<Libro>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_LIBROS", null)

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    lista.add(
                        Libro(
                            id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                            titulo = it.getString(it.getColumnIndexOrThrow(COL_TITULO)),
                            autor = it.getString(it.getColumnIndexOrThrow(COL_AUTOR)),
                            anio = it.getInt(it.getColumnIndexOrThrow(COL_ANIO)),
                            genero = it.getString(it.getColumnIndexOrThrow(COL_GENERO)),
                            isbn = it.getString(it.getColumnIndexOrThrow(COL_ISBN)),
                            sinopsis = it.getString(it.getColumnIndexOrThrow(COL_SINOPSIS)),
                            portadaRes = it.getString(it.getColumnIndexOrThrow(COL_PORTADA))
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return lista
    }

    fun actualizarTitulo(id: Int, nuevoTitulo: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply { put(COL_TITULO, nuevoTitulo) }
        return db.update(TABLE_LIBROS, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun eliminarLibro(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_LIBROS, "$COL_ID = ?", arrayOf(id.toString()))
    }
}
