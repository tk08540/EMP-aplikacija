package fri.emp.matchpointmobileapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import fri.emp.matchpointmobileapp.data.api.UporabnikResponse
import fri.emp.matchpointmobileapp.ui.components.MatchPointTopBar
import fri.emp.matchpointmobileapp.ui.components.BottomNavigationBar
import fri.emp.matchpointmobileapp.ui.navigation.NavigationItem

@Composable
fun MainScreen(
    uporabnik: UporabnikResponse,
    onLogoutClick: () -> Unit,
    onProstTerminClick: (Int, String, String) -> Unit
) {
    var izbranZavihek by remember {mutableStateOf(NavigationItem.TERMINI) }

    Scaffold(
        topBar = {MatchPointTopBar()},
        bottomBar = {BottomNavigationBar(
            selectedItem = izbranZavihek,
            onItemSelected = {izbranZavihek = it}, //se spreminja
            uporabnikovaVloga = uporabnik.role

        )}
    ) {notranjiOdmik ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(notranjiOdmik)
        ) {
            when (izbranZavihek) {
                NavigationItem.TERMINI -> {
                    TerminiScreen(
                        onOdjavaClick = onLogoutClick,
                        onProstTerminClick = onProstTerminClick
                    )
                }
                NavigationItem.REZERVACIJE -> {
                    Text("Tukaj bodo prikazane tvoje rezervacije.")
                }

                NavigationItem.UPORABNIK -> {
                    AboutUserScreen(
                        onLogoutClick = onLogoutClick
                    )
                }

                NavigationItem.TRENER -> {
                    Text("Tukaj bodo trenerjeve funkcionalnosti.")
                }

                NavigationItem.ADMIN -> {
                    Text("Tukaj bodo administrativne funkcionalnosti.")
                }
            }
        }
    }
}