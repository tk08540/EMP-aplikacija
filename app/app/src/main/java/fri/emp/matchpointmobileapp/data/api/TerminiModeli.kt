package fri.emp.matchpointmobileapp.data.api

import com.google.gson.annotations.SerializedName

// Podatki, ki jih vrne strežnik za zaslon Termini.
// Gson JSON pretvori v te razrede; @SerializedName poveže ime v JSON-u (npr. "ura_zacetek")
// z imenom v Kotlinu (uraZacetek).

// en element iz GET /api/igrisca/
data class IgrisceDto(
    val id: Int,
    val ime: String,
    val povrsina: String,
    val aktivno: Boolean,
    @SerializedName("cena_ura") val cenaUra: String // strežnik pošlje decimalno število kot niz, npr. "10.00"
)

// en element iz GET /api/rezervacije/?datum=… in GET /api/moje-rezervacije/
data class RezervacijaDto(
    val id: Int,
    val igrisca: Int,                                  // id igrišča
    val datum: String,                                 // "2026-12-18"
    @SerializedName("ura_zacetek") val uraZacetek: String, // "10:00:00"
    @SerializedName("ura_konec") val uraKonec: String,     // "12:00:00"
    val trener: Int?,                                  // id trenerja ali null
    val oprema: List<Int>,                             // id-ji izposojene opreme
    val status: String                                 // "potrjena", "cakajoca", "zavrnjena", "preklicana"
)
