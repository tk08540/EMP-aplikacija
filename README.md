# MatchPoint – mobilna aplikacija

Android aplikacija (Kotlin, Jetpack Compose) za rezervacijo teniških igrišč, trenerjev in opreme. Uporablja REST API strežnika [RIS_aplikacija](https://github.com/insiderxx/RIS_aplikacija) (Django, aplikacija `mobilni_api`).

Avtorja: Tim Kavčič, Irna Nuhić

## Dokumentacija

- [Funkcionalna specifikacija](docs/SPECIFIKACIJA.md)
- [REST API strežnika (OpenAPI)](docs/openapi.yaml)

## Zagon

1. Zaženi strežnik lokalno (navodila v README repozitorija RIS_aplikacija) z `python manage.py runserver`.
2. V Android Studiu odpri mapo `app/` in zaženi konfiguracijo `app` na emulatorju. Aplikacija kliče strežnik na `http://10.0.2.2:8000/` (`ApiConfig.BASE_URL`).
