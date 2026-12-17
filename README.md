# Pomoc Rolas – Viewer Android

Viewer zdalnej pomocy Rolas Electronics na Androida. Serwisant wpisuje
sześciocyfrowy numer ID podany przez klienta, a aplikacja łączy się przez
repeater UltraVNC (Mode II) z szyfrowaniem **UltraVNC SecureVNCPlugin** –
dokładnie tak jak Viewery UltraVNC na Windows. Działa z klientami:

- [Pomoc Rolas – Windows](https://github.com/rolaselectronics/pomoc-rolas)
- [Pomoc Rolas – Android Klient](https://github.com/rolaselectronics/pomoc-rolas-android-client)

Aplikacja to [bVNC](https://github.com/iiordanov/remote-desktop-clients)
(Iordan Iordanov, GPL-3.0) zbudowany jako „Custom VNC client” z dodanym ekranem
startowym Pomoc Rolas (`CustomVnc-app/src/main/java/pl/rolas/pomoc/viewer/`).
Pełny interfejs bVNC jest dostępny pod przyciskiem *Zaawansowane (bVNC)*.

## Budowanie

APK buduje GitHub Actions (`.github/workflows/build.yml`). Sekrety repozytorium
(*Settings → Secrets and variables → Actions*):

| Sekret | Opis |
|---|---|
| `ROLAS_DOWNLOAD_PASSWORD` | hasło do zaszyfrowanego archiwum z gotowym APK (inne niż hasło dostępu) |
| `ROLAS_ACCESS_PASSWORD` | hasło VNC = passphrase SecureVNC (to samo co w kliencie Windows) |
| `ROLAS_REPEATER_HOST` | adres repetera |
| `ROLAS_REPEATER_VIEWER_PORT` | port repetera dla Viewerów (domyślnie 5901) |

Opcjonalnie podpis (aktualizacje bez odinstalowania): `ROLAS_KEYSTORE_B64`,
`ROLAS_KEYSTORE_PASSWORD`, `ROLAS_KEY_ALIAS`, `ROLAS_KEY_PASSWORD`.

Gotowy, skonfigurowany APK zawiera adres serwera i hasło, dlatego **nigdy nie jest publikowany jawnie**:
w zakładce **Actions** (sekcja *Artifacts*) jest tylko zaszyfrowane archiwum `.7z` (AES-256).
Otwiera się je w 7-Zip hasłem z sekretu `ROLAS_DOWNLOAD_PASSWORD`.

## Licencja

GPL-3.0 (plik `LICENSE`), jak bVNC. Oryginalny README: `doc/bVNC-README.md`.
