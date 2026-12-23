# Yumigram для Android

Клиент на основе исходников Telegram для Android: тема «Чёрная сакура» и две иконки — котик и сакура. По умолчанию используется котик.

## Сборка

Производственная сборка запускается вручную через GitHub Actions: **Yumigram Android build → Run workflow → compile_only: false**. Текущая конфигурация создаёт APK для ARM64 с пакетом `org.yumigram.messenger.web` и подписывает его постоянным ключом проекта.

Для сборки нужны настроенные секреты GitHub Actions: `TELEGRAM_API_ID`, `TELEGRAM_API_HASH`, `GOOGLE_SERVICES_JSON`, `ANDROID_SIGNING_KEYSTORE_BASE64`, `ANDROID_SIGNING_PASSWORD` и `YUMIGRAM_ARTIFACT_PASSWORD`. Файл Firebase должен содержать конфигурацию для пакета Yumigram. Учётные данные и ключ подписи не должны попадать в репозиторий.

Готовый APK содержит данные Telegram API владельца. Архив сборки в Actions зашифрован; не публикуйте персональный APK и надёжно храните резервную копию ключа подписи: он понадобится для будущих обновлений.

При использовании и распространении исходников соблюдайте условия лицензии и указания Telegram, приведённые в репозитории.
