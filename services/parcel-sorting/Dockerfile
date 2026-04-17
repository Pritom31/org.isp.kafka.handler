FROM registry.access.redhat.com/ubi8/openjdk-21:1.20

WORKDIR /work/
COPY target/*-runner.jar /work/application.jar
EXPOSE 8083
CMD ["java", "-jar", "application.jar"]
