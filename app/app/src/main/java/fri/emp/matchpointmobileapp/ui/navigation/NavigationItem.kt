package fri.emp.matchpointmobileapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.ui.graphics.vector.ImageVector

enum class NavigationItem(
    val title: String,
    val icon: ImageVector
) {
    TERMINI("Termini", Icons.Default.SportsTennis), // mreža prostih in zasedenih terminov (US-02)
    REZERVACIJE("Rezervacije", Icons.Default.CalendarMonth),
    TRENER("Trener", Icons.Default.Sports),
    ADMIN("Administracija", Icons.Default.AdminPanelSettings),
    UPORABNIK("O meni", Icons.Default.Person)
}