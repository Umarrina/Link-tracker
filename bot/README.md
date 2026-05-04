# LinkTracker Bot

## Запуск через IntelliJ IDEA

1. Получите токен бота у [@BotFather](https://t.me/botfather).
2. В корне **всего проекта** (`link-tracker/`) создайте файл `.env` со следующими переменными:

   ``` 
   TELEGRAM_TOKEN=ваш_токен
   SCRAPPER_BASE_URL=http://localhost:8081 
   ```
4. Откройте класс `BotApplication` в модуле `bot` и запустите метод `main`.


## Запуск через терминал

1. Перейдите в корневую папку проекта (`link-tracker`).
2. Установите переменные окружения:

   **Windows PowerShell:**
   ```powershell
   $env:TELEGRAM_TOKEN="ваш_токен"
   $env:SCRAPPER_BASE_URL="http://localhost:8081"
   ```

**Windows cmd:**
   ```cmd
   set TELEGRAM_TOKEN=ваш_токен
   set SCRAPPER_BASE_URL=http://localhost:8081
   ```

**Linux/macOS:**
   ```bash
   export TELEGRAM_TOKEN="ваш_токен"
   export SCRAPPER_BASE_URL="http://localhost:8081"
   ```

3. Запустите приложение через Maven wrapper:

   ```bash
   ./mvnw spring-boot:run -pl bot
   ```

## Запуск тестов

1. В корне проекта создайте файл `.env` (если ещё не создан) с любым фиктивным токеном:
   ```
   TELEGRAM_TOKEN=fake_token_for_tests
   SCRAPPER_BASE_URL=http://localhost:8081
   ```
2. Выполните:
   ```bash
   ./mvnw test -pl bot
   ```
