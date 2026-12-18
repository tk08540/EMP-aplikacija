package fri.emp.matchpointmobileapp.ui.components

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import fri.emp.matchpointmobileapp.ui.navigation.NavigationItem

@Composable
fun BottomNavigationBar(
    selectedItem: NavigationItem,
    onItemSelected: (NavigationItem) -> Unit,
    uporabnikovaVloga: String
) {
    val items = when (uporabnikovaVloga) {
        "trener" -> listOf(
            NavigationItem.TERMINI,
            NavigationItem.REZERVACIJE,
            NavigationItem.TRENER,
            NavigationItem.UPORABNIK
        )
        "administrator" -> listOf(
            NavigationItem.TERMINI,
            NavigationItem.REZERVACIJE,
            NavigationItem.ADMIN,
            NavigationItem.UPORABNIK
        )
        else -> listOf(
            NavigationItem.TERMINI,
            NavigationItem.REZERVACIJE,
            NavigationItem.UPORABNIK
        )

    }

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = selectedItem == item,
                onClick = {onItemSelected(item)},
                icon  = {
                    Icon(
                    imageVector = item.icon,
                    contentDescription = item.title
                )},
                label = {Text(item.title)}
            )
        }
    }
}