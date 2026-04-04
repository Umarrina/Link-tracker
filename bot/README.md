# LinkTracker Bot

## Запуск бота через Idea

1. Получите токен бота у [@BotFather](https://t.me/botfather).
2. В корне проекта создайте файл `.env` со строкой:

```
TELEGRAM_TOKEN=ваш_токен
```

3. Откройте класс `BotApplication` в модуле `bot` и запустите метод `main`.

Если бот не отвечает, проверьте, что в конфигурации запуска IDEA правильно передаётся переменная окружения:
- Откройте `Run` → `Edit Configurations`.
- В поле `Environment variables` добавьте `TELEGRAM_TOKEN=ваш_токен`.

## Запуск бота через терминал

1. Убедитесь, что вы находитесь в корневой папке проекта (`linkEntity-tracker`).
2. Установите переменную окружения `TELEGRAM_TOKEN`:

- **Windows PowerShell**:

  ```powershell
  $env:TELEGRAM_TOKEN="ваш_токен"
  ```
- **Windows cmd**:

  ```cmd
  set TELEGRAM_TOKEN=ваш_токен
  ```
- **Linux/macOS**:

  ```bash
  export TELEGRAM_TOKEN=ваш_токен
  ```

3. Перейдите в папку модуля `bot`:

```bash
cd bot
```

4. Запустите приложение через Maven wrapper:

```bash
../mvnw spring-boot:run
```

Бот начнёт работу и автоматически установит меню команд (/start и /help).

## Запуск тестов

1. Создайте файл .env в корне модуля bot с таким содержимым:

```
TELEGRAM_TOKEN=fake_token_for_tests
```

2. Запустите тесты напрямую в IDEA или с помощью команды:

```bash
mvn test
```

