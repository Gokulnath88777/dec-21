# stage 1:
from maven:3.9-eclipse-temurin-17 as build
# make the /build working folder inside this stage
workdir /build
# copy pom.xml fro backer folder to build
copy pom.xml .
# copy java source code int o the /build/src
copy src ./src
# -B batch  mode 
run mvn -B clean package -DskipTests


# stage 2: a brad new image with only java run time environment , no maven
from eclipse-temurin:17-jre
# working folder 
workdir /app
# take only app.jar from the build stage 
copy --from=build /build/target/app.jar app.jar
# listen on 8080
expose 8080
#the command that runs when the container starts 
entrypoint ["java","-jar","app.jar"]
