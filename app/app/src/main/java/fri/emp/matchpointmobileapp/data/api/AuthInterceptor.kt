package fri.emp.matchpointmobileapp.data.api

import fri.emp.matchpointmobileapp.data.TokenStorage
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import org.json.JSONObject
import java.io.IOException

//ta bo prestregal zahteve, dodajal access token
class AuthInterceptor(
    private val tokenStorage: TokenStorage
): Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val accessToken = tokenStorage.getAccessToken()

        //ce ga imamo ga vkljucimo
        val request = if (accessToken != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .build()
        } else {
            originalRequest
        }
        return chain.proceed(request)
    }
}
// gleda vse odggovore če bo vrnilo unauthorised pomeni da access token ni več veljaven, treba ga je osvežiti z refresh
class TokenAuthenticator(
    private val tokenStorage: TokenStorage
): Authenticator {

    //ločen ok httpclient, da ne pride do neskončne zanke
    private val refreshClient = OkHttpClient()

    override fun authenticate(route: Route?, response: Response): Request? {
        //preprečimo ponavljajoče poskuse osveževanja
        if (responseCount(response) >= 2) {
            return null
        }

        //prijava in osveževanje ne smeta sproziti novega osvezevanja
        val path = response.request.url.encodedPath

        if (path.endsWith(ApiConfig.TOKEN_PATH) || path.endsWith(ApiConfig.TOKEN_REFRESH_PATH)) {
            return null
        }
        val refreshToken = tokenStorage.getRefreshToken() ?: return null

        try {
            val json = JSONObject().put("refresh", refreshToken)
            val body = json.toString().toRequestBody(
                "application/json".toMediaType()
            )

            val refreshRequest = Request.Builder()
                .url(ApiConfig.TOKEN_REFRESH_URL)
                .post(body)
                .build()

            refreshClient.newCall(refreshRequest).execute().use { result ->
                if (!result.isSuccessful) {
                    //ce je zavrnjeno obstoječe zbrišemo
                    if (result.code == 400 || result.code == 401) {
                        tokenStorage.clearTokens()
                    }
                    return null
                }

                val responseBody = result.body?.string() ?: return null

                val responseJson = JSONObject(responseBody)

                val newAccessToken = responseJson.optString("access")
                if (newAccessToken.isBlank()) return null

                //ce streznik vrne nov refresh token ga shranimo
                val newRefreshToken = responseJson.optString("refresh")
                    .takeIf { it.isNotBlank() } ?: refreshToken

                tokenStorage.saveTokens(
                    newAccessToken,
                    newRefreshToken
                )

                //ponovimo prvo zahtevo z novim access toknom
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccessToken")
                    .build()
            }
        } catch (e: IOException) {
            return null
        }

    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var priorResponse = response.priorResponse

        while (priorResponse != null) {
            result++
            priorResponse = priorResponse.priorResponse

        }
        return result
    }
}