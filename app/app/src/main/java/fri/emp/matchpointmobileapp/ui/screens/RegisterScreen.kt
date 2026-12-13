package fri.emp.matchpointmobileapp.ui.screens

import android.R
import android.widget.TextClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import fri.emp.matchpointmobileapp.ui.theme.Dimens
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun RegisterScreen(
    onRegisterClick: (String, String, String, String, String) -> Unit,
    onLoginClick: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?

) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefon by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var password2 by remember { mutableStateOf("") }
    var gesloVidno1 by remember { mutableStateOf(false) }
    var gesloVidno2 by remember { mutableStateOf(false) }

    var localError by remember { mutableStateOf<String?>(null) }
    var gesloIzgubiloFokus by remember {
        mutableStateOf(false)
    }
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(Dimens.paddingMedium)
    ) {
        Text(
            text = "Registracija",
            fontSize = Dimens.heading
        )
        Spacer(modifier = Modifier.height(Dimens.paddingXXl))

        OutlinedTextField(
            value = username,
            onValueChange = {username = it},
            label = {Text("Uporabniško ime")},
            singleLine = true
        )

        OutlinedTextField(
            value = email,
            onValueChange = {email = it},
            label = {Text("E-pošta")},
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            )
        )
        OutlinedTextField(
            value = telefon,
            onValueChange = {telefon = it},
            label = {Text("Telefonska številka")},
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            )
        )


        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it

                localError =
                    if (gesloIzgubiloFokus && it.isNotEmpty() && it.length < 8) {
                        "Geslo mora vsebovati vsaj 8 znakov."
                    } else {
                        null
                    }
            },
            label = { Text("Geslo") },
            singleLine = true,
            isError = gesloIzgubiloFokus &&
                    password.isNotEmpty() &&
                    password.length < 8,
            modifier = Modifier.onFocusChanged { focusState ->
                if (!focusState.isFocused) {
                    gesloIzgubiloFokus = true

                    localError = if (password.isNotEmpty() && password.length < 8) {
                            "Geslo mora vsebovati vsaj 8 znakov."
                        } else {
                            null
                        }
                }
            },
            visualTransformation =
                if (gesloVidno1) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
            trailingIcon = {
                IconButton(
                    onClick = {
                        gesloVidno1 = !gesloVidno1
                    }
                ) {
                    Icon(
                        imageVector =
                            if (gesloVidno1) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                        contentDescription =
                            if (gesloVidno1) {
                                "Skrij geslo"
                            } else {
                                "Prikaži geslo"
                            }
                    )
                }
            }
        )
        Text(
            text = """
        Geslo mora:
        • vsebovati vsaj 8 znakov
        • ne sme biti pogosto uporabljeno
        • ne sme vsebovati samo številk
        • ne sme biti preveč podobno osebnim podatkom
    """.trimIndent(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = password2,
            onValueChange = {password2 = it},
            label = {Text("Ponovi geslo")},
            singleLine = true,
            visualTransformation =  if (gesloVidno2) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(
                    onClick = {gesloVidno2 = !gesloVidno2}
                ) {
                    Icon(
                        imageVector = if (gesloVidno2) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                        contentDescription = if (gesloVidno2) {
                            "Skrij geslo"
                        } else {
                            "Prikaži geslo"
                        }
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(Dimens.paddingMedium))
        if (localError != null) {
            Text(
                text = localError!!,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }


        Button(
            onClick = {
                if (password.length < 8) {
                    localError = "Geslo mora vsebovati vsaj 8 znakov."
                }else if (password != password2) {
                    localError = "Gesli se ne ujemata."
                } else {
                    localError = null
                    onRegisterClick(
                        username,
                        email,
                        telefon,
                        password,
                        password2
                    )
                }
                      },
            enabled = username.isNotBlank() &&
                    email.isNotBlank() &&
                    telefon.isNotBlank() &&
                    password.isNotBlank() &&
                    password2.isNotBlank() &&
                    !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth(Dimens.buttonWidth)
                .height(Dimens.buttonHeight)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Registracija")
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Že imaš račun?")
            TextButton(
                onClick = onLoginClick,
            ) {
                Text("Prijavi se")
            }
        }
    }


}