# Estágio 1: Build da aplicação usando Maven
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app

# Copia os arquivos do projeto
COPY pom.xml .
COPY src ./src

# Instala o Maven na imagem de build e compila o projeto gerando o JAR
RUN apt-get update && apt-get install -y maven
RUN mvn clean package -DskipTests

# Estágio 2: Imagem final leve apenas com o Java Runtime
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Cria a pasta de uploads para as fotos
RUN mkdir -p uploads

# Copia o arquivo .jar gerado no estágio de build
COPY --from=build /app/target/*.jar app.jar

# Define a porta padrão
EXPOSE 8080

# Comando para rodar a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]
