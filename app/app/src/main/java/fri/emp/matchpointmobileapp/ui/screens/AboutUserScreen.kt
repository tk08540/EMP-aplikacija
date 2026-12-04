package fri.emp.matchpointmobileapp.ui.screens


import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment

@Composable
fun AboutUserScreen(
    onLogoutClick: ()-> Unit
){
    Column(
        horizontalAlignment = Alignment.Start
    ) {
        Button(
            onClick = onLogoutClick
        ) {
            Text(
                text = "odjava"
            )
        }
    }
}