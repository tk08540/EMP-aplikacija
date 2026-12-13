package fri.emp.matchpointmobileapp.ui.screens

import android.text.TextUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import fri.emp.matchpointmobileapp.ui.theme.Dimens
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun LoginScreen(
    onLoginClick: (String, String) -> Unit,
    onRegisterClick: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?
) {
    //
    var username by remember { mutableStateOf("") }
    var password by remember {mutableStateOf("")}

    //za skrivanje gesla
    var gesloVidno by remember {mutableStateOf(false)}

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.paddingLarge)
    ) {
        Text(
            text = "Prijava",
            fontSize = Dimens.heading
        )
        Spacer(modifier = Modifier.height(Dimens.paddingXXl))

        OutlinedTextField(
            value = username,
            onValueChange = {username = it},
            label = {Text("Uporabniško ime")},
            singleLine = true
        )
        Spacer(modifier = Modifier.height(Dimens.paddingMedium))

        OutlinedTextField(
            value = password,
            onValueChange = {password = it},
            label = {Text("Geslo")},
            singleLine = true,
            visualTransformation =  if (gesloVidno) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(
                    onClick = {gesloVidno = !gesloVidno}
                ) {
                    Icon(
                        imageVector = if (gesloVidno) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                        contentDescription = if (gesloVidno) {
                            "Skrij geslo"
                        } else {
                            "Prikaži geslo"
                        }
                    )
                }
            }


        )

        Spacer(modifier = Modifier.height(Dimens.paddingLarge))

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(modifier = Modifier.height(Dimens.paddingSmall))
        Button(
            onClick = {onLoginClick(username, password)},
            enabled = username.isNotBlank() && password.isNotBlank() && !isLoading,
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
                Text("Prijava")
            }
        }


        Spacer(modifier = Modifier.height(Dimens.paddingSmall))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Še nimaš računa ?")
            TextButton(
                onClick = onRegisterClick,
            ) {
                Text("Registriraj se")
            }
        }
    }


}