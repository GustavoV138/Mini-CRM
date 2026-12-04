# Build Stage
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app

# Copia arquivos do wrapper e pom para cache eficiente de dependências
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline -B

# Copia código-fonte e realiza o build
COPY src ./src
RUN ./mvnw clean package -DskipTests -B

# Runtime Stage
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Cria usuário e grupo não-root para execução segura
RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser

COPY --from=build /app/target/*.jar app.jar
RUN chown appuser:appgroup app.jar

USER appuser

ENV SPRING_PROFILES_ACTIVE=demo
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xss512k"

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
