FROM eclipse-temurin:25-jdk
RUN java -version
WORKDIR /app
COPY target/ai-agent-*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
