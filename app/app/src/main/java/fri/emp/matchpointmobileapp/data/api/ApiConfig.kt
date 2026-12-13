package fri.emp.matchpointmobileapp.data.api

object ApiConfig {
    const val BASE_URL = "http://10.0.2.2:8000/"
    const val LOGOUT_PATH = "api/odjava/"
    const val REGISTER_PATH = "api/registracija/"


    const val TOKEN_PATH = "api/token/"
    const val TOKEN_REFRESH_PATH = "api/token/refresh/"

    const val TOKEN_REFRESH_URL =
        "${BASE_URL}${TOKEN_REFRESH_PATH}"
}
