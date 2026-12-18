package fri.emp.matchpointmobileapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import fri.emp.matchpointmobileapp.ui.theme.MatchPointMobileAppTheme
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import fri.emp.matchpointmobileapp.data.AuthRepository
import fri.emp.matchpointmobileapp.data.TokenStorage
import fri.emp.matchpointmobileapp.data.api.LoginRequest
import fri.emp.matchpointmobileapp.data.api.OdjavaRequest
import fri.emp.matchpointmobileapp.data.api.RetrofitClient
import fri.emp.matchpointmobileapp.ui.screens.AboutUserScreen
import fri.emp.matchpointmobileapp.ui.screens.LoginScreen
import fri.emp.matchpointmobileapp.ui.screens.RegisterScreen
import fri.emp.matchpointmobileapp.ui.screens.TerminiScreen
import fri.emp.matchpointmobileapp.ui.screens.WelcomeScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

import retrofit2.HttpException
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import fri.emp.matchpointmobileapp.data.api.UporabnikResponse
import fri.emp.matchpointmobileapp.ui.screens.MainScreen
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        RetrofitClient.initialize(applicationContext)

        setContent {
            MatchPointMobileAppTheme {

                //ustvarimo shrambo za zetone v keystore od androida
                val tokenStorage = remember { TokenStorage(applicationContext) }

                //ob zagonu prebermo shranjena žetona
                var accessToken by remember { mutableStateOf(tokenStorage.getAccessToken()) }
                var refreshToken by remember {mutableStateOf(tokenStorage.getRefreshToken())}


                // če žeton obstaja odpremo glavni zaslon
                var trenutniZaslon by remember{ mutableStateOf(if(accessToken != null) Screen.HOME else Screen.WELCOME) } //za navigacijo; prijavljen uporabnik začne na zaslonu Termini

                // za login
                var isLoading by remember { mutableStateOf(false) }
                var errorMessage by remember { mutableStateOf<String?>(null) } //loh ga ni


                val scope = rememberCoroutineScope()//za coroutine suspend funkcijo (ni
                // za funkcije zvezi z auth
                val authRepository = remember {
                    AuthRepository(tokenStorage)
                }


                //za uporabnika
                var uporabnik by remember { mutableStateOf<UporabnikResponse?>(null) }
                var nalaganjeUporabnika by remember { mutableStateOf(false) }

                var napakaUporabnika by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(accessToken) { //ko se spremeni se izvede api klic da dobi informacije o uporabniku
                    if (accessToken != null) {
                        nalaganjeUporabnika = true
                        napakaUporabnika = null

                        try {
                            uporabnik = authRepository.pridobiUporabnika() //poskusimo dobiti uporabnika
                            trenutniZaslon = Screen.HOME
                        } catch (e: HttpException){
                            if (e.code() == 401) {
                                tokenStorage.clearTokens()
                                accessToken = null
                                refreshToken = null
                                uporabnik = null
                                trenutniZaslon = Screen.WELCOME
                            } else {
                                napakaUporabnika = "Napaka strežnika: ${e.code()}"
                            }
                        } catch (e: IOException) {
                            napakaUporabnika = "Povezava s strežnikom ni mogoča."

                        } finally {
                            nalaganjeUporabnika = false
                        }
                    } else {
                        uporabnik = null
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when(trenutniZaslon) {
                        Screen.WELCOME -> WelcomeScreen(
                            onLoginClick = {trenutniZaslon = Screen.LOGIN},
                            onRegisterClick = {trenutniZaslon = Screen.REGISTER}
                        )
                        Screen.LOGIN -> LoginScreen(
                            onLoginClick = {username, password ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = null

                                    try {
                                        authRepository.prijava(username, password)
                                        accessToken = tokenStorage.getAccessToken()
                                        refreshToken = tokenStorage.getRefreshToken()

                                        trenutniZaslon = Screen.HOME // po prijavi odpremo mrežo terminov
                                    } catch (e: HttpException) {
                                        errorMessage = when(e.code()) {
                                            401 -> "Napačno uporabniško ime ali geslo."
                                            else -> "Napaka strežnika: ${e.code()}"
                                        }
                                    } catch (e: IOException) {
                                        errorMessage = "Povezava s strežnikom ni mogoča"
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            onRegisterClick = {trenutniZaslon = Screen.REGISTER},
                            isLoading = isLoading,
                            errorMessage = errorMessage
                        )
                        Screen.REGISTER -> RegisterScreen(
                            onLoginClick = {trenutniZaslon = Screen.LOGIN},
                            onRegisterClick = {username, email, telefon, password, password2 ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = null
                                    try {
                                        authRepository.registracija(
                                            username,
                                            email,
                                            telefon,
                                            password,
                                            password2
                                        )
                                        //te da na prijavo
                                        trenutniZaslon = Screen.LOGIN

                                    } catch (e: HttpException) {
                                        errorMessage = "Registracija ni uspela. Preverite podatke"
                                    } catch (e : IOException) {
                                        errorMessage = "Povezava s strežnikom ni mogoča."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            isLoading = isLoading,
                            errorMessage = errorMessage
                        )
                        //ko pride v aplikacijo
                        Screen.HOME -> {
                            if (uporabnik != null) {
                                MainScreen (
                                    uporabnik = uporabnik!!,
                                    onLogoutClick = {
                                        scope.launch {
                                            authRepository.odjava()

                                            accessToken = null
                                            refreshToken = null
                                            uporabnik = null
                                            trenutniZaslon = Screen.WELCOME
                                        }
                                    },
                                    onProstTerminClick = { igrisceId, datum, ura ->
                                        // TODO (US-03): odpri zaslon za novo rezervacijo
                                        Toast.makeText(
                                            applicationContext,
                                            "Izbran termin: igrišče $igrisceId, $datum ob $ura",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            } else if (nalaganjeUporabnika) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            } else{
                                Text(
                                    text = napakaUporabnika ?: "Pridobivanje podatkov uporabnika ni uspelo."
                                )
                            }
                            }


                    }
                }
            }
        }
    }
}





@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MatchPointMobileAppTheme {
        Greeting("Android")
    }
}