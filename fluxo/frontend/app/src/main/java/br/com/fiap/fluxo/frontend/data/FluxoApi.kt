package br.com.fiap.fluxo.frontend.data

import android.content.Context
import br.com.fiap.fluxo.frontend.BuildConfig
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface FluxoApi {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<UsuarioDto>

    @GET("api/unidades")
    suspend fun listUnits(): Response<List<UnidadeDto>>

    @GET("api/unidades/{id}/ocupacao")
    suspend fun getOccupancy(@Path("id") unitId: Int): Response<OcupacaoDto>

    @POST("api/atendimentos")
    suspend fun createTicket(@Body request: Map<String, Int>): Response<AtendimentoCriadoDto>

    @GET("api/atendimentos/minhas-senhas")
    suspend fun myTickets(): Response<List<AtendimentoCriadoDto>>

    @GET("api/atendimentos/{id}")
    suspend fun getTicket(@Path("id") id: Int): Response<AtendimentoDto>

    @DELETE("api/atendimentos/{id}")
    suspend fun cancelTicket(@Path("id") id: Int): Response<Unit>

    @POST("api/atendimentos/{id}/chamar")
    suspend fun callTicket(@Path("id") id: Int): Response<AtendimentoCriadoDto>

    @PUT("api/atendimentos/{id}/finalizar")
    suspend fun finishTicket(@Path("id") id: Int): Response<AtendimentoCriadoDto>
}

class SecureTokenStore(context: Context) {
    private val preferences by lazy {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context.applicationContext,
            "fluxo_secure_preferences",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun read(): String? = preferences.getString(TOKEN_KEY, null)

    fun readProfile(): String? = preferences.getString(PROFILE_KEY, null)

    fun save(token: String, profile: String) {
        preferences.edit().putString(TOKEN_KEY, token).putString(PROFILE_KEY, profile).apply()
    }

    fun clear() {
        preferences.edit().remove(TOKEN_KEY).remove(PROFILE_KEY).apply()
    }

    private companion object {
        const val TOKEN_KEY = "jwt"
        const val PROFILE_KEY = "profile"
    }
}

object FluxoApiClient {
    private const val BASE_URL = BuildConfig.API_BASE_URL

    @Volatile
    private var instance: FluxoApi? = null

    fun get(context: Context): FluxoApi {
        return instance ?: synchronized(this) {
            instance ?: create(context.applicationContext).also { instance = it }
        }
    }

    private fun create(context: Context): FluxoApi {
        val tokenStore = SecureTokenStore(context)
        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder().apply {
                tokenStore.read()?.let { header("Authorization", "Bearer $it") }
            }.build()
            chain.proceed(request)
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FluxoApi::class.java)
    }
}
