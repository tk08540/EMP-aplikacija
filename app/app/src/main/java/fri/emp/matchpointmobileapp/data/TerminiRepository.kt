package fri.emp.matchpointmobileapp.data

import fri.emp.matchpointmobileapp.data.api.IgrisceDto
import fri.emp.matchpointmobileapp.data.api.RetrofitClient
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Stanje ene celice v mreži (igrišče ob določeni uri)
enum class StanjeTermina {
    PRETEKLOST, // termin se je že začel, ni ga mogoče izbrati
    PROSTO,
    MOJE,       // rezervacija prijavljenega uporabnika
    CAKAJOCA,   // rezervacija s trenerjem, ki je trener še ni potrdil
    ZASEDENO
}

// ena vrstica mreže: ura (npr. "10:00") in stanje za vsako igrišče (v istem vrstnem redu kot igrisca)
data class VrsticaMreze(
    val ura: String,
    val stanja: List<StanjeTermina>
)

// vse, kar zaslon Termini potrebuje za izris
data class MrezaTerminov(
    val igrisca: List<IgrisceDto>,
    val vrstice: List<VrsticaMreze>
)

// Prvi termin dneva se začne ob 8.00, zadnji ob 21.00 (traja do 22.00), kot v spletni aplikaciji
private val URE = (8..21).map { "%02d:00".format(Locale.ROOT, it) }

// Ne uporabljamo java.time (LocalDate), ker deluje šele od Androida 8 (minSdk je 24),
// zato za datume uporabljamo Calendar in SimpleDateFormat.
private val FORMAT_DATUMA = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)

class TerminiRepository {

    // Naloži mrežo terminov za izbran dan (datum v obliki "2026-12-18").
    // Napake (HttpException, IOException) ne ulovimo tu, ampak na zaslonu, kot pri prijavi v MainActivity.
    suspend fun mreza(datum: String): MrezaTerminov = coroutineScope {
        // vse tri zahteve pošljemo hkrati (async), da je nalaganje hitrejše
        val igriscaZahteva = async { RetrofitClient.api.igrisca() }
        val rezervacijeZahteva = async { RetrofitClient.api.rezervacije(datum) }
        val mojeZahteva = async { RetrofitClient.api.mojeRezervacije() }

        // await počaka na odgovor; igrišča razvrstimo po id, da je vrstni red stolpcev vedno enak
        val igrisca = igriscaZahteva.await().sortedBy { it.id }
        val rezervacije = rezervacijeZahteva.await()
        // id-ji mojih rezervacij, da vemo, katere celice označiti z »Moje«
        val mojeId = mojeZahteva.await().map { it.id }.toSet()

        val vrstice = URE.map { ura ->
            val stanja = igrisca.map { igrisce ->
                // rezervacija na tem igrišču, ki pokriva to uro (začetek <= ura < konec).
                // Ure primerjamo kot nize "HH:MM": ker imajo vodilne ničle, je vrstni red pravilen.
                val rez = rezervacije.firstOrNull {
                    it.igrisca == igrisce.id &&
                        it.uraZacetek.take(5) <= ura &&
                        ura < it.uraKonec.take(5)
                }
                when {
                    jePreteklost(datum, ura) -> StanjeTermina.PRETEKLOST
                    rez == null -> StanjeTermina.PROSTO
                    rez.id in mojeId -> StanjeTermina.MOJE
                    rez.status == "cakajoca" -> StanjeTermina.CAKAJOCA
                    else -> StanjeTermina.ZASEDENO
                }
            }
            VrsticaMreze(ura, stanja)
        }
        MrezaTerminov(igrisca, vrstice)
    }

    // Ali se je termin (datum + ura "HH:00") že začel
    private fun jePreteklost(datum: String, ura: String): Boolean {
        val zdaj = Calendar.getInstance()
        val danes = FORMAT_DATUMA.format(zdaj.time)
        if (datum < danes) return true   // pretekli dan
        if (datum > danes) return false  // prihodnji dan
        // današnji dan: primerjamo uro
        val uraTermina = ura.take(2).toInt()
        val trenutnaUra = zdaj.get(Calendar.HOUR_OF_DAY)
        return uraTermina < trenutnaUra ||
            (uraTermina == trenutnaUra && zdaj.get(Calendar.MINUTE) > 0)
    }

    companion object {
        // seznam 14 dni od danes naprej v obliki "2026-12-18" (enako kot spletna aplikacija)
        fun naslednjiDnevi(): List<String> {
            val koledar = Calendar.getInstance()
            return (0 until 14).map {
                val dan = FORMAT_DATUMA.format(koledar.time)
                koledar.add(Calendar.DAY_OF_MONTH, 1)
                dan
            }
        }
    }
}
