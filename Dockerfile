# 步骤1: 选择一个基础环境，这里我们选择一个包含 Java 17 的轻量级 Linux 系统
FROM openjdk:17-jdk-slim

# 步骤2: 在集装箱内部创建一个工作目录
WORKDIR /app

# 步骤3: 复制 Maven 相关的文件，并下载依赖项
# 这样可以利用 Docker 的缓存机制，如果代码变了但依赖没变，就不用重新下载
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline

# 步骤4: 复制您项目的所有源代码
COPY src ./src

# 步骤5: 运行 Maven 打包命令，生成 .jar 文件
RUN ./mvnw clean package -DskipTests

# 步骤6: 告诉 Render，当这个集装箱启动时，应该运行什么命令
ENTRYPOINT ["java", "-jar", "target/healthDataBackend-0.0.1-SNAPSHOT.jar"]