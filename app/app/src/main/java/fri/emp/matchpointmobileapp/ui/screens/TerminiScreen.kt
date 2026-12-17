package fri.emp.matchpointmobileapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fri.emp.matchpointmobileapp.data.MrezaTerminov
import fri.emp.matchpointmobileapp.data.StanjeTermina
import fri.emp.matchpointmobileapp.data.TerminiRepository
import fri.emp.matchpointmobileapp.ui.theme.Dimens
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale

// Barve in oznake stanj, iste barve kot v spletni aplikaciji (base.html)
private data class Videz(val oznaka: String, val ozadje: Color, val pika: Color)

private fun videz(stanje: StanjeTermina): Videz = when (stanje) {
    StanjeTermina.PROSTO -> Videz("Prosto", Color(0xFFD1F5D3), Color(0xFF28A745))
    StanjeTermina.ZASEDENO -> Videz("Zasedeno", Color(0xFFFDE8E8), Color(0xFFDC3545))
    StanjeTermina.MOJE -> Videz("Moje", Color(0xFFDBEAFE), Color(0xFF3B82F6))
    StanjeTermina.CAKAJOCA -> Videz("Čaka", Color(0xFFFFF3CD), Color(0xFFF59E0B))
    StanjeTermina.PRETEKLOST -> Videz("—", Color(0xFFE9ECEF), Color(0xFFADB5BD))
}

// za prikaz dni na traku: "2026-12-18" -> "pet" in "18. 12."
private val SLOVENSKO = Locale.forLanguageTag("sl")
private val VHOD = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
private val DAN_V_TEDNU = SimpleDateFormat("EEE", SLOVENSKO)
private val DAN_MESEC = SimpleDateFormat("d. M.", SLOVENSKO)

/**
 * Zaslon Termini (US-02): trak 14 dni, legenda in mreža igrišč × ur (8.00–21.00).
 * Stanje (izbrani dan, naložena mreža, napaka) hrani ta zaslon sam,
 * MainActivity mu poda samo, kaj naj stori ob odjavi in ob izbiri prostega termina.
 */
@Composable
fun TerminiScreen(
    onOdjavaClick: () -> Unit,
    onProstTerminClick: (igrisceId: Int, datum: String, ura: String) -> Unit
) {
    val repository = remember { TerminiRepository() }
    val dnevi = remember { TerminiRepository.naslednjiDnevi() }

    var izbraniDatum by remember { mutableStateOf(dnevi.first()) }
    var mreza by remember { mutableStateOf<MrezaTerminov?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // ob kliku na »Poskusi znova« povečamo števec, da se LaunchedEffect ponovno zažene
    var poskus by remember { mutableIntStateOf(0) }

    // LaunchedEffect se zažene ob prvem prikazu in vsakič, ko se spremeni izbrani dan ali poskus
    LaunchedEffect(izbraniDatum, poskus) {
        isLoading = true
        errorMessage = null
        try {
            mreza = repository.mreza(izbraniDatum)
        } catch (e: HttpException) {
            mreza = null
            errorMessage = when (e.code()) {
                // TokenAuthenticator je že poskusil osvežiti žeton, a ni uspel
                401 -> "Seja je potekla, prijavi se znova."
                else -> "Napaka strežnika: ${e.code()}"
            }
        } catch (e: IOException) {
            mreza = null
            errorMessage = "Ni povezave s strežnikom."
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding() // da vsebina ni pod statusno vrstico (enableEdgeToEdge)
    ) {
        // naslov in odjava
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.paddingMedium, vertical = Dimens.paddingSmall)
        ) {
            Text(
                text = "Termini",
                fontSize = Dimens.textLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onOdjavaClick) {
                Text("Odjava")
            }
        }

        TrakDni(
            dnevi = dnevi,
            izbran = izbraniDatum,
            onIzberi = { izbraniDatum = it }
        )
        Legenda()

        val trenutnaMreza = mreza
        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            errorMessage != null -> Napaka(
                sporocilo = errorMessage ?: "",
                onPonovi = { poskus++ }
            )
            trenutnaMreza != null -> Mreza(
                mreza = trenutnaMreza,
                onProstTermin = { igrisceId, ura -> onProstTerminClick(igrisceId, izbraniDatum, ura) }
            )
        }
    }
}

