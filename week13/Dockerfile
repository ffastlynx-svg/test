FROM eclipse-temurin:17-jdk AS build
WORKDIR /src
COPY week12/PrimeBenchmark.java week12/HousePrices.java ./
RUN javac -encoding UTF-8 -d /classes *.java
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /classes /app/classes
ENTRYPOINT ["java","-Djava.awt.headless=true","-cp","/app/classes"]
