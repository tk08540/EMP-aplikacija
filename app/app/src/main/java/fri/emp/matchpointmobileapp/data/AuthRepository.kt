package fri.emp.matchpointmobileapp.data

import fri.emp.matchpointmobileapp.Screen
import fri.emp.matchpointmobileapp.data.api.LoginRequest
import fri.emp.matchpointmobileapp.data.api.OdjavaRequest
import fri.emp.matchpointmobileapp.data.api.RegistracijaRequest
import fri.emp.matchpointmobileapp.data.api.RetrofitClient
import fri.emp.matchpointmobileapp.data.api.UporabnikResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okio.IOException
import retrofit2.HttpException
import retrofit2.http.Body

class AuthRepository(
    private val tokenStorage: TokenStorage
) {

    suspend fun prijava(
        username: String,
        password: String
    ){
        val odgovor = RetrofitClient.api.prijava(
            LoginRequest(
                username = username,
                password = password
            )
        )
        // Shranimo žetona v napravo
        tokenStorage.saveTokens(
            odgovor.access,
            odgovor.refresh
        )

    }


    suspend fun odjava() {
            try {
                val refresh = tokenStorage.getRefreshToken()
                if (refresh != null) {
                    RetrofitClient.api.odjava(
                        OdjavaRequest(refresh)
                    )
                }
            } catch (e: Exception) {
                // tudi če strežnik ni dosegljiv, uporabnika lokalno odjavimo
            } finally {
                tokenStorage.clearTokens()

            }
        }

    suspend fun registracija(
        username: String,
        email: String,
        telefon: String,
        password: String,
        password2: String
    ) {
        RetrofitClient.api.registracija(
            RegistracijaRequest(
                username = username,
                email = email,
                telefon = telefon,
                password = password,
                password2 = password2
            )
        )
    }

    suspend fun pridobiUporabnika(): UporabnikResponse {
        return RetrofitClient.api.pridobiUporabnika()
    }
}