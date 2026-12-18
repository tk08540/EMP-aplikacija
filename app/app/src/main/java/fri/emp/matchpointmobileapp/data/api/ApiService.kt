package fri.emp.matchpointmobileapp.data.api


import android.content.Context
import fri.emp.matchpointmobileapp.data.TokenStorage
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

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

//registracija
//zahteva
data class RegistracijaRequest(
    val username: String,
    val email: String,
    val telefon: String,
    val password: String,
    val password2: String
)
//odgovor
data class RegistracijaResponse(
    val username: String,
    val email: String,
    val telefon: String
)

data class UporabnikResponse(
    val id: Int,
    val username: String,
    val email: String,
    val telefon: String,
    val role: String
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

    // ---------- Termini (US-02) ----------
    // Razredi IgrisceDto in RezervacijaDto so v TerminiModeli.kt

    // vsa aktivna igrišča
    @GET("api/igrisca/")
    suspend fun igrisca(): List<IgrisceDto>

    // aktivne rezervacije (potrjene in čakajoče) vseh uporabnikov na izbrani dan, datum = "2026-12-18"
    @GET("api/rezervacije/")
    suspend fun rezervacije(@Query("datum") datum: String): List<RezervacijaDto>

    // vse rezervacije prijavljenega uporabnika (za oznako »Moje« v mreži)
    @GET("api/moje-rezervacije/")
    suspend fun mojeRezervacije(): List<RezervacijaDto>
    //za registracijo
    @POST(ApiConfig.REGISTER_PATH)
    suspend fun registracija(
        @Body zahteva: RegistracijaRequest
    ): RegistracijaResponse

    @GET("api/uporabnik/")
    suspend fun pridobiUporabnika(): UporabnikResponse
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


