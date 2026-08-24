# ---------- Build Stage ----------
FROM eclipse-temurin:21-jdk-jammy AS builder

WORKDIR /app

# Once sadece bagimlilik dosyalari kopyalanir; Docker layer cache ile
# kaynak kod degisince bagimliliklarin tekrar indirilmesi engellenir.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B -q

# Kaynak kodu kopyala ve derle (testler atlanir)
COPY src ./src
RUN ./mvnw clean package -DskipTests -B -q

# ---------- Runtime Stage ----------
FROM eclipse-temurin:21-jre-jammy AS runtime

RUN groupadd --system arasor && useradd --system --gid arasor arasor

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

USER arasor

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
