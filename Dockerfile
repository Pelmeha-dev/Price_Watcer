# -------------------- build stage --------------------
FROM maven:3.9.4-eclipse-temurin-17 AS build
WORKDIR /app

# копируем только pom сначала (ускоряет кеширование слоёв)
COPY pom.xml .
# если есть files с настройками/шаблонами, можно скопировать их тоже
RUN mvn -q -DskipTests dependency:go-offline

# затем копируем исходники и собираем
COPY src ./src
RUN mvn -DskipTests -DskipITs package

# -------------------- runtime stage --------------------
FROM eclipse-temurin:17-jre
WORKDIR /app

# необязательное: задаём небезопасного пользователя
# RUN groupadd -r appuser && useradd -r -g appuser appuser

# копируем собранный jar из build stage
COPY --from=build /app/target/*.jar app.jar

# окружение (можно переопределить при запуске)
ENV JAVA_OPTS=""
ENV SPRING_PROFILES_ACTIVE=dev

# healthcheck (опционально)
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

EXPOSE 8080

# запускаем с возможностью передать JVM-опции через переменную окружения
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
