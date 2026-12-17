# MatchPoint: funkcionalna specifikacija

> **Kako uporabiti predlogo** (ta okvir pred oddajo pobrišite)
>
> - Datoteko skopirajte v svoj repozitorij kot **`docs/SPECIFIKACIJA.md`**, slike zaslonov pa v mapo **`docs/img/`**. V `README.md` dodajte povezavo nanjo.
> - Vse besedilo v znakih ‹ › zamenjajte s svojim. Diagrame pišete v Mermaidu, GitHub jih sam nariše. Urejevalnik v brskalniku: mermaid.live.
> - Dokument dopolnjujete sproti. **Rok za oddajo: dan pred vašim zagovorom.** V e-učilnico oddate PDF (npr. VS Code z razširitvijo *Markdown PDF*) in povezavo na repozitorij.
> - Opisujte **svojo** aplikacijo. Besedila, ki bi ga lahko prilepili v katerokoli specifikacijo, naj ne bo.
> - Besede, kot so *hitro, enostavno, intuitivno, uporabniku prijazno, po potrebi, itd.*, zamenjajte s številko ali primerom. Zahteva, ki je ni mogoče preveriti, ni zahteva.
> - Dokumentacija naj opisuje vašo dejansko aplikacijo. Razdelki, označeni s **(če velja)**, so obvezni le, če jih vaša aplikacija ima. Če ga nima, napišite en stavek, zakaj ne.
>
> | Razdelek | Obvezen |
> |---|---|
> | 1 Uvod, 2 Funkcionalne zahteve, 3 Nefunkcionalne zahteve, 4 Uporabniški vmesnik | da |
> | 5.1 Kontekst, 5.3 Plasti aplikacije | da |
> | 5.2 Vsebniki | če velja: aplikacija ima strežnik ali zunanje storitve |
> | 6 Podatkovni model | da, za vse podatke, ki jih aplikacija hrani |
> | 7 Zunanji vmesniki | če velja: aplikacija uporablja zunanji API ali API naprave |
> | 8.1 Sekvenčni diagram | da, vsaj en; z oddaljenimi podatki vsaj dva |
> | 8.3 Stanja, 8.4 Algoritem | če velja |
> | 9 Sledljivost, 10 Zgodovina sprememb | da |

