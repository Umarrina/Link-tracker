# LinkTracker

LinkTracker – Telegram-бот, который отслеживает изменения на веб-страницах и оперативно информирует пользователя о них.

Это шаблон проекта, который вам необходимо взять за основу для разработки своей системы.
В данном файле должна находиться инструкция для ассистента по запуску и настройке бота.

Полезную для разработки проекта информацию вы можете найти в файле [HELP.md](./HELP.md).

Создайте в **корне проекта** (`link-tracker/`) файл `.env` с точным содержимым:

```dotenv
TELEGRAM_TOKEN=REMOVED
GITHUB_TOKEN=REMOVED
STACKOVERFLOW_KEY=REMOVED
STACKOVERFLOW_ACCESS_TOKEN=REMOVED
BOT_BASE_URL=http://localhost:8080
SCRAPPER_BASE_URL=http://localhost:8081
DB_NAME=link_tracker
DB_USER=umarrina
DB_PASSWORD=REMOVED
```
### 1. Запуск контейнеров (Windows)

```bash
./mvnw.cmd clean package -DskipTests
docker-compose up -d
````

### 2. Запуск тестов

```bash
./mvnw test
```

Тесты не требуют реальных токенов и поднимают свои тестовые контейнеры автоматически.

