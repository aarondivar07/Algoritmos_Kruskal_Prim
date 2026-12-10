
package com.example.algoritmos_kruskal_prim

import android.os.Bundle
import android.graphics.Paint
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ======================================================
// COLORES GENERALES
// ======================================================

private val Fondo = Color(0xFF101729)
private val Tarjeta = Color(0xFF1B2740)
private val Azul = Color(0xFF3987F6)
private val AzulClaro = Color(0xFF65B5FF)
private val Morado = Color(0xFF965BEB)
private val MoradoClaro = Color(0xFFC19AFF)
private val Verde = Color(0xFF39D69A)
private val Rojo = Color(0xFFFF6577)
private val Texto = Color(0xFFF1F4FC)
private val Gris = Color(0xFF9EABC3)

// ======================================================
// MODELOS DE DATOS
// ======================================================

data class Arista(
    val id: Int,
    val u: Int,
    val v: Int,
    val peso: Int
)

data class EntradaArista(
    val origen: String = "",
    val destino: String = "",
    val peso: String = ""
)

data class Paso(
    val aristaId: Int?,
    val aceptada: Boolean?,
    val descripcion: String,
    val pesoTotal: Int,
    val seleccionadas: Set<Int>,
    val finalizado: Boolean = false
)

// ======================================================
// ESTRUCTURA UNION-FIND PARA KRUSKAL
// ======================================================

class UnionFind(n: Int) {

    private val padre = IntArray(n) { it }
    private val rango = IntArray(n)

    fun buscar(x: Int): Int {
        if (padre[x] != x) {
            padre[x] = buscar(padre[x])
        }
        return padre[x]
    }

    fun unir(a: Int, b: Int): Boolean {

        var ra = buscar(a)
        var rb = buscar(b)

        if (ra == rb) return false

        if (rango[ra] < rango[rb]) {
            val temp = ra
            ra = rb
            rb = temp
        }

        padre[rb] = ra

        if (rango[ra] == rango[rb]) {
            rango[ra]++
        }

        return true
    }
}

// ======================================================
// ALGORITMO DE KRUSKAL
// ======================================================

fun ejecutarKruskal(
    n: Int,
    aristas: List<Arista>
): List<Paso> {

    val pasos = mutableListOf<Paso>()
    val uf = UnionFind(n)

    val seleccionadas = mutableSetOf<Int>()
    var pesoTotal = 0

    val ordenadas = aristas.sortedWith(
        compareBy<Arista> { it.peso }.thenBy { it.id }
    )

    pasos.add(
        Paso(
            null,
            null,
            "Kruskal comienza ordenando todas las aristas de menor a mayor peso.",
            0,
            emptySet()
        )
    )

    for (arista in ordenadas) {

        if (seleccionadas.size == n - 1) break

        val puedeUnir = uf.unir(arista.u, arista.v)

        if (puedeUnir) {

            seleccionadas.add(arista.id)
            pesoTotal += arista.peso

            pasos.add(
                Paso(
                    arista.id,
                    true,
                    "Se acepta la arista ${arista.id + 1}: " +
                            "peso ${arista.peso}. No forma un ciclo.",
                    pesoTotal,
                    seleccionadas.toSet()
                )
            )

        } else {

            pasos.add(
                Paso(
                    arista.id,
                    false,
                    "Se descarta la arista ${arista.id + 1}: " +
                            "conectaría vértices que ya pertenecen al mismo componente y formaría un ciclo.",
                    pesoTotal,
                    seleccionadas.toSet()
                )
            )
        }
    }

    val conectado = seleccionadas.size == n - 1

    pasos.add(
        Paso(
            null,
            null,
            if (conectado) {
                "Proceso terminado. Se obtuvo el árbol de expansión mínima."
            } else {
                "Proceso terminado. El grafo no es conexo. " +
                        "No existe un árbol de expansión mínima que conecte todos sus vértices."
            },
            pesoTotal,
            seleccionadas.toSet(),
            true
        )
    )

    return pasos
}

// ======================================================
// ALGORITMO DE PRIM
// ======================================================

