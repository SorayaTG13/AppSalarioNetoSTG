package com.example.appsalarionetostg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appsalarionetostg.ui.theme.AppSalarioNetoSTGTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppSalarioNetoSTGTheme {
                MySalario()
            }
        }
    }
}

@Preview
@Composable
fun MySalario() {
    // Controlador de navegación
    val navController = rememberNavController()

    var edad by remember { mutableStateOf("") }
    var grupoProfesional by remember { mutableStateOf("") }
    var discapacidad by remember { mutableStateOf("") }
    var estadoCivil by remember { mutableStateOf("") }
    var hijos by remember { mutableStateOf("") }
    var salarioBrutoAnual by remember { mutableStateOf("") }
    var pagas by remember { mutableStateOf("") }

    var salarioBruto by remember { mutableStateOf(0.0) }
    var salarioNeto by remember { mutableStateOf(0.0) }
    var retencionIRPF by remember { mutableStateOf(0.0) }
    var deducciones by remember { mutableStateOf(0.0) }

    // Contenedor de rutas
    NavHost(navController = navController, startDestination = "peticionDatos") {

        composable("peticionDatos") {
            PeticionDatos(
                edad = edad,
                onEdadChange = { edad = it },
                grupoProfesional = grupoProfesional,
                onGrupoChange = { grupoProfesional = it },
                discapacidad = discapacidad,
                onDiscapacidadChange = { discapacidad = it },
                estadoCivil = estadoCivil,
                onEstadoCivilChange = { estadoCivil = it },
                hijos = hijos,
                onHijosChange = { hijos = it },
                salarioBrutoAnual = salarioBrutoAnual,
                onSalarioBrutoAnualChange = { salarioBrutoAnual = it },
                pagas = pagas,
                onPagasChange = { pagas = it },
                onCalcular = {
                    val bruto = salarioBrutoAnual.toDoubleOrNull() ?: 0.0
                    val hijosNum = hijos.toIntOrNull() ?: 0
                    val grupo = grupoProfesional.toIntOrNull() ?: 5

                    // IRPF simulado: depende del grupo profesional
                    retencionIRPF = bruto * (0.05 + grupo * 0.01) // entre 6% y 15%
                    retencionIRPF -= hijosNum * 50 // bonificación por hijos

                    // Deducciones según discapacidad
                    deducciones = when (discapacidad) {
                        "33%" -> 300.0
                        "65%" -> 600.0
                        else -> 200.0
                    }

                    salarioNeto = bruto - retencionIRPF - deducciones

                    navController.navigate("vistaResultado")
                }
            )
        }

        composable("vistaResultado") {
            VistaResutado(
                salarioBruto = salarioBrutoAnual.toDoubleOrNull() ?: 0.0,
                salarioNeto = salarioNeto,
                retencionIRPF = retencionIRPF,
                deducciones = deducciones,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeticionDatos(
    edad: String,
    onEdadChange: (String) -> Unit,
    grupoProfesional: String,
    onGrupoChange: (String) -> Unit,
    discapacidad: String,
    onDiscapacidadChange: (String) -> Unit,
    estadoCivil: String,
    onEstadoCivilChange: (String) -> Unit,
    hijos: String,
    onHijosChange: (String) -> Unit,
    salarioBrutoAnual: String,
    onSalarioBrutoAnualChange: (String) -> Unit,
    pagas: String,
    onPagasChange: (String) -> Unit,
    onCalcular: () -> Unit
) {
    val gruposProfesionales = (1..10).map {"Grupo profesional $it"}
    val gradosDiscapacidad = listOf("Ninguna", "33% o más", " más de 65%")
    val estadosCiviles = listOf("Soltero/a", "Casado/a", "Viudo/a", "Divorciado/a")
    val numeroPagas = listOf("12", "14", "15")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Calculadora de Salario Neto", fontSize = 22.sp, color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .fillMaxWidth()
                    .padding(paddingValues) // respeta la TopBar
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = edad,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() }) {
                            onEdadChange(newValue)}
                                    },
                    label = { Text("Edad") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Grupo profesional desplegable
                DropDownSelector(
                    label = "Grupo profesional",
                    options = gruposProfesionales,
                    selectedOption = grupoProfesional,
                    onOptionSelected = onGrupoChange
                )

                // Grado de discapacidad desplegable
                DropDownSelector(
                    label = "Grado de discapacidad",
                    options = gradosDiscapacidad,
                    selectedOption = discapacidad,
                    onOptionSelected = onDiscapacidadChange
                )

                // Estado civil desplegable
                DropDownSelector(
                    label = "Estado civil",
                    options = estadosCiviles,
                    selectedOption = estadoCivil,
                    onOptionSelected = onEstadoCivilChange
                )

                // Número de hijos
                OutlinedTextField(
                    value = hijos,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() }) {
                            onHijosChange(newValue)
                        }
                                    },
                    label = { Text("Número de hijos") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Salario bruto anual
                OutlinedTextField(
                    value = salarioBrutoAnual,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() }) {
                            onSalarioBrutoAnualChange(newValue)
                        }
                    },
                    label = { Text("Salario bruto anual (€)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Número de pagas desplegable
                DropDownSelector(
                    label = "Número de pagas",
                    options = numeroPagas,
                    selectedOption = pagas,
                    onOptionSelected = onPagasChange
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(onClick = onCalcular) {
                    Text("Calcular salario neto")
                }
            }
        }
    )
}

@Composable
fun DropDownSelector(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Abrir menú"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VistaResutado(
    salarioBruto: Double,
    salarioNeto: Double,
    retencionIRPF: Double,
    deducciones: Double,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Resultados del cálculo", fontSize = 22.sp, color = Color.White) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF1976D2) // azul oscuro
                )
            )
        },
        containerColor = Color(0xFFE3F2FD), // fondo azul claro
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Salario bruto anual: %.2f €".format(salarioBruto),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Retención IRPF: %.2f €".format(retencionIRPF),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Deducciones: %.2f €".format(deducciones),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Salario neto anual: %.2f €".format(salarioNeto),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onVolver,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver")
                }
            }
        }
    )
}