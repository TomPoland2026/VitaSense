# VitaSense

**Eksperymentalna aplikacja Android do monitorowania sygnałów związanych z pracą serca i oddychaniem, działająca lokalnie.**

## Funkcje wersji 5.9 Smart Health

- Pomiar hybrydowy: mikrofon, akcelerometr (SCG) i żyroskop (GCG).
- Analiza okresowości sygnałów mechanicznych, adaptacyjne wykrywanie impulsów i porównanie SCG/GCG.
- Analiza widma metodą Welcha, wykresy sygnałów XYZ, widmo i spektrogram.
- Osobne tryby pomiaru serca i oddechu (60 sekund) oraz tryb nocny do 8 godzin.
- Eksperymentalny pomiar pulsu optycznego (PPG) za pomocą aparatu.
- Diagnostyka czujników i wybór żądanej częstotliwości próbkowania: 100, 200 lub 400 Hz oraz tryb automatyczny (rzeczywista częstotliwość zależy od urządzenia).
- Historia lokalna, porównanie pomiarów, eksport PDF i surowych danych CSV.
- Odsłuch nagrań, odczyt głosowy wyników, dziennik objawów i przypomnienia o lekach.
- Import tętna przez Health Connect oraz ręczne zapisy ciśnienia i saturacji.

## Jak wykonać pomiar

1. Uruchom tryb Serce Hybrid i połóż telefon płasko na klatce piersiowej, leżąc spokojnie. Nie uciskaj klatki piersiowej.
2. Pozostań nieruchomo przez 60 sekund i sprawdź jakość sygnału.
3. Porównaj wynik z niezależnym pomiarem pulsu. W trybie oddechu połóż telefon blisko głowy, nie pod poduszką.

## Pobieranie

- [GitHub Releases](https://github.com/TomPoland2026/VitaSense/releases)
- [GitHub Actions](https://github.com/TomPoland2026/VitaSense/actions)

Wymagania: Android 8.0 (API 26) lub nowszy. Dostępność funkcji zależy od sprzętu i uprawnień.

## Plan rozwoju — 6.0 Ultra Adaptive

Planowane, jeszcze niepotwierdzone jako wydane: adaptacyjna kalibracja, lepsza fuzja czujników i odrzucanie ruchu, niezależna ocena jakości tętna i oddechu, czytelniejsze szacunki BPM oraz raporty. Nie należy traktować tej sekcji jako listy ukończonych funkcji.

## Bezpieczeństwo i prywatność

VitaSense nie jest wyrobem medycznym ani EKG. Okresowość mechaniczna nie potwierdza tętna; ruch i oddychanie mogą zakłócać pomiar. Wynik nie pozwala rozpoznać ani wykluczyć arytmii lub innych chorób. W przypadku bólu w klatce piersiowej lub nasilonej duszności nie czekaj na pomiar. Nagrania i historia są przechowywane lokalnie; użytkownik może eksportować dane. Funkcje klinicznej klasyfikacji wymagają walidacji.

---

## English

VitaSense is an experimental Android application for locally monitoring signals associated with cardiac activity and breathing. Version 5.9 includes hybrid microphone, accelerometer (SCG) and gyroscope (GCG) measurements, spectral analysis, optical pulse estimation, breathing and overnight modes, sensor diagnostics, local history, PDF/CSV export, and Health Connect heart-rate import. Android 8.0 or later is required.

Version 6.0 Ultra Adaptive is planned, not confirmed released. See [Releases](https://github.com/TomPoland2026/VitaSense/releases) for available builds.

VitaSense is not a medical device or ECG and cannot diagnose or rule out heart disease or arrhythmia. Motion and sensor limitations can affect estimates.
