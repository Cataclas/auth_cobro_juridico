FROM openjdk:17-jdk-slim
VOLUME /tmp
EXPOSE 9001

RUN groupadd -r appuser && useradd -r -g appuser appuser

ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar

RUN chown appuser:appuser app.jar

USER appuser

ENV JAVA_OPTS="-Xmx256m -Xms128m -XX:+UseG1GC -XX:+UseContainerSupport"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app.jar"]