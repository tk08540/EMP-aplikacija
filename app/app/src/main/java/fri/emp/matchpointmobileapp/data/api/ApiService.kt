package fri.emp.matchpointmobileapp.data.api


import android.content.Context
import fri.emp.matchpointmobileapp.data.TokenStorage
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import retrofit2.http.Body
import retrofit2.http.POST

//prijava
//podatki ki jih posiljamo
data class LoginRequest(
    val username: String,
    val password:String
)

//odgovor
data class LoginResponse(
    val access: String,
    val refresh: String
)
//odjava
//zahteva
data class OdjavaRequest(
    val refresh: String
)


interface ApiService {
    //definiramo kere funkcije naj retrofit klient uporablja
    @POST(ApiConfig.TOKEN_PATH)
    suspend fun prijava( //ne blokira glavne niti suspend
        @Body zahteva: LoginRequest //v telesu
    ): LoginResponse


    @POST(ApiConfig.LOGOUT_PATH)
    suspend fun odjava(
        @Body zahteva: OdjavaRequest
    ): Response<Unit> //ze pretvorjeni objekti  retrofit2.response

}
//retro fit povezava z streznikom
object RetrofitClient{


    lateinit var api: ApiService
        private set

    fun initialize(context: Context) {
        val tokenStorage = TokenStorage(context.applicationContext)

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStorage))
            .authenticator(TokenAuthenticator(tokenStorage))
            .build()

        api = Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

}


