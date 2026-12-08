FROM maven:3.9.9-eclipse-temurin-21

WORKDIR /app

COPY pom.xml ./
COPY src ./src
COPY config/checkstyle ./config/checkstyle

RUN mvn -B -ntp -DskipTests package

CMD ["mvn", "-B", "-ntp", "test"]