fun ejecutarPrim(
    n: Int,
    aristas: List<Arista>
): List<Paso> {

    val pasos = mutableListOf<Paso>()

    val visitados = mutableSetOf<Int>()
    val seleccionadas = mutableSetOf<Int>()

    var pesoTotal = 0

    pasos.add(
        Paso(
            null,
            null,
            "Prim comienza seleccionando el primer vértice: ${nombreNodo(0)}.",
            0,
            emptySet()
        )
    )

    // Se inicia en el primer vértice.
    visitados.add(0)

    while (visitados.size < n) {

        // Buscar aristas que conecten un vértice visitado
        // con otro que todavía no ha sido visitado.

        val candidatas = aristas.filter { arista ->

            (arista.u in visitados && arista.v !in visitados) ||
                    (arista.v in visitados && arista.u !in visitados)

        }.sortedWith(
            compareBy<Arista> { it.peso }.thenBy { it.id }
        )

        if (candidatas.isEmpty()) {

            // El grafo tiene otro componente desconectado.
            val siguiente = (0 until n).first { it !in visitados }

            visitados.add(siguiente)

            pasos.add(
                Paso(
                    null,
                    null,
                    "No existen conexiones hacia los vértices restantes. " +
                            "Se inicia otro componente desde ${nombreNodo(siguiente)}.",
                    pesoTotal,
                    seleccionadas.toSet()
                )
            )

            continue
        }

        val mejor = candidatas.first()

        val nuevoVertice = if (mejor.u in visitados) {
            mejor.v
        } else {
            mejor.u
        }

        seleccionadas.add(mejor.id)
        visitados.add(nuevoVertice)

        pesoTotal += mejor.peso

        pasos.add(
            Paso(
                mejor.id,
                true,
                "Se agrega la arista ${nombreNodo(mejor.u)} - " +
                        "${nombreNodo(mejor.v)}, con peso ${mejor.peso}. " +
                        "Se incorpora el vértice ${nombreNodo(nuevoVertice)}.",
                pesoTotal,
                seleccionadas.toSet()
            )
        )
    }

    val conectado = seleccionadas.size == n - 1

    pasos.add(
        Paso(
            null,
            null,
            if (conectado) {
                "Proceso terminado. Se obtuvo el árbol de expansión mínima."
            } else {
                "Proceso terminado. El grafo no es conexo. " +
                        "Se obtuvo un bosque de expansión mínima, no un árbol."
            },
            pesoTotal,
            seleccionadas.toSet(),
            true
        )
    )

    return pasos
}

// ======================================================
// NOMBRES DE LOS VÉRTICES
// ======================================================

fun nombreNodo(indice: Int): String {

    var numero = indice + 1
    var resultado = ""

    while (numero > 0) {

        numero--

        resultado = ('A'.code + numero % 26).toChar() + resultado

        numero /= 26
    }

    return resultado
}

// ======================================================
// ACTIVIDAD PRINCIPAL
// ======================================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AplicacionGrafos()
            }
        }
    }
}

// ======================================================
// INTERFAZ PRINCIPAL
// ======================================================

