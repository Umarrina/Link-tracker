# LinkTracker Scrapper

## Запуск через IntelliJ IDEA

1. Получите токены:
    - **GitHub token** (классический, с правами `repo` или `public_repo`)  
      [Инструкция](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens)
    - **StackOverflow key** и **access token**  
      (зарегистрируйте приложение на https://stackoverflow.com/users/signup?returnurl=https%3a%2f%2fstackoverflow.com%2fapps%2foauth%2f)

2. В корне **всего проекта** (`link-tracker/`) создайте файл `.env` со следующими переменными:
   ```
    GITHUB_TOKEN=ваш_github_токен
    STACKOVERFLOW_KEY=ваш_stackoverflow_key
    STACKOVERFLOW_ACCESS_TOKEN=ваш_stackoverflow_access_token
    BOT_BASE_URL=http://localhost:8080
   ```

3. Откройте класс `ScrapperApplication` в модуле `scrapper` и запустите метод `main`.

## Запуск через терминал

1. Перейдите в корневую папку проекта (`link-tracker`).
2. Установите переменные окружения:

   **Windows PowerShell:**
   ```powershell
   $env:GITHUB_TOKEN="ваш_github_токен"
   $env:STACKOVERFLOW_KEY="ваш_stackoverflow_key"
   $env:STACKOVERFLOW_ACCESS_TOKEN="ваш_stackoverflow_access_token"
   $env:BOT_BASE_URL="http://localhost:8080"
   ```

**Windows cmd:**
   ```cmd
   set GITHUB_TOKEN=ваш_github_токен
   set STACKOVERFLOW_KEY=ваш_stackoverflow_key
   set STACKOVERFLOW_ACCESS_TOKEN=ваш_stackoverflow_access_token
   set BOT_BASE_URL=http://localhost:8080
   ```

**Linux/macOS:**
   ```bash
   export GITHUB_TOKEN="ваш_github_токен"
   export STACKOVERFLOW_KEY="ваш_stackoverflow_key"
   export STACKOVERFLOW_ACCESS_TOKEN="ваш_stackoverflow_access_token"
   export BOT_BASE_URL="http://localhost:8080"
   ```

3. Запустите приложение через Maven wrapper:

   ```bash
   ./mvnw spring-boot:run -pl scrapper
   ```

Scrapper будет слушать порт `8081` (по умолчанию).



## Запуск тестов

1. В корне проекта создайте файл `.env` (если ещё не создан) с фиктивными значениями:
   ```
   GITHUB_TOKEN=fake_token
   STACKOVERFLOW_KEY=fake_key
   STACKOVERFLOW_ACCESS_TOKEN=fake_token
   BOT_BASE_URL=http://localhost:8080
   ```
2. Выполните:
   ```bash
   ./mvnw test -pl scrapper
   ```
