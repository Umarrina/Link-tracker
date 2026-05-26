set JAVA_OPTS=-Dspring.kafka.bootstrap-servers=localhost:9092,localhost:9093,localhost:9094

start "Scrapper" cmd /k java %JAVA_OPTS% -jar scrapper\target\scrapper-0.0.1.jar
timeout /t 5 /nobreak >nul
start "Bot" cmd /k java %JAVA_OPTS% -jar bot\target\bot-0.0.1.jar
