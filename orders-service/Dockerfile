FROM openjdk:11-oraclelinux7
VOLUME /tmp

ARG JAR_FILE

EXPOSE 8080

COPY ${JAR_FILE} app.jar

HEALTHCHECK --interval=15s --timeout=5s CMD curl --silent http://localhost:8080/actuator/health | grep -i UP

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -Djava.security.egd=file:/dev/./urandom -jar /app.jar ${0} ${@}"]
