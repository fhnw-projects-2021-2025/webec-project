FROM openjdk:17-alpine
VOLUME /tmp
ADD /target/databasemanager-0.0.1-SNAPSHOT.war databasemanager.war
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-war","/databasemanager.war"]