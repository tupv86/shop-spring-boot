# ---- Buoc 1: build file jar ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline
COPY src ./src
RUN ./mvnw -q -B -DskipTests package

# ---- Buoc 2: image chay (chi co JRE + jar) ----
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd -r -u 1001 app && mkdir uploads && chown app uploads
COPY --from=build /app/target/*.jar app.jar
USER app
# Render cap cong qua bien PORT; app doc ${PORT}
EXPOSE 8085
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]