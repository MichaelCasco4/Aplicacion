package com.example.aplicacion.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PedidoScreen(){

    //Estados de los campos del formulario
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var producto by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }

    //Estado de control de la UI
    var enviado by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var estado by remember { mutableStateOf("Necesitas completar el pedido para continuar") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Validaciones de los campos
    val nombreError = nombre.isNotEmpty() && nombre.trim().length < 3
    val telefonoError = telefono.isNotEmpty() && (!telefono.all { it.isDigit() } || telefono.length < 8)
    val direccionError = direccion.isBlank()
    val productoError = producto.isNotEmpty() && producto.isBlank()

    //Conversion segura de cantidad
    val cantidadNumero = cantidad.toIntOrNull()

    //Validacion de cantidad
    val cantidadError = cantidad.isNotEmpty() && (cantidadNumero == null  || cantidadNumero <= 0)

    // Determina si el formulario es valido para habilitar el boton
    val formularioValido =
        nombre.trim().length >= 3 &&
                telefono.length >= 8 &&
                telefono.all { it.isDigit() } &&
                direccion.isNotBlank() &&
                producto.isNotBlank() &&
                cantidadNumero != null &&
                cantidadNumero > 0

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top
        ) {

            Text(

                text = "Pedido Express",
                style = MaterialTheme.typography.headlineMedium

            )

            Text(

                text = "Realiza tu pedido y adquierela rapido",
                style = MaterialTheme.typography.bodyMedium

            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(

                value = nombre,
                onValueChange = { nombre = it
                enviado = false},
                label = { Text ("Nombre del cliente")},
                isError = nombreError,
                modifier = Modifier.fillMaxWidth(),
                supportingText = {

                    if(nombreError) {

                        Text("Debe de tener al menos 3 caracteres")

                    }

                }

            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(

                value = telefono,
                onValueChange = { telefono = it
                enviado = false},

                label = { Text ("Telefono")},
                isError = telefonoError,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = {

                    if(telefonoError)
                    {

                        Text("Este campo solo admite numeros y minimo 8 digitos ")

                    }

                }

            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(

                value = direccion,
                onValueChange = { direccion = it
                enviado = false},

                label = {Text("Direccion")},
                isError = direccionError,
                modifier = Modifier.fillMaxWidth(),
                supportingText = {

                    if(direccionError){

                        Text("La direccion es un campo obligatorio")

                    }

                }

            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(

                value = producto,
                onValueChange = { producto = it
                enviado = false },

                label = {Text("Producto")},
                isError = productoError,
                modifier = Modifier.fillMaxWidth(),
                supportingText = {

                    if (producto.isBlank()){

                        Text("El producto es un campo obligatorio")

                    }

                }

            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(

                value = cantidad,
                onValueChange = { cantidad = it
                enviado = false },

                label = { Text("Cantidad")},
                isError = cantidadError,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = {

                    if (cantidadError){

                        Text("La cantidad debe de ser mayor a 0")

                    }

                }

            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(

                value = notas,
                onValueChange = { notas = it},
                label = { Text("Notas adicionales (opcional)") },
                modifier = Modifier.fillMaxWidth()

            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(

                modifier = Modifier.fillMaxWidth()
            ) {

                Column(modifier = Modifier.padding(12.dp)) {

                    Text(

                        text = "Estado del pedido",
                        style = MaterialTheme.typography.titleMedium

                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = estado)

                    if (enviado) {

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Cliente: $nombre")
                        Text("Producto: $producto")
                        Text("Cantidad: $cantidad")

                    }

                }

            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(

                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)

            ) {

                //Boton que simula el envio del pedido
                Button(

                    onClick = {

                        scope.launch {

                            //Activa el estado de carga
                            cargando = true
                            estado = "Enviando pedido....."

                            //simulacion de proceso de 2 s
                            delay(2000)

                            // Finalizacion del proceso
                            cargando = false
                            enviado = true
                            estado = "Pedido enviado correctamente"
                            snackbarHostState.showSnackbar("Pedido registrado exitosamente")


                        }

                    },

                    enabled = formularioValido && !cargando,
                    modifier = Modifier.weight(1f)

                ) {

                    if (cargando)
                    {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.height(20.dp)
                        )
                    } else {

                        Text("Enviar Pedido")

                    }

                }

                // Boton que limpia todos los campos del formulario
                TextButton(

                    onClick = {

                        nombre = ""
                        telefono = ""
                        direccion = ""
                        producto = ""
                        cantidad = ""
                        notas = ""
                        cargando = false
                        enviado = false
                        estado = "Formulario limpio"

                    },

                    modifier = Modifier.weight(1f)

                ) {

                    Text("Limpiar")

                }

            }

        }
    }

}