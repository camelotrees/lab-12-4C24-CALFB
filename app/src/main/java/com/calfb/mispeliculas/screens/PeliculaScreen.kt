package com.calfb.mispeliculas.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calfb.mispeliculas.models.Pelicula
import com.calfb.mispeliculas.viewmodel.PeliculaViewModel
import java.util.Calendar

@Composable
fun PeliculaScreen(correo: String, salir: () -> Unit, vm: PeliculaViewModel = viewModel()) {
    var busqueda by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf<String?>(null) }
    var editando by remember { mutableStateOf<Pelicula?>(null) }
    var porEliminar by remember { mutableStateOf<Pelicula?>(null) }

    DisposableEffect(correo) {
        vm.escuchar()
        onDispose { vm.detener() }
    }

    val generos = vm.peliculas.map { it.genero }.distinctBy { it.lowercase() }
    val generoActivo = genero?.takeIf { g -> generos.any { it.equals(g, true) } }
    val visibles = vm.peliculas.filter {
        it.titulo.contains(busqueda.trim(), true) &&
                (generoActivo == null || it.genero.equals(generoActivo, true))
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editando = Pelicula() }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar película")
            }
        }
    ) { relleno ->
        Column(Modifier.fillMaxSize().padding(relleno).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Mis Películas", style = MaterialTheme.typography.headlineMedium)
                    Text("Usuario: $correo", style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = salir) { Text("Salir") }
            }

            if (vm.peliculas.isNotEmpty()) {
                val promedio = "%.1f".format(vm.peliculas.map { it.calificacion }.average())
                Text(
                    "Total: ${vm.peliculas.size}   Promedio: ★ $promedio",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    placeholder = { Text("Buscar por título") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(generos) { g ->
                        val activo = g.equals(generoActivo, true)
                        FilterChip(
                            selected = activo,
                            onClick = { genero = if (activo) null else g },
                            label = { Text(g) }
                        )
                    }
                }
            }

            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            when {
                vm.cargando -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                vm.peliculas.isEmpty() && vm.error == null ->
                    Text("Aún no tienes películas. Pulsa + para agregar la primera.")
                visibles.isEmpty() && vm.peliculas.isNotEmpty() ->
                    Text("No hay películas con ese filtro.")
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp)
            ) {
                items(visibles, key = { it.id }) { p ->
                    Entrada(p, editar = { editando = p }, eliminar = { porEliminar = p })
                }
            }
        }
    }

    editando?.let { p ->
        DialogoPelicula(p, cerrar = { editando = null }) {
            vm.guardar(it)
            editando = null
        }
    }

    porEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar película?") },
            text = { Text("Se eliminará \"${p.titulo}\". No se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.eliminar(p.id)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

// Tarjeta con forma de entrada de cine
@Composable
private fun Entrada(p: Pelicula, editar: () -> Unit, eliminar: () -> Unit) {
    val linea = MaterialTheme.colorScheme.outline

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = FormaEntrada(96.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Column(Modifier.weight(1f).padding(16.dp)) {
                Text(p.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Director: ${p.director}")
                Text("Género: ${p.genero}")
                Text("Año: ${p.anio}")
                Row {
                    IconButton(onClick = editar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = eliminar) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                    }
                }
            }
            Column(
                modifier = Modifier.width(96.dp).fillMaxHeight().drawBehind {
                    drawLine(
                        color = linea,
                        start = Offset(0f, 16.dp.toPx()),
                        end = Offset(0f, size.height - 16.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                    )
                },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "${p.calificacion}",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("de 10")
            }
        }
    }
}

private class FormaEntrada(private val talon: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        with(density) {
            val x = size.width - talon.toPx()
            val radio = 10.dp.toPx()
            val base = Path().apply {
                addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(12.dp.toPx())))
            }
            val muescas = Path().apply {
                addOval(Rect(Offset(x, 0f), radio))
                addOval(Rect(Offset(x, size.height), radio))
            }
            return Outline.Generic(Path.combine(PathOperation.Difference, base, muescas))
        }
    }
}

// El mismo diálogo sirve para crear y editar
@Composable
private fun DialogoPelicula(inicial: Pelicula, cerrar: () -> Unit, guardar: (Pelicula) -> Unit) {
    var titulo by remember { mutableStateOf(inicial.titulo) }
    var director by remember { mutableStateOf(inicial.director) }
    var genero by remember { mutableStateOf(inicial.genero) }
    var anio by remember { mutableStateOf(if (inicial.anio == 0) "" else "${inicial.anio}") }
    var nota by remember { mutableStateOf(if (inicial.calificacion == 0) "" else "${inicial.calificacion}") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text(if (inicial.id.isEmpty()) "Nueva película" else "Editar película") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Campo("Título", titulo) { titulo = it }
                Campo("Director", director) { director = it }
                Campo("Género", genero) { genero = it }
                Campo("Año", anio, true) { anio = it }
                Campo("Calificación (1 a 10)", nota, true) { nota = it }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val a = anio.toIntOrNull()
                val n = nota.toIntOrNull()
                val actual = Calendar.getInstance().get(Calendar.YEAR)
                error = when {
                    listOf(titulo, director, genero, anio, nota).any { it.isBlank() } ->
                        "Completa todos los campos"
                    a == null || a !in 1888..actual -> "El año debe estar entre 1888 y $actual"
                    n == null || n !in 1..10 -> "La calificación debe ser de 1 a 10"
                    else -> null
                }
                if (error == null && a != null && n != null) {
                    guardar(
                        inicial.copy(
                            titulo = titulo.trim(),
                            director = director.trim(),
                            genero = genero.trim(),
                            anio = a,
                            calificacion = n
                        )
                    )
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = cerrar) { Text("Cancelar") } }
    )
}

@Composable
private fun Campo(etiqueta: String, valor: String, numero: Boolean = false, cambiar: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = cambiar,
        label = { Text(etiqueta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numero) KeyboardType.Number else KeyboardType.Text
        ),
        modifier = Modifier.fillMaxWidth()
    )
}