package fri.emp.matchpointmobileapp.ui.screens

import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fri.emp.matchpointmobileapp.ui.theme.Dimens

//to bo uvoden del da izbereš prijavo ali registracijo
@Composable
fun WelcomeScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.paddingLarge)
    ) {
        Text(
            text = "MatchPoint",
            fontSize = Dimens.heading,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(Dimens.paddingMedium))

        Text(
            text = "Dobrodošli v aplikaciji MatchPoint!"
        )

        Spacer(modifier = Modifier.height(Dimens.paddingXXl))
        Spacer(modifier = Modifier.height(Dimens.paddingXXl))


        Button(
            onClick = onLoginClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .height(Dimens.buttonHeight)
                .fillMaxWidth(Dimens.buttonWidth)
        ) {
            Text("Prijava")
        }

        Spacer(modifier = Modifier.height(Dimens.paddingLarge))
        Button(
            onClick = onRegisterClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            modifier = Modifier
                .height(Dimens.buttonHeight)
                .fillMaxWidth(Dimens.buttonWidth),
        ) {
            Text("Registracija")
        }
    }
}