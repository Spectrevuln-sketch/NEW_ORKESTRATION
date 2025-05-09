#
# conductor:server - Build Conductor Server
#
# ===========================================================================================================
# 0. Builder stage 1
# ===========================================================================================================
FROM openjdk:17-bullseye AS builder

LABEL maintainer="Orkes OSS <oss@orkes.io>"

# Copy the project directly onto the image
COPY .. /conductor
WORKDIR /conductor

# Build the server on run
RUN ./gradlew --status
RUN ./gradlew --stop
RUN ./gradlew --status
RUN ./gradlew spotlessApply
RUN ./gradlew build -x test
#RUN ./gradlew build -x :conductor-cassandra-persistence:test
WORKDIR /server/build/libs
RUN ls -ltr


# ===========================================================================================================
# 2. Bin stage
# ===========================================================================================================
FROM alpine:3.19

LABEL maintainer="Orkes OSS <oss@orkes.io>"

# Make app folders
RUN mkdir -p /app/config /app/logs /app/libs

# Copy the compiled output to new image
COPY docker/server/bin /app
COPY docker/server/config /app/config
COPY --from=builder /conductor/server/build/libs/*boot*.jar /app/libs/conductor-server.jar

# Copy the files for the server into the app folders
#RUN chmod +x /app/startup.sh

# Set Java memory options
ENV JAVA_OPTS="-Xms24g -Xmx48g"

# List contents for confirmation
RUN ls -ltr

# Start the server (assumes JAR name is known or dynamically handled elsewhere)
CMD ["sh", "-c", "java $JAVA_OPTS -jar /app/libs/conductor-server.jar"]

HEALTHCHECK --interval=60s --timeout=30s --retries=10 CMD curl -I -XGET http://localhost:8080/health || exit 1

#CMD [ "/app/startup.sh" ]
#ENTRYPOINT [ "/bin/sh"]
