package com.example.artesaniasaleo.data.remote

import com.example.artesaniasaleo.data.model.AccesoDTO
import com.example.artesaniasaleo.data.model.CategoriaDTO
import com.example.artesaniasaleo.data.model.CompraDTO
import com.example.artesaniasaleo.data.model.EstadisticaDTO
import com.example.artesaniasaleo.data.model.EstadoDTO
import com.example.artesaniasaleo.data.model.LoginDTO
import com.example.artesaniasaleo.data.model.PedidoDTO
import com.example.artesaniasaleo.data.model.PerfilDTO
import com.example.artesaniasaleo.data.model.ProductoDTO
import com.example.artesaniasaleo.data.model.ProductoEnvioDTO
import com.example.artesaniasaleo.data.model.RecuperarDTO
import com.example.artesaniasaleo.data.model.RegistroDTO
import com.example.artesaniasaleo.data.model.RespuestaDTO
import com.example.artesaniasaleo.data.model.SesionDTO
import com.example.artesaniasaleo.data.model.UsuarioDTO
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Esta interfaz define los endpoints HTTP del backend (Guía 14). Retrofit escribe la implementación.
// Es el "espejo" de los @RestController de Spring Boot: allá @GetMapping("/producto"), acá @GET("producto").
//   @Body   -> el objeto se envía como JSON            (@RequestBody en Spring)
//   @Path   -> reemplaza {id} en la ruta                (@PathVariable)
//   @Query  -> agrega ?nombre=valor a la URL            (@RequestParam)
//   @Header -> encabezado de la petición. "Authorization: Bearer <token>" identifica al usuario
// Todas son suspend: se llaman desde una corrutina y no congelan la pantalla.
interface ApiService {

    // ---------- Usuarios ----------

    @POST("usuario/login")
    suspend fun login(@Body datos: LoginDTO): RespuestaDTO<SesionDTO>

    @POST("usuario")
    suspend fun registrar(@Body datos: RegistroDTO): RespuestaDTO<UsuarioDTO>

    @GET("usuario/disponible")
    suspend fun correoDisponible(@Query("correo") correo: String): RespuestaDTO<Boolean>

    @POST("usuario/recuperar")
    suspend fun recuperarContrasena(@Body datos: RecuperarDTO): RespuestaDTO<Any>

    @GET("usuario/{id}")
    suspend fun obtenerUsuario(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int
    ): RespuestaDTO<UsuarioDTO>

    @PUT("usuario/{id}")
    suspend fun actualizarPerfil(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int,
        @Body datos: PerfilDTO
    ): RespuestaDTO<UsuarioDTO>

    // Solo admin
    @GET("usuario")
    suspend fun listarUsuarios(@Header("Authorization") autorizacion: String): RespuestaDTO<List<UsuarioDTO>>

    // Solo admin (CU-39)
    @PUT("usuario/{id}/acceso")
    suspend fun cambiarAcceso(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int,
        @Body datos: AccesoDTO
    ): RespuestaDTO<UsuarioDTO>

    // ---------- Categorías ----------

    @GET("categoria")
    suspend fun listarCategorias(): RespuestaDTO<List<CategoriaDTO>>

    @POST("categoria")
    suspend fun crearCategoria(
        @Header("Authorization") autorizacion: String,
        @Body datos: CategoriaDTO
    ): RespuestaDTO<CategoriaDTO>

    @PUT("categoria/{id}")
    suspend fun actualizarCategoria(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int,
        @Body datos: CategoriaDTO
    ): RespuestaDTO<CategoriaDTO>

    @DELETE("categoria/{id}")
    suspend fun eliminarCategoria(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int
    ): RespuestaDTO<Any>

    // ---------- Productos ----------

    // Público. Con el token de la administradora e incluirInactivos = true devuelve también los inactivos.
    // Un @Header en null no se envía
    @GET("producto")
    suspend fun listarProductos(
        @Header("Authorization") autorizacion: String?,
        @Query("incluirInactivos") incluirInactivos: Boolean
    ): RespuestaDTO<List<ProductoDTO>>

    @GET("producto/{id}")
    suspend fun obtenerProducto(@Path("id") id: Int): RespuestaDTO<ProductoDTO>

    @POST("producto")
    suspend fun crearProducto(
        @Header("Authorization") autorizacion: String,
        @Body datos: ProductoEnvioDTO
    ): RespuestaDTO<ProductoDTO>

    @PUT("producto/{id}")
    suspend fun actualizarProducto(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int,
        @Body datos: ProductoEnvioDTO
    ): RespuestaDTO<ProductoDTO>

    @DELETE("producto/{id}")
    suspend fun eliminarProducto(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int
    ): RespuestaDTO<Any>

    // @Multipart: la foto no viaja como JSON sino como archivo, en una "parte" llamada "archivo".
    // Devuelve la ruta de la foto en el backend ("/imagenes/abc.jpg")
    @Multipart
    @POST("imagen")
    suspend fun subirImagen(
        @Header("Authorization") autorizacion: String,
        @Part archivo: MultipartBody.Part
    ): RespuestaDTO<String>

    // ---------- Pedidos ----------

    @POST("pedido")
    suspend fun crearPedido(
        @Header("Authorization") autorizacion: String,
        @Body datos: CompraDTO
    ): RespuestaDTO<PedidoDTO>

    @GET("pedido/mis-pedidos")
    suspend fun listarMisPedidos(@Header("Authorization") autorizacion: String): RespuestaDTO<List<PedidoDTO>>

    // Solo admin
    @GET("pedido")
    suspend fun listarPedidos(@Header("Authorization") autorizacion: String): RespuestaDTO<List<PedidoDTO>>

    // Solo admin
    @PUT("pedido/{id}/estado")
    suspend fun cambiarEstadoPedido(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int,
        @Body datos: EstadoDTO
    ): RespuestaDTO<PedidoDTO>

    // ---------- Resumen del administrador ----------

    // Público. Con el token de un admin el backend no la cuenta (un @Header en null no se envía)
    @POST("estadistica/visita")
    suspend fun registrarVisita(@Header("Authorization") autorizacion: String?): RespuestaDTO<Any>

    // Solo admin
    @GET("estadistica")
    suspend fun obtenerEstadisticas(@Header("Authorization") autorizacion: String): RespuestaDTO<List<EstadisticaDTO>>

    // Solo admin: borra los pedidos y regenera los datos de demostración
    @POST("estadistica/restaurar")
    suspend fun restaurarDemo(@Header("Authorization") autorizacion: String): RespuestaDTO<Any>
}
