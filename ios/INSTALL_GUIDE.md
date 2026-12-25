# Установка NetSchool MD3 на iPhone (.ipa)

Нативный клиент на Swift + SwiftUI сам перехватывает вход через Госуслуги (`irtech://mobile-app?pincode=...`) прямо внутри приложения и работает напрямую с сервером региона (без проблем с гео-блокировкой Cloudflare).

## Шаг 1. Получить `.ipa`
Собрать `.ipa` можно двумя способами:
1. **Через GitHub Actions (без Mac):** запушить папку `ios/` и `.github/workflows/build-ios.yml` в GitHub → вкладка **Actions** → **Build iOS IPA** → скачать готовый `NetSchoolMD3.ipa` из Artifacts.
2. **Локально на Mac (если есть Xcode):**
   ```bash
   brew install xcodegen
   cd ios/NetSchoolMD3 && xcodegen generate
   xcodebuild -project NetSchoolMD3.xcodeproj -scheme NetSchoolMD3 -configuration Release -sdk iphoneos CODE_SIGNING_ALLOWED=NO -derivedDataPath build
   ```

## Шаг 2. Установка на iPhone (без джейлбрейка)

### Способ А — SideStore (удобнее всего, обновление по Wi‑Fi без ПК)
1. На ПК (Windows/Mac) один раз поставь **SideStore** по инструкции с `sidestore.io` (нужен кабель и обычный Apple ID).
2. На iPhone включи **Режим разработчика**: *Настройки → Конфиденциальность и безопасность → Режим разработчика*.
3. Скачай `NetSchoolMD3.ipa` на iPhone → нажми **Поделиться → SideStore** (или `+` внутри SideStore).
4. После установки: *Настройки → Основные → VPN и управление устройством → Доверять своему Apple ID*.

### Способ Б — Sideloadly (быстрая разовая установка с ПК)
1. Скачай **Sideloadly** (`sideloadly.io`) на Windows или Mac.
2. Подключи iPhone по кабелю, перетащи `NetSchoolMD3.ipa` в окно Sideloadly, введи Apple ID и нажми **Start**.
3. На iPhone включи *Режим разработчика* и разреши сертификат в *Настройки → Основные → VPN и управление устройством*.

> **Важно:** С бесплатным Apple ID приложение работает 7 дней, затем нужно нажать **Refresh** в SideStore (прямо с телефона по Wi‑Fi) или переподписать в Sideloadly — данные и вход при этом сохраняются.
