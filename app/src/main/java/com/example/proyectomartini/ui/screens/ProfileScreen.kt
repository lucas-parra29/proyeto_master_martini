
package com.example.proyectomartini.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.proyectomartini.data.repository.ProfileRepository
import com.example.proyectomartini.data.repository.AuthRepository
import com.example.proyectomartini.data.repository.PerfilRemotoRepository
import com.example.proyectomartini.data.repository.UserProfile
import kotlinx.coroutines.CancellationException
import com.example.proyectomartini.ui.theme.*

@Composable
fun ProfileScreen(
    onEditProfileClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val repository = remember(context) {
        ProfileRepository(context)
    }

    val auth = remember(context) { AuthRepository(context) }
    val token = auth.obtenerToken()
    var perfil by remember(token) { mutableStateOf(UserProfile()) }
    var actualizacion by remember { mutableIntStateOf(0) }
    var cargando by remember(token) { mutableStateOf(true) }
    var error by remember(token) { mutableStateOf<String?>(null) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) actualizacion++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(token, actualizacion) {
        cargando = true
        error = null
        perfil = UserProfile()
        try {
            check(token != null)
            val remoto = PerfilRemotoRepository { token }.obtenerPerfil()
            check(auth.obtenerToken() == token)
            perfil = remoto.copy(foto = repository.fotoLocal())
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = "No se pudo cargar el perfil. Revisa la conexión o vuelve a iniciar sesión." }
        finally { cargando = false }
    }
    if (cargando || error != null) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            if (cargando) CircularProgressIndicator()
            else {
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                Button(onClick = { actualizacion++ }) { Text("Reintentar") }
            }
            TextButton(onClick = onLogoutClick) { Text("Cerrar sesión") }
        }
        return
    }

    val foto = remember(perfil.foto, actualizacion) {
        if (perfil.foto.isNotEmpty()) {
            try {
                BitmapFactory.decodeFile(perfil.foto)
                    ?.asImageBitmap()
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NieveBrillante)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerdePino)
                .padding(24.dp)
        ) {
            Text(
                text = "Mi perfil",
                color = Blanco,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(85.dp),
                    shape = CircleShape,
                    color = GrisSuave
                ) {
                    if (foto != null) {
                        Image(
                            bitmap = foto,
                            contentDescription = "Foto de perfil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Perfil sin fotografía",
                            modifier = Modifier.padding(18.dp),
                            tint = VerdePino
                        )
                    }
                }

                Spacer(modifier = Modifier.width(18.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = perfil.nombre.ifBlank {
                            "Usuario Master Martini"
                        },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Text(
                        text = perfil.tipoNegocio.ifBlank {
                            "Tipo de negocio"
                        },
                        color = GrisTexto
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onEditProfileClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Editar perfil",
                            color = VerdePino,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Mis intereses",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VerdePino
            )

            Spacer(modifier = Modifier.height(14.dp))

            val listaIntereses = perfil.intereses
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            if (listaIntereses.isEmpty()) {
                Text(
                    text = "Aún no has registrado intereses",
                    color = GrisTexto
                )
            } else {
                listaIntereses.forEach { interes ->
                    Text(
                        text = "• $interes",
                        color = VerdePino,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Datos de mi empresa",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VerdePino
            )

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Nombre de la empresa",
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Text(
                        text = perfil.nombreEmpresa.ifBlank {
                            "Sin empresa registrada"
                        },
                        color = GrisTexto
                    )

                    HorizontalDivider()

                    Text(
                        text = "Tipo de negocio",
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Text(
                        text = perfil.tipoNegocio.ifBlank {
                            "Sin información"
                        },
                        color = GrisTexto
                    )

                    HorizontalDivider()

                    Text(
                        text = "Dirección",
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Text(
                        text = perfil.direccionEmpresa.ifBlank {
                            "Sin dirección"
                        },
                        color = GrisTexto
                    )

                    HorizontalDivider()

                    Text(
                        text = "Mi cargo",
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Text(
                        text = perfil.cargoEmpresa.ifBlank {
                            "Sin cargo registrado"
                        },
                        color = GrisTexto
                    )

                    HorizontalDivider()

                    Text(
                        text = "Descripción",
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Text(
                        text = perfil.descripcionEmpresa.ifBlank {
                            "Sin descripción"
                        },
                        color = GrisTexto
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Información de contacto",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VerdePino
            )

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Correo electrónico",
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Text(
                        text = perfil.correo.ifBlank {
                            "Sin correo registrado"
                        },
                        color = GrisTexto
                    )

                    HorizontalDivider()

                    Text(
                        text = "Teléfono",
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Text(
                        text = perfil.telefono.ifBlank {
                            "Sin teléfono registrado"
                        },
                        color = GrisTexto
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "12",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Text(
                        text = "Recetas guardadas",
                        color = GrisTexto
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = onLogoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Cerrar sesión",
                    color = RojoCaoba,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
