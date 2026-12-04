package fri.emp.matchpointmobileapp.ui.screens

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun RegisterScreen(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    Text(
        text = "register"
    )
    Button(
        onClick = onLoginClick,

    ) {
        Text(
            text = "login"
        )
    }
}