@Composable
fun AplicacionGrafos() {

    var cantidadNodos by remember { mutableStateOf("5") }
    var cantidadAristas by remember { mutableStateOf("6") }

    var nombres by remember {
        mutableStateOf(listOf("A", "B", "C", "D", "E"))
    }

    var entradas by remember {
        mutableStateOf(
            listOf(
                EntradaArista("A", "B", "4"),
                EntradaArista("A", "C", "2"),
                EntradaArista("B", "C", "1"),
                EntradaArista("B", "D", "5"),
                EntradaArista("C", "D", "8"),
                EntradaArista("C", "E", "10")
            )
        )
    }

    var aristas by remember { mutableStateOf(emptyList<Arista>()) }

    var grafoCreado by remember { mutableStateOf(false) }

    var algoritmo by remember { mutableStateOf("Kruskal") }

    var pasos by remember { mutableStateOf(emptyList<Paso>()) }

    var pasoActual by remember { mutableIntStateOf(0) }

    var ejecutado by remember { mutableStateOf(false) }

    var reproduciendo by remember { mutableStateOf(false) }

    var mensaje by remember { mutableStateOf("") }

    var error by remember { mutableStateOf("") }

    val colorAlgoritmo =
        if (algoritmo == "Kruskal") Azul else Morado

    // --------------------------------------------------
    // ANIMACIÓN AUTOMÁTICA
    // --------------------------------------------------

    LaunchedEffect(reproduciendo, pasoActual, pasos.size) {

        if (reproduciendo && pasoActual < pasos.size - 1) {

            delay(1200L)

            pasoActual++

        } else if (pasoActual >= pasos.size - 1) {

            reproduciendo = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // ==============================================
        // ENCABEZADO
        // ==============================================

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                "GRAPH ALGORITHMS",
                color = AzulClaro,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Árbol de expansión mínima",
                color = Texto,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                "Kruskal  •  Prim",
                color = Gris,
                fontSize = 15.sp
            )
        }

        // ==============================================
        // EXPLICACIÓN
        // ==============================================

        Tarjeta {

            Text(
                "¿Qué hace esta aplicación?",
                color = Texto,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Construye grafos ponderados y permite encontrar " +
                        "su árbol de expansión mínima utilizando " +
                        "los algoritmos de Kruskal y Prim.",
                color = Gris,
                fontSize = 14.sp
            )
        }

        // ==============================================
        // CONSTRUCTOR
        // ==============================================

        Tarjeta {

            Text(
                "01. Construcción del grafo G",
                color = AzulClaro,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Define la cantidad de vértices y aristas.",
                color = Gris
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                Campo(
                    cantidadNodos,
                    { cantidadNodos = it },
                    "Nodos",
                    Modifier.weight(1f)
                )

                Campo(
                    cantidadAristas,
                    { cantidadAristas = it },
                    "Aristas",
                    Modifier.weight(1f)
                )
            }

            Boton(
                "Preparar conexiones",
                Azul
            ) {

                val n = cantidadNodos.toIntOrNull()
                val m = cantidadAristas.toIntOrNull()

                if (n == null || m == null ||
                    n !in 1..26 || m !in 0..200
                ) {

                    error = "Introduce entre 1 y 26 nodos y entre 0 y 200 aristas."

                } else {

                    nombres = (0 until n).map { nombreNodo(it) }

                    entradas = (0 until m).map {

                        EntradaArista(
                            origen = nombres[0],
                            destino = nombres[minOf(1, n - 1)],
                            peso = "1"
                        )
                    }

                    aristas = emptyList()
                    grafoCreado = false
                    ejecutado = false
                    pasos = emptyList()
                    reproduciendo = false

                    error = ""
                    mensaje = "Conexiones preparadas correctamente."
                }
            }

            // ==========================================
            // MODIFICAR NOMBRES
            // ==========================================

            if (entradas.isNotEmpty() || nombres.isNotEmpty()) {

                HorizontalDivider(color = Gris.copy(alpha = 0.3f))

                Text(
                    "Nombres de los vértices",
                    color = Texto,
                    fontWeight = FontWeight.Bold
                )

                nombres.forEachIndexed { index, nombre ->

                    Campo(
                        nombre,
                        { nuevo ->

                            nombres = nombres.toMutableList().also {
                                it[index] = nuevo
                            }
                        },
                        "Vértice ${index + 1}"
                    )
                }
            }

            // ==========================================
            // DEFINICIÓN DE ARISTAS
            // ==========================================

            HorizontalDivider(color = Gris.copy(alpha = 0.3f))

            Text(
                "Definición de aristas",
                color = Texto,
                fontWeight = FontWeight.Bold
            )

            entradas.forEachIndexed { index, entrada ->

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Fondo,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "Arista ${index + 1}",
                        color = AzulClaro,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {

                        Campo(
                            entrada.origen,
                            { valor ->
                                entradas = entradas.toMutableList().also {
                                    it[index] = entrada.copy(origen = valor)
                                }
                            },
                            "Origen",
                            Modifier.weight(1f)
                        )

                        Campo(
                            entrada.destino,
                            { valor ->
                                entradas = entradas.toMutableList().also {
                                    it[index] = entrada.copy(destino = valor)
                                }
                            },
                            "Destino",
                            Modifier.weight(1f)
                        )

                        Campo(
                            entrada.peso,
                            { valor ->
                                entradas = entradas.toMutableList().also {
                                    it[index] = entrada.copy(peso = valor)
                                }
                            },
                            "Peso",
                            Modifier.weight(1f)
                        )
                    }
                }
            }

            Boton("Crear grafo G", Verde) {

                error = ""

                val n = nombres.size

                val nombresLimpios = nombres.map { it.trim() }

                if (n == 0 || nombresLimpios.any { it.isBlank() }) {

                    error = "Todos los vértices deben tener nombre."

                } else if (
                    nombresLimpios.map { it.uppercase() }.toSet().size != n
                ) {

                    error = "Los nombres de los vértices deben ser únicos."

                } else {

                    val mapa = nombresLimpios.mapIndexed { i, nombre ->
                        nombre.uppercase() to i
                    }.toMap()

                    val nuevas = mutableListOf<Arista>()

                    for ((i, entrada) in entradas.withIndex()) {

                        val u = mapa[entrada.origen.trim().uppercase()]
                        val v = mapa[entrada.destino.trim().uppercase()]
                        val peso = entrada.peso.toIntOrNull()

                        if (u == null || v == null) {

                            error = "La arista ${i + 1} contiene un vértice inexistente."
                            break
                        }
                        else if (u == v) {

                            error = "No se permiten lazos en la arista ${i + 1}."

                            break

                        }  else if (peso == null) {

                            error = "El peso de la arista ${i + 1} debe ser un número entero."
                            break

                        } else {

                            nuevas.add(Arista(i, u, v, peso))
                        }
                    }

                    if (error.isEmpty()) {

                        aristas = nuevas
                        grafoCreado = true
                        ejecutado = false
                        pasos = emptyList()
                        pasoActual = 0
                        reproduciendo = false

                        mensaje = "Grafo creado correctamente."
                    }
                }
            }

            if (error.isNotEmpty()) {
                Text(error, color = Rojo, fontSize = 13.sp)
            }

            if (mensaje.isNotEmpty()) {
                Text(mensaje, color = Verde, fontSize = 13.sp)
            }
        }

        // ==============================================
        // VISUALIZACIÓN DEL GRAFO
        // ==============================================

        if (grafoCreado) {

            Tarjeta {

                Text(
                    "02. Visualización del grafo G",
                    color = AzulClaro,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${nombres.size} vértices  •  ${aristas.size} aristas",
                    color = Gris
                )

                GrafoVisual(
                    nombres,
                    aristas,
                    if (ejecutado && pasos.isNotEmpty()) {
                        pasos[pasoActual].seleccionadas
                    } else {
                        emptySet()
                    },
                    if (ejecutado && pasos.isNotEmpty()) {
                        pasos[pasoActual].aristaId
                    } else {
                        null
                    },
                    if (ejecutado && pasos.isNotEmpty()) {
                        pasos[pasoActual].aceptada
                    } else {
                        null
                    },
                    if (algoritmo == "Kruskal") Azul else Morado
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Leyenda(colorAlgoritmo, "Seleccionada")
                    Leyenda(Rojo, "Descartada")
                    Leyenda(Gris, "Sin evaluar")
                }
            }

            // ==========================================
            // SELECCIÓN DE ALGORITMO
            // ==========================================

            Tarjeta {

                Text(
                    "03. Selección del algoritmo",
                    color = MoradoClaro,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                    Button(
                        onClick = {
                            algoritmo = "Kruskal"
                            ejecutado = false
                            pasos = emptyList()
                            pasoActual = 0
                            reproduciendo = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Azul
                        )
                    ) {
                        Text("Kruskal")
                    }

                    Button(
                        onClick = {
                            algoritmo = "Prim"
                            ejecutado = false
                            pasos = emptyList()
                            pasoActual = 0
                            reproduciendo = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Morado
                        )
                    ) {
                        Text("Prim")
                    }
                }

                Text(
                    if (algoritmo == "Kruskal") {
                        "Kruskal: selecciona las aristas de menor peso, evitando ciclos."
                    } else {
                        "Prim: expande progresivamente un árbol desde un vértice inicial."
                    },
                    color = Gris,
                    fontSize = 14.sp
                )

                Boton(
                    "Ejecutar $algoritmo",
                    colorAlgoritmo
                ) {

                    pasos = if (algoritmo == "Kruskal") {
                        ejecutarKruskal(nombres.size, aristas)
                    } else {
                        ejecutarPrim(nombres.size, aristas)
                    }

                    pasoActual = 0
                    ejecutado = true
                    reproduciendo = false
                }
            }

            // ==========================================
            // EJECUCIÓN Y RESULTADOS
            // ==========================================

            if (ejecutado && pasos.isNotEmpty()) {

                val paso = pasos[pasoActual]

                Tarjeta {

                    Text(
                        "04. Ejecución del algoritmo",
                        color = colorAlgoritmo,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Paso ${pasoActual + 1} de ${pasos.size}",
                        color = Texto,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    LinearProgressIndicator(
                        progress = {
                            (pasoActual + 1).toFloat() / pasos.size
                        },
                        modifier = Modifier.fillMaxWidth(),
                        color = colorAlgoritmo,
                        trackColor = Gris.copy(alpha = 0.2f)
                    )

                    Text(
                        paso.descripcion,
                        color = Texto,
                        fontSize = 15.sp
                    )

                    Text(
                        "Peso acumulado: ${paso.pesoTotal}",
                        color = Verde,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    HorizontalDivider(color = Gris.copy(alpha = 0.3f))

                    // CONTROLES DE ANIMACIÓN

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Button(
                            onClick = {
                                reproduciendo = false
                                pasoActual = 0
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Tarjeta
                            )
                        ) {
                            Text("Inicio")
                        }

                        Button(
                            onClick = {
                                reproduciendo = false
                                pasoActual = (pasoActual - 1).coerceAtLeast(0)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Tarjeta
                            )
                        ) {
                            Text("Anterior")
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Button(
                            onClick = {
                                reproduciendo = false
                                pasoActual = (pasoActual + 1)
                                    .coerceAtMost(pasos.size - 1)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorAlgoritmo
                            )
                        ) {
                            Text("Siguiente")
                        }

                        Button(
                            onClick = {
                                if (reproduciendo) {
                                    reproduciendo = false
                                } else if (pasoActual < pasos.size - 1) {
                                    reproduciendo = true
                                } else {
                                    pasoActual = 0
                                    reproduciendo = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Verde
                            )
                        ) {
                            Text(
                                if (reproduciendo) "Pausar" else "Reproducir"
                            )
                        }
                    }

                    Button(
                        onClick = {
                            reproduciendo = false
                            pasoActual = 0
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Tarjeta
                        )
                    ) {
                        Text("Reiniciar recorrido")
                    }
                }

                // ======================================
                // HISTORIAL
                // ======================================

                Tarjeta {

                    Text(
                        "05. Historial de pasos",
                        color = colorAlgoritmo,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    pasos.forEachIndexed { index, item ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {

                            Text(
                                "${index + 1}.",
                                color = colorAlgoritmo,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.width(8.dp))

                            Column(Modifier.weight(1f)) {

                                Text(
                                    item.descripcion,
                                    color = if (index == pasoActual) {
                                        Texto
                                    } else {
                                        Gris
                                    },
                                    fontSize = 13.sp
                                )

                                Text(
                                    "Peso acumulado: ${item.pesoTotal}",
                                    color = Verde,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        HorizontalDivider(
                            color = Gris.copy(alpha = 0.15f)
                        )
                    }
                }

                // ======================================
                // RESULTADO FINAL
                // ======================================

                if (paso.finalizado) {

                    Tarjeta {

                        Text(
                            "06. Resultado final",
                            color = Verde,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        val esArbol =
                            paso.seleccionadas.size == nombres.size - 1

                        Text(
                            if (esArbol) {
                                "Árbol de expansión mínima encontrado."
                            } else {
                                "El grafo no es conexo. Se obtuvo un bosque de expansión mínima."
                            },
                            color = Texto
                        )

                        Text(
                            "Peso total: ${paso.pesoTotal}",
                            color = Verde,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            "Aristas seleccionadas: ${paso.seleccionadas.size}",
                            color = Gris
                        )

                        // ======================================
// GRAFO FINAL DEL ALGORITMO
// ======================================

                        HorizontalDivider(color = Gris.copy(alpha = 0.3f))

                        Text(
                            "Grafo final obtenido",
                            color = AzulClaro,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Representación de las aristas seleccionadas por $algoritmo.",
                            color = Gris,
                            fontSize = 13.sp
                        )

// Identificar las aristas que no forman parte del resultado.
                        val noSeleccionadas = aristas
                            .filter { it.id !in paso.seleccionadas }
                            .map { it.id }
                            .toSet()

// Dibujar el resultado definitivo.
                        GrafoVisual(
                            nombres = nombres,
                            aristas = aristas,
                            seleccionadas = paso.seleccionadas,
                            aristaActual = null,
                            aceptada = null,
                            colorAlgoritmo = colorAlgoritmo,
                            noSeleccionadas = noSeleccionadas
                        )

// Leyenda del resultado final.
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Leyenda(colorAlgoritmo, "Seleccionada")
                            Leyenda(Rojo, "No seleccionada")
                        }

                        // ======================================
                        // LISTA DE CONEXIONES FINALES
                        // ======================================

                        Text(
                            "Conexiones del resultado:",
                            color = Texto,
                            fontWeight = FontWeight.Bold
                        )
                        paso.seleccionadas.forEach { id ->

                            val e = aristas.first { it.id == id }

                            Text(
                                "${nombres[e.u]} — ${nombres[e.v]} : ${e.peso}",
                                color = Texto,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // PIE DE PÁGINA

        Text(
            "GRAPH ALGORITHMS • TEORÍA DE GRÁFICAS",
            color = Gris,
            fontSize = 11.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// ======================================================
// COMPONENTES DE INTERFAZ
// ======================================================

@Composable
fun Tarjeta(
    contenido: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Tarjeta
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido
        )
    }
}

@Composable
fun Campo(
    valor: String,
    cambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier
) {

    OutlinedTextField(
        value = valor,
        onValueChange = cambio,
        label = { Text(etiqueta, fontSize = 12.sp) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Texto,
            unfocusedTextColor = Texto,
            focusedBorderColor = AzulClaro,
            unfocusedBorderColor = Gris,
            focusedLabelColor = AzulClaro,
            unfocusedLabelColor = Gris,
            cursorColor = AzulClaro
        )
    )
}

@Composable
fun Boton(
    texto: String,
    color: Color,
    accion: () -> Unit
) {
    Button(
        onClick = { accion() },
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        )
    ) {
        Text(
            text = texto,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}
@Composable
fun Leyenda(
    color: Color,
    texto: String
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        Box(
            Modifier
                .size(11.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )

        Text(
            texto,
            color = Gris,
            fontSize = 11.sp
        )
    }
}

// ======================================================
// DIBUJO DEL GRAFO CON CANVAS
// ======================================================

@Composable
fun GrafoVisual(
    nombres: List<String>,
    aristas: List<Arista>,
    seleccionadas: Set<Int>,
    aristaActual: Int?,
    aceptada: Boolean?,
    colorAlgoritmo: Color,
    noSeleccionadas: Set<Int> = emptySet()
) {

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0B1325))
    ) {

        val n = nombres.size

        if (n == 0) return@Canvas

        val centroX = size.width / 2
        val centroY = size.height / 2

        val radio = size.minDimension * 0.36f

        val puntos = (0 until n).map { i ->

            val angulo = -PI / 2 + (2 * PI * i / n)

            androidx.compose.ui.geometry.Offset(
                centroX + radio * cos(angulo).toFloat(),
                centroY + radio * sin(angulo).toFloat()
            )
        }

        // DIBUJAR ARISTAS

        aristas.forEach { arista ->

            val inicio = puntos[arista.u]
            val fin = puntos[arista.v]

            val esSeleccionada = arista.id in seleccionadas
            val esActual = arista.id == aristaActual

            val color = when {
                esSeleccionada -> colorAlgoritmo
                arista.id in noSeleccionadas -> Rojo
                esActual && aceptada == false -> Rojo
                else -> Color(0xFF65738D)
            }

            val grosor = if (esSeleccionada || esActual) 6f else 3f

            drawLine(
                color = color,
                start = inicio,
                end = fin,
                strokeWidth = grosor
            )

            // PESO DE LA ARISTA

            drawIntoCanvas { canvas ->

                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = android.graphics.Color.WHITE
                    textSize = 32f
                    textAlign = Paint.Align.CENTER
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }

                val medioX = (inicio.x + fin.x) / 2
                val medioY = (inicio.y + fin.y) / 2

                canvas.nativeCanvas.drawText(
                    arista.peso.toString(),
                    medioX,
                    medioY - 8f,
                    paint
                )
            }
        }

        // DIBUJAR VÉRTICES

        puntos.forEachIndexed { index, punto ->

            drawCircle(
                color = colorAlgoritmo,
                radius = 28f,
                center = punto
            )

            drawCircle(
                color = Color.White,
                radius = 28f,
                center = punto,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 3f
                )
            )

            drawIntoCanvas { canvas ->

                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = android.graphics.Color.WHITE
                    textSize = 31f
                    textAlign = Paint.Align.CENTER
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }

                canvas.nativeCanvas.drawText(
                    nombres[index],
                    punto.x,
                    punto.y + 11f,
                    paint
                )
            }
        }
    }
}
