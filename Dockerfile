FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY backend/src ./backend/src
COPY frontend ./frontend

RUN mkdir -p out && javac -d out backend/src/*.java

EXPOSE 8080

CMD ["java", "-cp", "out", "SortingServer"]