// vodoravni trak dni, izbrani dan je označen
@Composable
private fun TrakDni(dnevi: List<String>, izbran: String, onIzberi: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = Dimens.paddingMedium),
        horizontalArrangement = Arrangement.spacedBy(Dimens.paddingSmall)
    ) {
        items(dnevi) { dan ->
            val datum = VHOD.parse(dan)!!
            FilterChip(
                selected = dan == izbran,
                onClick = { onIzberi(dan) },
                label = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(DAN_V_TEDNU.format(datum), fontSize = Dimens.textSmall)
                        Text(DAN_MESEC.format(datum), fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

// legenda barv; če ni dovolj prostora, se vodoravno pomika
@Composable
private fun Legenda() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.paddingMedium),
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Dimens.paddingMedium, vertical = Dimens.paddingSmall)
    ) {
        StanjeTermina.entries.forEach { stanje ->
            val v = videz(stanje)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(10.dp)
                        .background(v.pika, CircleShape)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (stanje == StanjeTermina.PRETEKLOST) "Preteklost" else v.oznaka,
                    fontSize = Dimens.textSmall
                )
            }
        }
    }
}

// mreža: v stolpcih igrišča, v vrsticah ure
@Composable
private fun Mreza(mreza: MrezaTerminov, onProstTermin: (Int, String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.paddingSmall)
    ) {
        // glava: prazen prostor nad stolpcem ur, nato imena igrišč
        Row(Modifier.padding(vertical = 4.dp)) {
            Spacer(Modifier.width(52.dp))
            mreza.igrisca.forEach { igrisce ->
                Text(
                    text = igrisce.ime,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = Dimens.textSmall,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (mreza.igrisca.isEmpty()) {
            Text("Ni aktivnih igrišč.", modifier = Modifier.padding(Dimens.paddingMedium))
        }

        // ena vrstica za vsako uro
        mreza.vrstice.forEach { vrstica ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(vrstica.ura, fontSize = Dimens.textSmall, modifier = Modifier.width(52.dp))
                // stanja so v istem vrstnem redu kot igrišča, zato ju združimo z zip
                mreza.igrisca.zip(vrstica.stanja).forEach { (igrisce, stanje) ->
                    Celica(
                        stanje = stanje,
                        onKlik = { onProstTermin(igrisce.id, vrstica.ura) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(Modifier.height(Dimens.paddingMedium))
    }
}

// ena celica; klikniti je mogoče samo proste termine
@Composable
private fun Celica(stanje: StanjeTermina, onKlik: () -> Unit, modifier: Modifier = Modifier) {
    val v = videz(stanje)
    val oblika = RoundedCornerShape(6.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .padding(2.dp)
            .height(Dimens.buttonHeight) // 48 dp, dovolj velika za dotik
            .background(v.ozadje, oblika)
            .border(1.dp, v.pika.copy(alpha = 0.4f), oblika)
            .then(if (stanje == StanjeTermina.PROSTO) Modifier.clickable(onClick = onKlik) else Modifier)
    ) {
        // poleg barve tudi besedilo, da je stanje jasno tudi brez razločevanja barv
        Text(v.oznaka, fontSize = Dimens.textSmall, color = Color(0xFF333333))
    }
}

// sporočilo o napaki z gumbom za ponovni poskus
@Composable
private fun Napaka(sporocilo: String, onPonovi: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.paddingLarge)
    ) {
        Text(sporocilo, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(Dimens.paddingMedium))
        Button(
            onClick = onPonovi,
            modifier = Modifier
                .fillMaxWidth(Dimens.buttonWidth)
                .height(Dimens.buttonHeight)
        ) {
            Text("Poskusi znova")
        }
    }
}
