# LinkTracker

LinkTracker – Telegram-бот, который отслеживает изменения на веб-страницах и оперативно информирует пользователя о них.

Это шаблон проекта, который вам необходимо взять за основу для разработки своей системы.
В данном файле должна находиться инструкция для ассистента по запуску и настройке бота.

Полезную для разработки проекта информацию вы можете найти в файле [HELP.md](./HELP.md).

Создайте в **корне проекта** (`link-tracker/`) файл `.env` с точным содержимым:

```dotenv
TELEGRAM_TOKEN=
GITHUB_TOKEN=
STACKOVERFLOW_KEY=
STACKOVERFLOW_ACCESS_KEY=
BOT_BASE_URL=
SCRAPPER_BASE_URL=
DB_NAME=
DB_USER=
DB_PASSWORD=
NOTIFICATION_MODE=
KAFKA_BOOTSTRAP_SERVERS=
HUGGINGFACE_TOKEN=
```

### 1. Запуск контейнеров (Windows)

```bash
docker-compose down -v

./mvnw.cmd clean package -DskipTests

docker-compose up -d
```

### 2. Запуск тестов

```bash
./mvnw test
```

Тесты не требуют реальных токенов и поднимают свои тестовые контейнеры автоматически.

