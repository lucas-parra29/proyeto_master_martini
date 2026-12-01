package com.example.proyectomartini.ui.screens

import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.proyectomartini.data.remote.*
import com.example.proyectomartini.data.repository.AuthRepository
import com.example.proyectomartini.notifications.ReminderReceiver
import com.example.proyectomartini.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun fecha(ms: Long): String = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(ms))
private fun millis(s: String): Long? = listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'").firstNotNullOfOrNull { pattern -> runCatching { SimpleDateFormat(pattern, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC"); isLenient = false }.parse(s)?.time }.getOrNull() }
private fun alarma(context: Context, r: RecordatorioDto, cancelar: Boolean = false) {
 val intent = Intent(context, ReminderReceiver::class.java).apply { data = Uri.parse("martini://recordatorio/${r.id}"); putExtra("titulo",r.titulo); putExtra("mensaje",r.mensaje) }
 val pi = PendingIntent.getBroadcast(context,0,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
 val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
 manager.cancel(pi)
 val tiempo = millis(r.programadoPara)
 if (!cancelar && r.activo && tiempo != null && tiempo > System.currentTimeMillis()) manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,tiempo,pi)
}
@Composable
fun RemoteScreen(seccion: String, onBack: () -> Unit, onLogout: () -> Unit) {
 val context = LocalContext.current
 val auth = remember { AuthRepository(context) }
 val api = remember { RetrofitClient.crear { auth.obtenerToken() }.create(MartiniApi::class.java) }
 val scope = rememberCoroutineScope()
 val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
 LaunchedEffect(seccion) { if(seccion=="notifications" && Build.VERSION.SDK_INT>=33) permiso.launch(android.Manifest.permission.POST_NOTIFICATIONS) }
 var busy by remember { mutableStateOf(false) }
 var error by remember { mutableStateOf<String?>(null) }
 var recetas by remember { mutableStateOf(emptyList<RecetaDto>()) }
 var videos by remember { mutableStateOf(emptyList<VideoDto>()) }
 var categorias by remember { mutableStateOf(emptyList<CategoriaDto>()) }
 var favoritos by remember { mutableStateOf(emptyList<FavoritoDto>()) }
 var cursos by remember { mutableStateOf(emptyList<CursoDto>()) }
 var progreso by remember { mutableStateOf(emptySet<String>()) }
 var recordatorios by remember { mutableStateOf(emptyList<RecordatorioDto>()) }
 var perfil by remember { mutableStateOf<PerfilDto?>(null) }
 var detalle by remember { mutableStateOf<RecetaDto?>(null) }
 var curso by remember { mutableStateOf<CursoDto?>(null) }
 var buscar by remember { mutableStateOf("") }
 var categoria by remember { mutableStateOf<String?>(null) }
 var titulo by remember { mutableStateOf("") }
 var mensaje by remember { mutableStateOf("") }
 var minutos by remember { mutableStateOf("5") }
 suspend fun cargar() { when(seccion) {
 "explore", "RECETA", "VIDEO" -> { categorias=api.categorias(); recetas=if(seccion=="VIDEO") emptyList() else api.recetas(categoria,buscar.ifBlank { null }); videos=if(seccion=="RECETA") emptyList() else api.videos(categoria,buscar.ifBlank { null }); favoritos=api.favoritos() }
 "favorites" -> favoritos=api.favoritos()
 "courses" -> { cursos=api.cursos(); progreso=api.progreso().lecciones; favoritos=api.favoritos() }
 "profile", "edit_profile" -> perfil=api.perfil()
 "notifications" -> { recordatorios=api.recordatorios(); recordatorios.forEach { alarma(context,it) } }
 } }
 fun ejecutar(block: suspend () -> Unit) { if(busy) return; busy=true; error=null; scope.launch { try { block() } catch(e: CancellationException) { throw e } catch(e: HttpException) { if(e.code()==401) { auth.cerrarSesion(); onLogout() } else error="Error del servidor (${e.code()})" } catch(e: Exception) { error="No se pudo completar la operación. Reintenta." } finally { busy=false } } }
 fun favorito(tipo: String,id: String) = ejecutar { val actual=favoritos.firstOrNull { it.tipo==tipo && it.contenidoId==id }; if(actual==null) api.agregar(FavoritoEntrada(tipo,id)) else api.quitar(actual.id); favoritos=api.favoritos() }
 LaunchedEffect(seccion) { ejecutar { cargar() } }
 LazyColumn(Modifier.fillMaxSize().background(NieveBrillante), contentPadding=PaddingValues(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
 item { TextButton(onClick={ if(detalle!=null) detalle=null else if(curso!=null) curso=null else onBack() }) { Text("Volver") }; Text(when(seccion){"profile","edit_profile"->"Mi perfil";"favorites"->"Favoritos";"courses"->"Cursos Master Martini";"notifications"->"Recordatorios";else->"Explorar"},style=MaterialTheme.typography.headlineMedium,color=VerdePino); if(busy) LinearProgressIndicator(Modifier.fillMaxWidth()); error?.let { Text(it,color=MaterialTheme.colorScheme.error); TextButton(onClick={ejecutar { cargar() }}) { Text("Reintentar") } } }
 when(seccion) {
 "explore","RECETA","VIDEO" -> { val d=detalle; if(d!=null) { item { Text(d.titulo,style=MaterialTheme.typography.titleLarge); Text("Ingredientes"); d.ingredientes.orEmpty().forEach { Text("• $it") }; Text("Preparación"); d.pasos.orEmpty().forEachIndexed { i,p -> Text("${i+1}. $p") } } } else {
 item { OutlinedTextField(buscar,{buscar=it},label={Text("Buscar")}); TextButton(onClick={ejecutar { cargar() }},enabled=!busy){Text("Buscar")}; TextButton(onClick={categoria=null; ejecutar { cargar() }},enabled=!busy){Text("Todas")}; categorias.forEach { c -> FilterChip(selected=categoria==c.codigo,onClick={categoria=c.codigo; ejecutar { cargar() }},label={Text(c.nombre)},enabled=!busy) } }
 recetas.forEach { r -> item { Card { Column(Modifier.padding(12.dp)) { Text(r.titulo); Text(r.categoria.nombre+" · "+r.nivel); TextButton(onClick={ejecutar { detalle=api.receta(r.id) }},enabled=!busy){Text("Ver receta")}; TextButton(onClick={favorito("RECETA",r.id)},enabled=!busy){Text(if(favoritos.any{it.tipo=="RECETA"&&it.contenidoId==r.id}) "Quitar favorito" else "Guardar favorito")} } } } }
 videos.forEach { v -> item { Card { Column(Modifier.padding(12.dp)) { Text(v.titulo); TextButton(onClick={ejecutar { val video=api.video(v.id); val url=video.youtubeId?.let { "https://www.youtube.com/watch?v="+Uri.encode(it) } ?: "https://www.youtube.com/results?search_query="+Uri.encode(video.busquedaVideo?:video.titulo); context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url))) }},enabled=!busy){Text("Ver video")}; TextButton(onClick={favorito("VIDEO",v.id)},enabled=!busy){Text(if(favoritos.any{it.tipo=="VIDEO"&&it.contenidoId==v.id}) "Quitar favorito" else "Guardar favorito")} } } } }
 } }
 "favorites" -> favoritos.forEach { f -> item { Card { Column(Modifier.padding(12.dp)) { Text(f.titulo); Text(f.tipo); TextButton(onClick={ejecutar { api.quitar(f.id); cargar() }},enabled=!busy){Text("Eliminar")} } } } }
 "courses" -> { val c=curso; if(c==null) cursos.forEach { x -> item { Card { Column(Modifier.padding(12.dp)) { Text(x.titulo); Text(x.descripcion); TextButton(onClick={ejecutar { curso=api.curso(x.id) }},enabled=!busy){Text("Ver curso")}; TextButton(onClick={favorito("CURSO",x.id)},enabled=!busy){Text(if(favoritos.any{it.tipo=="CURSO"&&it.contenidoId==x.id}) "Quitar favorito" else "Guardar favorito")} } } } } else { item { Text(c.titulo); Text("${c.lecciones.count { "${c.id}:${it.indice}" in progreso }} / ${c.lecciones.size} completadas") }; c.lecciones.forEach { l -> item { Card { Column(Modifier.padding(12.dp)) { Text(l.titulo); Text(l.descripcion); val id="${c.id}:${l.indice}"; Button(onClick={ejecutar { progreso=api.sincronizar(ProgresoDto(setOf(id))).lecciones }},enabled=!busy && id !in progreso){Text(if(id in progreso) "Completada" else "Marcar completada")} } } } } } }
 "profile","edit_profile" -> { val p=perfil; if(p!=null) item { Column(verticalArrangement=Arrangement.spacedBy(8.dp)) { Text(p.correo); OutlinedTextField(p.nombre,{perfil=p.copy(nombre=it)},label={Text("Nombre")}); OutlinedTextField(p.telefono.orEmpty(),{perfil=p.copy(telefono=it)},label={Text("Teléfono")}); OutlinedTextField(p.tipoNegocio.orEmpty(),{perfil=p.copy(tipoNegocio=it)},label={Text("Tipo de negocio")}); OutlinedTextField(p.intereses.orEmpty(),{perfil=p.copy(intereses=it)},label={Text("Intereses")}); OutlinedTextField(p.nombreEmpresa.orEmpty(),{perfil=p.copy(nombreEmpresa=it)},label={Text("Empresa")}); OutlinedTextField(p.direccionEmpresa.orEmpty(),{perfil=p.copy(direccionEmpresa=it)},label={Text("Dirección")}); OutlinedTextField(p.cargoEmpresa.orEmpty(),{perfil=p.copy(cargoEmpresa=it)},label={Text("Cargo")}); OutlinedTextField(p.descripcionEmpresa.orEmpty(),{perfil=p.copy(descripcionEmpresa=it)},label={Text("Descripción")}); Button(onClick={ejecutar { perfil=api.guardarPerfil(PerfilEntrada(p.nombre.trim(),p.telefono,p.tipoNegocio,p.intereses,p.foto,p.nombreEmpresa,p.direccionEmpresa,p.cargoEmpresa,p.descripcionEmpresa)) }},enabled=!busy&&p.nombre.isNotBlank()){Text("Guardar cambios")}; TextButton(onClick={auth.cerrarSesion();onLogout()}){Text("Cerrar sesión")} } } }
 "notifications" -> { item { OutlinedTextField(titulo,{titulo=it},label={Text("Título")}); OutlinedTextField(mensaje,{mensaje=it},label={Text("Mensaje")}); OutlinedTextField(minutos,{minutos=it},label={Text("Minutos desde ahora")}); Button(onClick={ejecutar { val r=api.crear(RecordatorioEntrada(titulo,mensaje,fecha(System.currentTimeMillis()+minutos.toLong()*60000),true)); alarma(context,r); cargar() }},enabled=!busy&&titulo.isNotBlank()&&mensaje.isNotBlank()&&(minutos.toLongOrNull()?:0) in 1L..525600L){Text("Crear recordatorio")} }; recordatorios.forEach { r -> item { Card { Column(Modifier.padding(12.dp)) { Text(r.titulo); Text(r.mensaje); Text(r.programadoPara); TextButton(onClick={ejecutar { val nuevo=api.actualizar(r.id,RecordatorioEntrada(r.titulo,r.mensaje,if(r.activo) r.programadoPara else fecha(System.currentTimeMillis()+300000),!r.activo)); alarma(context,nuevo); cargar() }},enabled=!busy){Text(if(r.activo) "Desactivar" else "Reactivar en 5 minutos")}; TextButton(onClick={ejecutar { api.eliminar(r.id); alarma(context,r,true); cargar() }},enabled=!busy){Text("Eliminar")} } } } } }
 }
 }
}