| | |
|---|---|
| **Člani** | Tim Kavčič, Irna Nuhić |
| **Repozitorij** | [tk08540/EMP-aplikacija](https://github.com/tk08540/EMP-aplikacija) (mobilna aplikacija), [insiderxx/RIS_aplikacija](https://github.com/insiderxx/RIS_aplikacija) (strežnik, Django) |
| **Platforma in orodja** | Android, Kotlin + Jetpack Compose (Material 3), Retrofit, Android Studio; strežnik: Python, Django 5.2, Django REST Framework, SimpleJWT, drf-spectacular, gostovanje na Railway |
| **Različica dokumenta** | 0.3, 17. 12. 2026 |

---

## 1. Uvod

### 1.1 Namen

Aplikacija rešuje problem rezerviranja teniških igrišč, trenerjev in opreme. Z uporabo aplikacije strankam ne bo več treba klicati klubov, saj bodo vse potrebne informacije pregledno dostopne na njihovih mobilnih napravah. Stranke, trenerji in administratorji bodo lahko svoje aktivnosti upravljali na enem mestu in prejemali takojšnja obvestila o pomembnih dogodkih.

Mobilna aplikacija je odjemalec za obstoječo spletno aplikacijo MatchPoint (Django), ki smo jo razvili v prejšnjem semestru. Obe aplikaciji uporabljata isti strežnik in isto bazo, zato je rezervacija, oddana v mobilni aplikaciji, takoj vidna tudi na spletu.

### 1.2 Uporabniki

| Vloga | Opis |
|---|---|
| Stranka | Uporabnik, ki želi pregledovati proste termine, rezervirati teniško igrišče ter po želji najeti trenerja ali dodatno opremo. |
| Trener | Uporabnik, ki želi pregledovati svoj urnik ter potrjevati ali zavračati zahteve za treninge. |
| Administrator | Oseba, zaposlena v teniškem klubu, ki upravlja s teniškimi igrišči, razpoložljivimi trenerji in opremo. |

Vloga je shranjena na strežniku (polje `role`: `uporabnik`, `trener`, `administrator`). Ob registraciji dobi vsak nov račun vlogo stranke; vlogo trenerja ali administratorja dodeli administrator.

### 1.3 Obseg

**Aplikacija omogoča:**

- Registracijo in prijavo uporabnikov
- Pregled teniških igrišč ter prostih in zasedenih terminov za danes in naslednjih 13 dni
- Rezervacijo enega do treh zaporednih enournih terminov na istem igrišču, med 8.00 in 22.00
- Neobvezno izbiro trenerja pri rezervaciji
- Neobvezen najem dodatne teniške opreme
- Pregled cenika storitev
- Pregled in preklic lastnih rezervacij
- Pregled načrtovanih treningov za trenerje ter potrjevanje ali zavračanje zahtev za treninge
- Upravljanje teniških igrišč, trenerjev in opreme s strani administratorja
- Obveščanje strank in trenerjev o spremembah statusa rezervacij s potisnimi obvestili (prioriteta Could, US-12)

**Izven obsega** (v tej različici aplikacija tega ne dela):

- Spletno plačevanje rezervacij s kreditnimi ali debetnimi karticami
- Vodenje računovodstva in izdajanja računov
- Upravljanje članarin in članstva v teniškem klubu
- Organizacija turnirjev in tekmovanj
- Rezervacija igrišča skupaj z drugimi uporabniki
- Delovanje brez povezave (aplikacija ne hrani lokalne kopije terminov in rezervacij)

### 1.4 Slovar pojmov

| Pojem | Pomen v tej aplikaciji |
|---|---|
| Termin | Enourni časovni interval na enem igrišču, ki se začne ob polni uri. Prvi termin dneva se začne ob 8.00, zadnji ob 21.00 in traja do 22.00. |
| Rezervacija | Zasedba enega ali več zaporednih terminov na istem igrišču, ki jo odda ena stranka. Aplikacija ponudi trajanje 1 do 3 ure. Ima status (glej 8.3). |
| Aktivna rezervacija | Rezervacija s statusom Potrjena ali Čakajoča. Samo aktivne rezervacije zasedajo termine. |
| Zahteva za trening | Rezervacija, pri kateri je stranka izbrala trenerja. Dokler je trener ne potrdi ali zavrne, ima status Čakajoča. |
| Mreža terminov | Glavni zaslon: za izbrani dan so v stolpcih igrišča, v vrsticah ure, vsaka celica pa ima eno od stanj: prosto, zasedeno, moja rezervacija, čaka potrditev, preteklost. |
| Oprema | Predmet, ki si ga stranka lahko izposodi ob rezervaciji (npr. lopar, žogice). Ima omejeno količino in ceno na uro. |
| Cena na uro | Cena igrišča, trenerja ali kosa opreme za eno uro, v evrih. Podatek je na strežniku in se prikaže v ceniku. |
| Dostopni žeton (access) | JWT, ki ga strežnik vrne ob prijavi in velja 5 minut. Aplikacija ga pošlje v glavi `Authorization: Bearer …` pri vsaki zahtevi, ki zahteva prijavo. |
| Osvežilni žeton (refresh) | JWT, ki velja 1 dan. Z njim aplikacija dobi nov dostopni žeton, ko stari poteče. Ob odjavi ga strežnik razveljavi. |

---

## 2. Funkcionalne zahteve

**Prioritete (MoSCoW):** **Must**: brez tega aplikacija nima smisla, mora delovati na zagovoru. **Should**: pomembno, naredite, če je le mogoče. **Could**: dobrodošlo, če ostane čas. **Won't**: zavestno izpuščeno. Zgodbe Must so obvezni obseg in morajo delovati na zagovoru. Pri oceni upoštevamo tudi kakovost izvedbe, obravnavo napak in skladnost specifikacije z aplikacijo.

### US-01: Registracija in prijava

**Kot** uporabnik **želim** ustvariti uporabniški račun in se prijaviti v aplikacijo, **da** uporabljam funkcionalnosti, ki so namenjene moji uporabniški vlogi.

**Prioriteta:** Must

```gherkin
Scenario: Uspešna prijava
  Given uporabnik ima ustvarjen uporabniški račun
  When vnese pravilno uporabniško ime in geslo ter izbere »Prijava«
  Then aplikacija shrani žetona in odpre zaslon Termini

Scenario: Nepravilni prijavni podatki
  Given uporabnik se nahaja na zaslonu za prijavo
  When vnese napačno uporabniško ime ali geslo
  Then aplikacija prikaže sporočilo »Napačno uporabniško ime ali geslo.« in ostane na zaslonu za prijavo

Scenario: Gesli se ne ujemata
  Given uporabnik izpolnjuje obrazec za registracijo
  When v polji Geslo in Ponovi geslo vnese različni vrednosti
  Then aplikacija pod poljem prikaže »Gesli se ne ujemata« in računa ne ustvari
```

### US-02: Pregled prostih terminov

**Kot** stranka **želim** pregledovati proste in zasedene termine, **da** lahko izberem ustrezen termin za igranje.

**Prioriteta:** Must

```gherkin
Scenario: Uspešen pregled terminov
  Given stranka je prijavljena v aplikacijo
  When na zaslonu Termini izbere datum v naslednjih 14 dneh
  Then aplikacija za vsako aktivno igrišče in vsako uro od 8.00 do 21.00 prikaže stanje termina: prosto, zasedeno, moja rezervacija ali čaka potrditev

Scenario: Termini, ki so že minili
  Given stranka je na zaslonu Termini in je izbran današnji dan
  When pogleda termine, ki so se že začeli
  Then so ti termini prikazani sivo z oznako »Preteklost« in jih ni mogoče izbrati

Scenario: Ni internetne povezave
  Given stranka je prijavljena in naprava nima internetne povezave
  When odpre zaslon Termini
  Then aplikacija namesto mreže prikaže sporočilo »Ni povezave s strežnikom.« in gumb »Poskusi znova«
```

### US-03: Rezervacija teniškega igrišča

**Kot** stranka **želim** rezervirati prost termin na teniškem igrišču, **da** lahko pridem igrati tenis.

**Prioriteta:** Must

```gherkin
Scenario: Uspešna rezervacija
  Given stranka je izbrala prost termin
  When izbere trajanje 1, 2 ali 3 ure in potrdi rezervacijo
  Then aplikacija ustvari rezervacijo s statusom Potrjena, prikaže »Rezervacija uspešna!« in termin je v mreži označen kot »Moja rezervacija«

Scenario: Termin med rezervacijo ni več prost
  Given stranka je izbrala prost termin
  When poskuša potrditi rezervacijo, ki jo je medtem rezerviral drug uporabnik
  Then aplikacija prikaže »Izbrani termin je že zaseden. Izberi drugi termin« in osveži mrežo terminov

Scenario: Rezervacija bi trajala čez 22.00
  Given stranka je izbrala termin ob 21.00
  When odpre izbiro trajanja
  Then aplikacija ponudi samo trajanje 1 ura
```

### US-04: Izbira trenerja

**Kot** stranka **želim** ob rezervaciji izbrati razpoložljivega trenerja, **da** se mi bo pridružil na rezerviranem igrišču in vodil trening.

**Prioriteta:** Should

```gherkin
Scenario: Uspešna izbira trenerja
  Given stranka je izbrala prost termin
  When izbere razpoložljivega trenerja in potrdi rezervacijo
  Then aplikacija ustvari rezervacijo s statusom Čakajoča, ki se trenerju prikaže med zahtevami za trening

Scenario: Trener ni več razpoložljiv
  Given stranka je izbrala trenerja
  When trener ima v izbranem času že drugo aktivno rezervacijo
  Then aplikacija prikaže »Trener v tem času ni na voljo.« in omogoči izbiro drugega trenerja ali rezervacijo brez trenerja
```

### US-05: Najem dodatne opreme

**Kot** stranka **želim** ob rezervaciji izbrati dodatno opremo, **da** jo lahko uporabljam med igranjem.

**Prioriteta:** Could

```gherkin
Scenario: Uspešen izbor opreme
  Given stranka ustvarja rezervacijo
  When izbere razpoložljivo dodatno opremo
  Then aplikacija doda izbrano opremo k rezervaciji

Scenario: Izbrana oprema ni na voljo
  Given stranka ustvarja rezervacijo
  When izbere opremo, katere vsi kosi so v izbranem času že izposojeni
  Then aplikacija prikaže »Oprema ‹ime› v tem času ni na voljo.« in rezervacije ne ustvari
```

### US-06: Pregled cenika

**Kot** stranka **želim** pregledovati cenik igrišč, trenerjev in dodatne opreme, **da** se lahko pred rezervacijo seznamim s cenami.

**Prioriteta:** Should

```gherkin
Scenario: Uspešen pregled cenika
  Given stranka je prijavljena v aplikacijo
  When izbere možnost za pregled cenika
  Then aplikacija prikaže ceno na uro v evrih za vsako aktivno igrišče, vsakega trenerja in vsak aktiven kos opreme

Scenario: Cenik ni na voljo
  Given stranka želi pregledati cenik
  When aplikacija ne more pridobiti podatkov o cenah
  Then prikaže »Cenika trenutno ni mogoče naložiti.« in gumb »Poskusi znova«
```

### US-07: Pregled lastnih rezervacij

**Kot** stranka **želim** pregledovati svoje rezervacije, **da** vem, kdaj imam rezervirano teniško igrišče.

**Prioriteta:** Must

```gherkin
Scenario: Uspešen pregled rezervacij
  Given stranka je prijavljena v aplikacijo
  When odpre seznam svojih rezervacij
  Then aplikacija prikaže njene nepreklicane rezervacije, razvrščene po datumu in uri, z igriščem, časom, trenerjem, opremo in statusom

Scenario: Stranka nima rezervacij
  Given stranka je prijavljena v aplikacijo
  When odpre seznam svojih rezervacij in nima nobene
  Then aplikacija prikaže »Nimaš še nobene rezervacije.«
```

### US-08: Preklic rezervacije

**Kot** stranka **želim** preklicati svojo rezervacijo, **da** lahko sprostim termin, če se igranja ne morem udeležiti.

**Prioriteta:** Must

```gherkin
Scenario: Uspešen preklic rezervacije
  Given stranka ima aktivno rezervacijo, ki se še ni začela
  When izbere možnost preklica in v pogovornem oknu izbere »Da, prekliči«
  Then aplikacija prekliče rezervacijo, jo odstrani s seznama in termin je v mreži spet prost

Scenario: Stranka preklica ne potrdi
  Given stranka ima aktivno rezervacijo
  When izbere možnost preklica, vendar v pogovornem oknu izbere »Ne«
  Then rezervacija ostane nespremenjena
```

### US-09: Pregled zahtev za trening

**Kot** trener **želim** pregledovati prejete zahteve za trening, **da** imam pregled nad svojimi obveznostmi.

**Prioriteta:** Must

```gherkin
Scenario: Uspešen pregled zahtev
  Given trener je prijavljen v aplikacijo
  When odpre seznam zahtev za trening
  Then aplikacija v razdelku »Čakajo potrditev« prikaže zahteve s statusom Čakajoča, v razdelku »Potrjeni treningi« pa prihodnje potrjene treninge

Scenario: Trener nima novih zahtev
  Given trener je prijavljen v aplikacijo
  When odpre seznam zahtev za trening in nima nobene nove
  Then aplikacija v razdelku »Čakajo potrditev« prikaže »Ni novih zahtev.«
```

### US-10: Potrditev ali zavrnitev zahteve za trening

**Kot** trener **želim** potrditi ali zavrniti prejeto zahtevo za trening, **da** lahko upravljam svoj urnik.

**Prioriteta:** Must

```gherkin
Scenario: Trener potrdi zahtevo
  Given trener ima prejeto zahtevo za trening
  When izbere možnost potrditve
  Then status rezervacije se spremeni v Potrjena in trening se premakne med »Potrjeni treningi«

Scenario: Trener zavrne zahtevo
  Given trener ima prejeto zahtevo za trening
  When izbere možnost zavrnitve
  Then status rezervacije se spremeni v Zavrnjena in termin na igrišču se sprosti

Scenario: Zahtevo je stranka medtem preklicala
  Given trener ima na zaslonu prikazano zahtevo, ki jo je stranka medtem preklicala
  When izbere potrditev
  Then aplikacija prikaže »Zahteva ni več veljavna.« in osveži seznam
```

### US-11: Upravljanje igrišč, trenerjev in opreme

**Kot** administrator **želim** upravljati podatke o igriščih, trenerjih in dodatni opremi, **da** so podatki v sistemu usklajeni z njihovo razpoložljivostjo.

**Prioriteta:** Should

```gherkin
Scenario: Uspešna posodobitev podatkov
  Given administrator je prijavljen v aplikacijo
  When spremeni podatke o igriščih, trenerjih ali opremi (npr. igrišče označi kot neaktivno)
  Then sistem shrani posodobljene podatke in neaktivno igrišče se ne prikazuje več v mreži terminov

Scenario: Neveljavni podatki
  Given administrator ureja podatke o igriščih, trenerjih ali opremi
  When vnese negativno ceno ali prazno ime
  Then aplikacija pod poljem prikaže sporočilo o napaki in podatkov ne shrani
```

### US-12: Prejemanje obvestil

**Kot** stranka ali trener **želim** prejemati obvestila o pomembnih dogodkih, povezanih z rezervacijo ali treningom, **da** sem pravočasno seznanjen s spremembami.

**Prioriteta:** Could

```gherkin
Scenario: Prejem obvestila o spremembi rezervacije
  Given stranka ima rezervacijo s trenerjem
  When trener zahtevo potrdi ali zavrne
  Then stranka prejme potisno obvestilo »Trening ‹datum› ob ‹ura› je potrjen« oziroma »… je zavrnjen«

Scenario: Prejem obvestila o prejetju zahteve za trening
  Given trener ima omogočena obvestila
  When stranka pri rezervaciji izbere trenerja
  Then trener prejme obvestilo o prejeti zahtevi za trening

Scenario: Obvestila niso omogočena
  Given uporabnik je zavrnil dovoljenje za obvestila
  When pride do dogodka, o katerem bi moral biti obveščen
  Then aplikacija ne pošlje potisnega obvestila, sprememba pa je vidna ob naslednjem odprtju seznama
```

### Won't (zavestno izpuščeno)

- spletno plačevanje s plačilnimi karticami: ne bo podprto, saj bi njegova implementacija zahtevala dodatno povezovanje s plačilnimi sistemi ter obravnavo različnih primerov, kot so preklici rezervacij, vračila in neuspešne transakcije
- izdajanje računov in računovodsko poslovanje: aplikacija ni namenjena temu, da bi nadomestila ERP oziroma računovodski sistem podjetja. Glavni namen aplikacije je upravljanje evidenc rezervacij in izboljšanje uporabniške izkušnje
- upravljanje članarin: ni vključeno, saj članstvo ne prinese nobenih dodatnih funkcionalnosti
- organizacija turnirjev: ni vključeno, saj bi zahtevala dodatne funkcionalnosti, kot so prijava tekmovalcev, oblikovanje razporedov in spremljanje rezultatov
- skupinske rezervacije: posamezna rezervacija bo pripadala eni stranki. Omogočanje skupinskih rezervacij bi zahtevalo dodatno upravljanje več udeležencev, njihovih podatkov in morebitnih sprememb rezervacije, kar bi povečalo zahtevnost implementacije.

---

## 3. Nefunkcionalne zahteve

| Oznaka | Kategorija | Zahteva | Kako preverimo |
|---|---|---|---|
| NFR-01 | Zmogljivost | Mreža terminov za en dan (3 igrišča × 14 ur) se prikaže v največ 2 sekundah od izbire datuma | Na emulatorju Pixel 8 (Android 15) z omrežjem emulatorja in strežnikom na Railway 10-krat izmerimo čas od izbire datuma do izrisa mreže. Nobena meritev ne sme preseči 2 s |
| NFR-02 | Varnost (MASVS-NETWORK) | Različica za zagovor komunicira s strežnikom na Railway samo prek HTTPS (`ApiConfig.BASE_URL` se začne s `https://`). Nešifriran HTTP je dovoljen samo med razvojem z lokalnim strežnikom `http://10.0.2.2:8000/` | Pregledamo `ApiConfig.kt` in v Logcatu preverimo, da se vse zahteve začnejo s `https://` |
| NFR-03 | Varnost (MASVS-AUTH) | Uporabnik lahko do svojih rezervacij in drugih funkcionalnosti, ki zahtevajo prijavo, dostopa samo po uspešni prijavi. Strežnik vrne 401 za zahteve brez veljavnega žetona in 403 za zahteve, ki ne ustrezajo vlogi | Z orodjem curl pošljemo zahtevo na `/api/moje-rezervacije/` brez žetona in z žetonom stranke na `/api/trener/zahteve/` ter preverimo odgovora 401 in 403 |
| NFR-04 | Varnost (MASVS-STORAGE) | Aplikacija na napravi ne shrani gesla. Žetona sta v SharedPreferences shranjena samo šifrirana (AES-GCM, ključ v Android Keystore) in se ob odjavi izbrišeta | Pregled `TokenStorage.kt`; z Device Explorerjem odpremo `shared_prefs` in preverimo, da žetona nista berljiva in da ju po odjavi ni več |
| NFR-05 | Dostopnost | Vse interaktivne dotikalne površine (celice mreže, gumbi, potrditvena polja) so velike najmanj 48 × 48 dp, celice mreže pa imajo poleg barve tudi besedilno oznako stanja | Pregled z orodjem Accessibility Scanner na emulatorju |
| NFR-06 | Združljivost | Aplikacija deluje na napravah z Androidom 7.0 (API 24) ali novejšim | `minSdk = 24` v `build.gradle.kts`; aplikacijo preizkusimo na emulatorjih z API 24 in API 35 |
| NFR-07 | Zanesljivost | Če naprava nima internetne povezave ali strežnik ne odgovori v 10 sekundah (privzeta časovna omejitev OkHttp), aplikacija prikaže »Ni povezave s strežnikom.« z gumbom »Poskusi znova« in ne omogoča oddaje nove rezervacije | Na emulatorju vklopimo letalski način in preverimo sporočilo ter onemogočen gumb za potrditev rezervacije |
| NFR-08 | Zmožnost interakcije | Stranka pride do mreže prostih terminov v največ treh korakih po uspešni prijavi | Preizkus uporabe: preštejemo dotike od prijave do prikazane mreže za izbrani dan |

### 3.1 Osebni podatki in dovoljenja

Aplikacija ne uporablja lokacije, kamere, stikov ali datotek na napravi.

| Podatek ali dovoljenje | Zakaj ga potrebujemo | Kdaj ga zahtevamo | Kje je shranjen |
|---|---|---|---|
| uporabniško ime | Prijava in prikaz imena stranke trenerju pri zahtevi za trening | Ob registraciji | Na strežniku (tabela `User`) |
| e-poštni naslov | Kontakt kluba s stranko | Ob registraciji | Na strežniku (tabela `User`) |
| telefonska številka (neobvezna) | Kontakt kluba ali trenerja s stranko | Ob registraciji | Na strežniku (tabela `User`) |
| geslo | Preverjanje identitete uporabnika pri prijavi | Ob registraciji in prijavi | Na strežniku samo kot zgoščena vrednost (Django PBKDF2). Aplikacija ga ne shrani |
| dostopni in osvežilni žeton | Da se uporabniku ni treba prijaviti ob vsakem zagonu | Po uspešni prijavi | Na napravi v SharedPreferences, šifrirana s ključem v Android Keystore; izbrišeta se ob odjavi |
| podatki o rezervacijah | Prikaz, upravljanje in preklic uporabnikovih rezervacij | Ob uporabi funkcionalnosti rezervacij | Na strežniku |
| dovoljenje `INTERNET` | Komunikacija s strežnikom | Ob namestitvi (normalno dovoljenje, uporabnik ga ne potrjuje) | – |
| dovoljenje `POST_NOTIFICATIONS` in žeton FCM (samo, če izvedemo US-12) | Potisna obvestila o spremembah rezervacij | Po prvi oddani rezervaciji aplikacija predstavi namen obvestil in zaprosi za dovoljenje (Android 13 ali novejši) | Žeton naprave na strežniku |

---

## 4. Uporabniški vmesnik

### 4.1 Tok zaslonov

Med zasloni preklaplja `MainActivity` s spremenljivko `trenutniZaslon` (naštevni tip `Screen`). Če je ob zagonu na napravi shranjen dostopni žeton, se aplikacija odpre na zaslonu Termini, sicer na zaslonu Dobrodošlica. Črtkane povezave vodijo na zaslone, ki še niso narejeni.

```mermaid
flowchart LR
    W[Dobrodošlica] -->|Prijava| P[Prijava]
    W -->|Registracija| R[Registracija]
    P -->|Registriraj se| R
    R -->|Prijava| P
    P -->|uspešna prijava| T[Termini]
    T -->|Odjava| W
    T -.->|dotik proste celice| N[Nova rezervacija]
    N -.->|Potrdi ali Nazaj| T
    T -.-> M[Moje rezervacije]
    T -.-> C[Cenik]
    T -.->|trener| Z[Zahteve za trening]
    T -.->|administrator| A[Upravljanje]
```

### 4.2 Zasloni

Zasloni sledijo smernicam Material Design 3. Skupne mere (odmiki, višina gumbov 48 dp, velikosti pisave) so v `ui/theme/Dimens.kt`. Barve stanj v mreži so iste kot v spletni aplikaciji: prosto zeleno, zasedeno rdeče, moja rezervacija modro, čaka potrditev rumeno, preteklost sivo.

#### Dobrodošlica (narejeno)

‹`![Dobrodošlica](img/dobrodoslica.png)`›

Naslov »MatchPoint«, pozdrav in gumba »Prijava« ter »Registracija«. **Pokriva:** US-01

#### Prijava (narejeno)

‹`![Prijava](img/prijava.png)`›

Polji Uporabniško ime in Geslo (z ikono za prikaz ali skritje gesla), gumb »Prijava«, ki je onemogočen, dokler polji nista izpolnjeni, in povezava »Še nimaš računa? Registriraj se«. Med prijavo je v gumbu indikator nalaganja, napaka se izpiše pod gumbom. **Pokriva:** US-01

#### Registracija (v delu)

‹`![Registracija](img/registracija.png)`›

Polja Uporabniško ime, E-pošta, Telefon (neobvezno), Geslo, Ponovi geslo in gumb »Ustvari račun«. Napake strežnika (zasedeno ime, gesli se ne ujemata, prekratko geslo) se prikažejo pod ustreznim poljem. **Pokriva:** US-01

#### Termini (narejeno)

‹`![Termini](img/termini.png)`›

Zgoraj naslov in gumb »Odjava«. Pod njim vodoravni trak 14 dni (danes in naslednjih 13), legenda stanj in mreža: stolpci so igrišča, vrstice ure od 8.00 do 21.00. Vsaka celica ima barvo in besedilo stanja. Dotik proste celice bo odprl Novo rezervacijo (zdaj prikaže kratko obvestilo z izbranim terminom). Ob napaki se namesto mreže prikaže sporočilo z gumbom »Poskusi znova«. **Pokriva:** US-02

#### Nova rezervacija

‹`![Nova rezervacija](img/nova-rezervacija.png)`›

Povzetek (igrišče, datum, začetna ura), izbira trajanja (1, 2 ali 3 ure, samo trajanja, ki se končajo do 22.00), spustni seznam trenerjev s ceno na uro in možnostjo »Brez trenerja«, seznam opreme s potrditvenimi polji in ceno na uro, gumb »Potrdi rezervacijo«. **Pokriva:** US-03, US-04, US-05

#### Moje rezervacije

‹`![Moje rezervacije](img/moje-rezervacije.png)`›

Seznam kartic, ena kartica na rezervacijo: igrišče, datum, čas od–do, trener, oprema, status kot značka. Prihodnje rezervacije imajo gumb »Prekliči«, ki odpre pogovorno okno »Ali res želiš preklicati rezervacijo?« z gumboma »Da, prekliči« in »Ne«. **Pokriva:** US-07, US-08

#### Cenik

‹`![Cenik](img/cenik.png)`›

Trije razdelki: Igrišča (ime, podlaga, cena na uro), Trenerji (ime, cena na uro), Oprema (ime, cena na uro). **Pokriva:** US-06

#### Zahteve za trening

‹`![Zahteve za trening](img/zahteve.png)`›

Razdelek »Čakajo potrditev«: kartice z igriščem, datumom in časom ter gumboma »Potrdi« in »Zavrni«. Razdelek »Potrjeni treningi«: prihodnji potrjeni treningi brez gumbov. **Pokriva:** US-09, US-10

#### Upravljanje

‹`![Upravljanje](img/upravljanje.png)`›

Zavihki Igrišča, Oprema, Uporabniki. Igrišča in oprema imajo stikalo Aktivno in gumb »Dodaj«, pri uporabnikih administrator spremeni vlogo (uporabnik ali trener). **Pokriva:** US-11

---

## 5. Arhitektura

### 5.1 Kontekst (C4, raven 1)

```mermaid
flowchart TB
    S([Stranka]) -->|pregleduje termine, rezervira| APP[MatchPoint<br/>mobilna aplikacija]
    T([Trener]) -->|potrjuje in zavrača treninge| APP
    A([Administrator]) -->|upravlja igrišča, opremo, vloge| APP
    APP -->|HTTPS / JSON, JWT| SRV[Strežnik MatchPoint<br/>spletna aplikacija in REST API, Django]
    SRV -.->|HTTPS, samo US-12| FCM[Firebase Cloud Messaging]
    FCM -.->|potisna obvestila| APP
```

### 5.2 Vsebniki (C4, raven 2)

Strežnik je ena Django aplikacija z dvema deloma: spletni del (`rezervacije`) vrača strani HTML, REST API za mobilno aplikacijo (`mobilni_api`) pa JSON pod potjo `/api/`. Oba uporabljata iste modele in isto bazo, zato so podatki v spletni in mobilni aplikaciji vedno enaki. API je opisan v [`openapi.yaml`](openapi.yaml), samodejno ustvarjena dokumentacija (Swagger, drf-spectacular) pa je na strežniku na `/api/docs/`.

```mermaid
flowchart LR
    APP[Mobilna aplikacija<br/>Kotlin, Jetpack Compose] -->|HTTPS / JSON<br/>Authorization: Bearer JWT| API[REST API /api/<br/>mobilni_api, DRF, SimpleJWT]
    WEB[Spletna aplikacija<br/>rezervacije, predloge HTML] --> DB[(Baza<br/>SQLite)]
    API --> DB
    APP --> LDB[(SharedPreferences na napravi<br/>šifrirana žetona)]
    KS[Android Keystore<br/>ključ AES] --- LDB
    API -.->|HTTPS, samo US-12| FCM[Firebase Cloud Messaging]
    subgraph Railway [Strežnik na Railway, en proces gunicorn]
        API
        WEB
        DB
    end
```

### 5.3 Plasti aplikacije

Uporabniški vmesnik je napisan v Jetpack Compose z Material 3. Zaslone izbira `MainActivity` glede na vrednost `Screen`; stanje zaslonov (vneseni podatki, nalaganje, napake, naložena mreža) zaenkrat hranimo v composable funkcijah z `remember`, brez ViewModela. Repozitoriji (`AuthRepository` za prijavo in odjavo, `TerminiRepository` za mrežo terminov) kličejo API in vrnejo podatke, pripravljene za prikaz. `RetrofitClient` z Retrofit, Gson in OkHttp pošilja zahteve; `AuthInterceptor` vsaki zahtevi doda dostopni žeton, `TokenAuthenticator` pa ob odgovoru 401 z osvežilnim žetonom pridobi novega in zahtevo ponovi. `TokenStorage` žetona šifrira z AES-GCM (ključ v Android Keystore) in ju shrani v SharedPreferences.

```mermaid
flowchart LR
    UI[Zasloni Compose<br/>MainActivity, Screen] --> R[Repozitoriji<br/>AuthRepository, TerminiRepository]
    R --> N[RetrofitClient<br/>Retrofit, Gson, OkHttp]
    N --> I[AuthInterceptor<br/>TokenAuthenticator]
    I --> L[(TokenStorage<br/>SharedPreferences + Keystore)]
    R --> L
```

---

## 6. Podatkovni model

Glavni vir vseh podatkov je relacijska baza na strežniku (Django ORM, SQLite). Diagram prikazuje obstoječe modele iz `rezervacije/models.py`. Povezava med rezervacijo in opremo je vmesna tabela, ki jo Django ustvari sam (`ManyToManyField`).

```mermaid
erDiagram
    USER ||--o{ REZERVACIJA : "odda"
    USER |o--o{ REZERVACIJA : "vodi trening"
    IGRISCE ||--o{ REZERVACIJA : "je rezervirano v"
    REZERVACIJA ||--o{ REZERVACIJA_OPREMA : "vsebuje"
    OPREMA ||--o{ REZERVACIJA_OPREMA : "je izposojena v"
    USER {
        int id PK
        string username
        string email
        string password
        string role
        string telefon
        decimal cena_ura
        bool is_active
    }
    IGRISCE {
        int id PK
        string ime
        string povrsina
        bool aktivno
        decimal cena_ura
    }
    OPREMA {
        int id PK
        string ime
        int kolicina
        decimal cena_ura
        bool aktivno
    }
    REZERVACIJA {
        int id PK
        int uporabnik_id FK
        int igrisca_id FK
        int trener_id FK
        date datum
        time ura_zacetek
        time ura_konec
        string status
        datetime ustvarjena
    }
    REZERVACIJA_OPREMA {
        int id PK
        int rezervacija_id FK
        int oprema_id FK
    }
```

### User

Razširjen Djangov uporabnik (`AbstractUser`). Navedeni so samo atributi, ki jih uporablja aplikacija.

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | int | da | Primarni ključ |
| username | string (≤ 150) | da | Uporabniško ime za prijavo, edinstveno |
| email | string | da | E-poštni naslov |
| password | string | da | Zgoščena vrednost gesla (PBKDF2), nikoli se ne pošlje v aplikacijo |
| role | string | da | `uporabnik` (stranka), `trener` ali `administrator`, privzeto `uporabnik` |
| telefon | string (≤ 20) | ne | Telefonska številka |
| cena_ura | decimal (6,2) | da | Cena trenerja na uro v EUR, privzeto 45,00; pomembna samo za trenerje |
| is_active | bool | da | Neaktiven uporabnik se ne more prijaviti; administrator s tem trenerja odstrani iz izbire |

### Igrisca

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | int | da | Primarni ključ |
| ime | string (≤ 50) | da | Npr. »Igrišče 1« |
| povrsina | string | da | `pesek`, `trava` ali `trda`, privzeto `trda` |
| aktivno | bool | da | Neaktivno igrišče se ne prikaže v mreži in ceniku |
| cena_ura | decimal (6,2) | da | Cena na uro v EUR, privzeto 10,00 |

### Oprema

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | int | da | Primarni ključ |
| ime | string (≤ 100) | da | Npr. »Lopar«, »Žogice« |
| kolicina | int ≥ 0 | da | Število kosov, ki jih ima klub; omejuje sočasne izposoje (8.4) |
| cena_ura | decimal (6,2) | da | Cena izposoje na uro v EUR |
| aktivno | bool | da | Neaktivna oprema se ne ponudi pri rezervaciji |

### Rezervacija

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| id | int | da | Primarni ključ |
| uporabnik_id | int (FK → User) | da | Stranka, ki je oddala rezervacijo |
| igrisca_id | int (FK → Igrisca) | da | Rezervirano igrišče |
| datum | date | da | Dan rezervacije |
| ura_zacetek | time | da | Začetek, polna ura med 8.00 in 21.00 |
| ura_konec | time | da | Konec, 1 do 3 ure po začetku, najkasneje 22.00 |
| status | string | da | `potrjena`, `cakajoca`, `zavrnjena` ali `preklicana` (8.3) |
| ustvarjena | datetime | da | Čas oddaje, nastavi ga strežnik |
| trener_id | int (FK → User) | ne | Trener, če ga je stranka izbrala; ob brisanju trenerja se nastavi na prazno |
| oprema | seznam Oprema | ne | Izposojena oprema, en kos vsake izbrane vrste |

Znana težava na strežniku: omejitev `unique_together = ['igrisca', 'datum', 'ura_zacetek']` v modelu `Rezervacija` velja tudi za preklicane in zavrnjene rezervacije. API (`RezervacijaSerializer`) prekrivanje preveri samo med aktivnimi rezervacijami, zato nova rezervacija ob isti začetni uri, kot jo je imela preklicana, pride do baze in se konča z napako 500. Rešitev je `UniqueConstraint` s pogojem `status__in=['potrjena', 'cakajoca']`.

### Podatki na napravi (SharedPreferences »varna seja«)

| Ključ | Tip | Opis |
|---|---|---|
| access | string | Dostopni žeton (JWT), šifriran z AES-GCM in zapisan v Base64 |
| refresh | string | Osvežilni žeton (JWT), šifriran enako |

Ključ AES (256 bitov) z imenom `matchpoint_token_key` je v Android Keystore in ga ni mogoče prebrati iz aplikacije ali naprave.

**Hramba:** Vsi podatki o igriščih, opremi, uporabnikih in rezervacijah so samo na strežniku. Aplikacija jih ob vsakem odprtju zaslona prebere znova in jih ne shranjuje lokalno, zato do konfliktov med napravo in strežnikom ne pride. Na napravi sta samo žetona (zgornja tabela). Sočasni rezervaciji istega termina razreši strežnik: prva zapisana uspe, druga dobi odgovor 400 (8.5).

---

## 7. Zunanji vmesniki

### 7.1 MatchPoint REST API (lasten strežnik)

Celoten opis vseh poti, zahtev in odgovorov je v [`docs/openapi.yaml`](openapi.yaml). Koda je v repozitoriju RIS_aplikacija v mapi `mobilni_api`.

| | |
|---|---|
| **Namen** | Vsi podatki aplikacije: prijava, igrišča, oprema, trenerji, rezervacije, zahteve za trening, upravljanje |
| **Dokumentacija** | [`docs/openapi.yaml`](openapi.yaml), na strežniku Swagger na `/api/docs/` |
| **Osnovni naslov** | Razvoj: `http://10.0.2.2:8000/` (Django na računalniku, iz emulatorja). Zagovor: `https://web-production-99f89.up.railway.app/`. Nastavljen je v `ApiConfig.BASE_URL` |
| **Avtentikacija** | JWT (djangorestframework-simplejwt). `POST /api/token/` vrne dostopni (5 min) in osvežilni (1 dan) žeton. Aplikacija pošilja `Authorization: Bearer <access>`; ob 401 dobi nov dostopni žeton z `POST /api/token/refresh/` |
| **Omejitve** | Brez omejitve števila zahtev. Časovna omejitev zahteve v aplikaciji je 10 s (privzeta vrednost OkHttp) |

| Metoda in pot | Vloga | Namen | Zgodba |
|---|---|---|---|
| `POST /api/registracija/` | – | Nov račun stranke | US-01 |
| `POST /api/token/` | – | Prijava, vrne `access` in `refresh` | US-01 |
| `POST /api/token/refresh/` | – | Nov dostopni žeton | US-01 |
| `POST /api/odjava/` | – | Razveljavi osvežilni žeton | US-01 |
| `GET /api/uporabnik/` | vse | Podatki in vloga prijavljenega uporabnika | US-01 |
| `GET /api/igrisca/` | vse | Aktivna igrišča s ceno | US-02, US-06 |
| `GET /api/rezervacije/?datum=YYYY-MM-DD` | vse | Aktivne rezervacije vseh na izbrani dan | US-02 |
| `GET /api/oprema/`, `GET /api/trenerji/` | vse | Oprema in trenerji s cenami | US-04, US-05, US-06 |
| `POST /api/rezervacije/` | vse | Nova rezervacija | US-03, US-04, US-05 |
| `GET /api/moje-rezervacije/` | vse | Vse rezervacije prijavljenega uporabnika | US-02, US-07 |
| `POST /api/rezervacije/{id}/preklic/` | vse | Preklic lastne rezervacije | US-08 |
| `GET /api/trener/zahteve/` | trener | Čakajoče zahteve in prihodnji potrjeni treningi | US-09 |
| `POST /api/trener/rezervacije/{id}/potrdi/`, `.../zavrni/` | trener | Odločitev o zahtevi | US-10 |
| `GET, PATCH /api/trener/cena/` | trener | Trenerjeva cena na uro | US-11 |
| `GET, POST /api/admin/igrisca/`, `GET, PATCH /api/admin/igrisca/{id}/` | administrator | Upravljanje igrišč | US-11 |
| `GET, POST /api/admin/oprema/`, `PATCH /api/admin/oprema/{id}/` | administrator | Upravljanje opreme | US-11 |
| `GET /api/admin/uporabniki/`, `PATCH /api/admin/uporabniki/{id}/vloga/` | administrator | Seznam uporabnikov in sprememba vloge | US-11 |

**Zahteva** (prijava):

```http
POST http://10.0.2.2:8000/api/token/
Content-Type: application/json

{ "username": "Tina", "password": "••••••••" }
```

**Odgovor** `200 OK` (žetona skrajšana):

```json
{ "refresh": "eyJhbGciOiJIUzI1NiIs…", "access": "eyJhbGciOiJIUzI1NiIs…" }
```

**Zahteva** (rezervacije na izbrani dan, za mrežo terminov):

```http
GET http://10.0.2.2:8000/api/rezervacije/?datum=2026-12-18
Authorization: Bearer eyJhbGciOiJIUzI1NiIs…
```

**Odgovor** `200 OK`:

```json
[
  {
    "id": 18,
    "igrisca": 1,
    "datum": "2026-12-18",
    "ura_zacetek": "10:00:00",
    "ura_konec": "12:00:00",
    "trener": null,
    "oprema": [],
    "status": "potrjena",
    "ustvarjena": "2026-12-17T20:01:22.230117Z"
  }
]
```

**Zahteva** (nova rezervacija; aplikacija iz izbrane ure in trajanja izračuna `ura_konec`):

```http
POST http://10.0.2.2:8000/api/rezervacije/
Authorization: Bearer eyJhbGciOiJIUzI1NiIs…
Content-Type: application/json

{ "igrisca": 1, "datum": "2026-12-18", "ura_zacetek": "11:00", "ura_konec": "12:00", "trener": 5, "oprema": [1] }
```

**Odgovor** `400 Bad Request`, ko je termin zaseden:

```json
{ "non_field_errors": ["Izbrani termin je že zaseden. Izberi drugi termin"] }
```

**Napake:**

| Primer | Kaj stori aplikacija |
|---|---|
| 400 Bad Request (neveljavni podatki, zaseden termin) | Sporočila iz telesa odgovora (`{"polje": ["…"]}` ali `non_field_errors`) prikaže pod ustreznim poljem oziroma pod gumbom |
| 401 pri prijavi (`/api/token/`) | Prikaže »Napačno uporabniško ime ali geslo.« |
| 401 pri drugih zahtevah | `TokenAuthenticator` z osvežilnim žetonom pridobi nov dostopni žeton in zahtevo ponovi. Če osvežitev ne uspe, izbriše žetona, zaslon pa prikaže »Seja je potekla, prijavi se znova.« |
| 403 Forbidden (napačna vloga) | Prikaže »Za to dejanje nimaš pravic.« |
| 404 Not Found (rezervacija ne obstaja več ali nima več pravega statusa) | Prikaže »Zahteva ni več veljavna.« in osveži seznam |
| 5xx | Prikaže »Napaka strežnika: ‹koda›« |
| Prekoračen čas (10 s) ali ni povezave | Prikaže »Ni povezave s strežnikom.« z gumbom »Poskusi znova« (NFR-07) |

### 7.2 Firebase Cloud Messaging (samo, če izvedemo US-12)

| | |
|---|---|
| **Namen** | Pošiljanje potisnih obvestil o spremembah statusa rezervacij |
| **Dokumentacija** | https://firebase.google.com/docs/cloud-messaging |
| **Avtentikacija** | Strežnik: servisni račun Google (OAuth 2.0). Aplikacija: konfiguracija `google-services.json` |
| **Omejitve** | Brezplačno, brez omejitve števila obvestil za naš obseg |

Za to bi na strežnik dodali pot `POST /api/naprave/`, kamor aplikacija po prijavi pošlje žeton FCM. Strežnik ob spremembi statusa rezervacije pošlje sporočilo na `POST https://fcm.googleapis.com/v1/projects/{projekt}/messages:send`. Če pošiljanje ne uspe, strežnik napako zapiše v dnevnik, sprememba statusa pa vseeno ostane shranjena.

### API-ji naprave

| API | Dovoljenje | Za kaj |
|---|---|---|
| Omrežje | `INTERNET` | Komunikacija z REST API |
| Obvestila (samo US-12) | `POST_NOTIFICATIONS` (Android 13 ali novejši) | Prikaz potisnih obvestil |

Kamere, lokacije in drugih senzorjev aplikacija ne uporablja.

---

## 8. Dinamika

### 8.1 Prijava uporabnika

```mermaid
sequenceDiagram
    actor U as Uporabnik
    participant A as Aplikacija
    participant T as TokenStorage
    participant S as REST API
    U->>A: vnese uporabniško ime in geslo, izbere Prijava
    A->>S: POST /api/token/ {username, password}
    alt uspeh
        S-->>A: 200 {access, refresh}
        A->>T: saveTokens(access, refresh), šifrirano z ključem iz Keystore
        A-->>U: zaslon Termini
    else napačni podatki
        S-->>A: 401 {detail}
        A-->>U: »Napačno uporabniško ime ali geslo.«
    else ni povezave ali prekoračen čas
        A-->>U: »Povezava s strežnikom ni mogoča«
    end
```

### 8.2 Nalaganje mreže terminov z osvežitvijo žetona

`TerminiRepository` pošlje tri zahteve hkrati. Prikazana je ena; ostali dve (`/api/igrisca/` in `/api/moje-rezervacije/`) potekata enako.

```mermaid
sequenceDiagram
    actor U as Stranka
    participant A as Aplikacija
    participant O as OkHttp z AuthInterceptor in TokenAuthenticator
    participant S as REST API
    U->>A: izbere dan na traku dni
    A->>O: GET /api/rezervacije/?datum=2026-12-18
    O->>S: zahteva z Authorization: Bearer access
    alt dostopni žeton velja
        S-->>O: 200 seznam rezervacij
    else dostopni žeton je potekel
        S-->>O: 401
        O->>S: POST /api/token/refresh/ {refresh}
        alt osvežitev uspe
            S-->>O: 200 {access}
            O->>S: ponovi zahtevo z novim žetonom
            S-->>O: 200 seznam rezervacij
        else osvežilni žeton ne velja več
            S-->>O: 401
            O-->>A: 401, žetona izbrisana
            A-->>U: »Seja je potekla, prijavi se znova.«
        end
    end
    O-->>A: igrišča, rezervacije, moje rezervacije
    A-->>U: mreža terminov (algoritem 8.4)
    Note over A,U: brez povezave: »Ni povezave s strežnikom.« in »Poskusi znova«
```

### 8.3 Stanja: Rezervacija

Rezervacija brez trenerja je takoj potrjena, rezervacija s trenerjem čaka na odločitev trenerja. Trener lahko odloča samo o rezervacijah s statusom Čakajoča (sicer strežnik vrne 404) in ne more potrditi treninga, ki se prekriva z drugim njegovim potrjenim treningom. Strežnik dovoli preklic vsake rezervacije s statusom Potrjena ali Čakajoča; aplikacija gumb »Prekliči« prikaže samo pri rezervacijah, ki se še niso začele. Zavrnjena in preklicana rezervacija ne zasedata termina.

```mermaid
stateDiagram-v2
    state "Potrjena" as Potrjena
    state "Čakajoča" as Cakajoca
    state "Zavrnjena" as Zavrnjena
    state "Preklicana" as Preklicana
    [*] --> Potrjena : stranka odda rezervacijo brez trenerja
    [*] --> Cakajoca : stranka odda rezervacijo s trenerjem
    Cakajoca --> Potrjena : trener potrdi
    Cakajoca --> Zavrnjena : trener zavrne
    Cakajoca --> Preklicana : stranka prekliče
    Potrjena --> Preklicana : stranka prekliče
    Potrjena --> [*] : termin mine
    Zavrnjena --> [*]
    Preklicana --> [*]
```

### 8.4 Algoritem: stanje celice v mreži terminov

Izvede ga aplikacija v `TerminiRepository.mreza()`, iz podatkov treh zahtev API-ja. Pravilo je enako kot v spletni aplikaciji (`views.grid`).

- **Vhod:** `datum` (string `YYYY-MM-DD`), seznam aktivnih igrišč (`/api/igrisca/`), aktivne rezervacije tega dne (`/api/rezervacije/?datum=`), id-ji rezervacij prijavljenega uporabnika (`/api/moje-rezervacije/`), trenutni lokalni čas naprave.
- **Izhod:** za vsako uro od `08:00` do `21:00` in vsako igrišče eno stanje (`StanjeTermina`): `PRETEKLOST`, `PROSTO`, `MOJE`, `CAKAJOCA` ali `ZASEDENO`.
- **Pravilo** (prvo pravilo, ki velja, določi stanje):

```text
r = rezervacija na tem igrišču, za katero velja r.ura_zacetek ≤ ura < r.ura_konec
če se termin datum + ura že začel             → PRETEKLOST
če r ne obstaja                               → PROSTO
če je r.id med id-ji mojih rezervacij         → MOJE
če r.status = cakajoca                        → CAKAJOCA
sicer                                         → ZASEDENO
```

  Ure primerjamo kot nize oblike `HH:MM` (prvih 5 znakov iz `"10:00:00"`); ker imajo vodilne ničle, je abecedni vrstni red enak časovnemu.
- **Robni primeri:**
  - ni aktivnih igrišč: namesto mreže se izpiše »Ni aktivnih igrišč.«;
  - za današnji dan je termin ob trenutni uri »preteklost«, če je minila vsaj ena minuta (ob 10.05 je termin 10.00 že začet);
  - preteklost se računa po uri naprave; če je ura naprave napačna, je oznaka napačna, strežnik pa vseeno ne dovoli rezervacije prekrivajočega termina;
  - ena od treh zahtev ne uspe: prikaže se napaka in gumb »Poskusi znova«, delna mreža se ne prikaže.
- **Primer:** 18. 12. 2026 ob 9.30. Na Igrišču 1 je Tinina potrjena rezervacija od 10.00 do 12.00 (id 18), na Igrišču 2 Anina čakajoča rezervacija s trenerjem od 11.00 do 12.00. Tina vidi: 8.00 in 9.00 povsod »—« (preteklost), Igrišče 1 ob 10.00 in 11.00 »Moje«, Igrišče 2 ob 11.00 »Čaka«, vse ostalo »Prosto«. Ana na Igrišču 1 ob 10.00 vidi »Zasedeno«.

### 8.5 Algoritem: preverjanje prekrivanja ob novi rezervaciji

Izvede ga strežnik v `RezervacijaSerializer.validate()` pri `POST /api/rezervacije/`.

- **Vhod:** `igrisca` (int, id), `datum` (date), `ura_zacetek` in `ura_konec` (time), neobvezno `trener` (int) in `oprema` (seznam int).
- **Izhod:** rezervacija se shrani (201) ali napaka 400 s sporočilom.
- **Pravilo:** intervala [z₁, k₁) in [z₂, k₂) se prekrivata, kadar velja z₁ < k₂ in z₂ < k₁.

```text
če ura_zacetek ≥ ura_konec                → 400 »Končna ura mora biti poznejša od začetne ure«
če obstaja rezervacija r na istem igrišču in datumu s statusom potrjena ali cakajoca,
   za katero velja r.ura_zacetek < ura_konec in r.ura_konec > ura_zacetek
                                          → 400 »Izbrani termin je že zaseden. Izberi drugi termin«
sicer shrani; status = cakajoca, če je izbran trener, sicer potrjena
```

- **Robni primeri:**
  - zaporedni rezervaciji (10.00–12.00 in 12.00–13.00) se ne prekrivata, ker 12.00 < 12.00 ne velja;
  - strežnik zaenkrat **ne** preverja: termina v preteklosti, konca po 22.00, zasedenosti trenerja ob oddaji in razpoložljive količine opreme. Za scenarije US-03 (»čez 22.00«), US-04 in US-05 to preverja aplikacija pred oddajo (trajanje do 22.00), preverjanje trenerja in opreme pa je treba dodati na strežnik;
  - nova rezervacija z isto začetno uro, kot jo je imela preklicana, se konča z napako 500 zaradi `unique_together` (razdelek 6).
- **Primer:** Na Igrišču 1 je 18. 12. 2026 potrjena rezervacija od 10.00 do 12.00. Zahteva za 11.00–12.00: 10.00 < 12.00 in 12.00 > 11.00, intervala se prekrivata → 400. Zahteva za 12.00–13.00: 12.00 > 12.00 ne velja → rezervacija se shrani.

---

## 9. Sledljivost

REST API na strežniku (`mobilni_api`) je narejen za zgodbe US-01 do US-11. Stolpec »Stanje« velja za mobilno aplikacijo.

| Zgodba | Prioriteta | Zasloni | Preverjanje | Stanje |
|---|---|---|---|---|
| US-01 | Must | Dobrodošlica, Prijava, Registracija | ročni test po scenarijih, demonstracija na zagovoru | v delu (prijava in odjava narejeni, zaslon Registracija še ni) |
| US-02 | Must | Termini | ročni test po scenarijih (tudi v letalskem načinu) | v delu (zaslon narejen, scenariji še niso preverjeni) |
| US-03 | Must | Termini, Nova rezervacija | ročni test po scenarijih, sočasna rezervacija z dveh emulatorjev | načrtovano |
| US-04 | Should | Nova rezervacija | ročni test po scenarijih | načrtovano (strežnik še ne preverja zasedenosti trenerja) |
| US-05 | Could | Nova rezervacija | ročni test po scenarijih | načrtovano (strežnik še ne preverja količine opreme) |
| US-06 | Should | Cenik | ročni test po scenarijih | načrtovano |
| US-07 | Must | Moje rezervacije | ročni test po scenarijih | načrtovano |
| US-08 | Must | Moje rezervacije | ročni test po scenarijih | načrtovano |
| US-09 | Must | Zahteve za trening | ročni test po scenarijih | načrtovano |
| US-10 | Must | Zahteve za trening | ročni test po scenarijih | načrtovano |
| US-11 | Should | Upravljanje | ročni test po scenarijih | načrtovano |
| US-12 | Could | – (sistemska obvestila) | demonstracija na zagovoru z dvema emulatorjema | načrtovano |

---

## 10. Zgodovina sprememb

| Različica | Datum | Spremembe |
|---|---|---|
| 0.1 | 25. 11. 2026 | Prva različica: uvod, funkcionalne in nefunkcionalne zahteve |
| 0.2 | 25. 11. 2026 | Uporabniški vmesnik, arhitektura, podatkovni model, dinamika in sledljivost na podlagi spletne aplikacije; scenariji z dejanskimi besedili sporočil |
| 0.3 | 17. 12. 2026 | Razdelki 4–9 in `openapi.yaml` usklajeni z dejanskim API-jem (`mobilni_api`, JWT) in kodo aplikacije (Dobrodošlica, Prijava, Termini); NFR za shranjevanje žetonov in minSdk usklajena s kodo; posodobljena sledljivost |

---

## Kontrolni seznam pred oddajo

‹Pred oddajo preverite in nato ta razdelek pobrišite.›

- [ ] Dokument je v repozitoriju kot `docs/SPECIFIKACIJA.md`, repozitorij je javen, `README.md` kaže nanj.
- [ ] Uvod ima vloge, obseg in seznam »izven obsega«.
- [ ] Vsaka zgodba ima oznako, del »da …«, prioriteto MoSCoW in vsaj dva scenarija Given / When / Then.
- [ ] Nefunkcionalne zahteve so merljive in vključujejo varnost, zasebnost in dovoljenja.
- [ ] Vsak zaslon ima skico in seznam zgodb, ki jih pokriva.
- [ ] Diagram konteksta C4 in diagram plasti aplikacije. Diagram vsebnikov, če ima aplikacija strežnik ali zunanje storitve.
- [ ] Podatkovni model (ER diagram ali shema dokumentov) in tabela atributov za vsako entiteto. Jasno je, kje so podatki shranjeni.
- [ ] Vsak zunanji API ima primer zahteve in odgovora ter opis napak. Lasten strežnik: `docs/openapi.yaml`.
- [ ] Vsaj en sekvenčni diagram, z oddaljenimi podatki vsaj dva. Diagram stanj za objekte s statusi, algoritmi z vhodom, izhodom, pravilom in primerom.
- [ ] Razdelki »(če velja)«, ki jih aplikacija nima, imajo en stavek, zakaj ne.
- [ ] Tabela sledljivosti je posodobljena s trenutnim stanjem aplikacije.
- [ ] Diagrami se na GitHubu pravilno izrišejo.
