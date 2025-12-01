# Azure Speech TTS Java 示例

通过 WebSocket 连接 Azure 认知服务容器进行文本转语音(TTS)合成。

## 项目简介

本项目演示了如何使用 Java 连接 Azure 认知服务的神经网络文本转语音(Neural TTS)容器,实现中文语音合成功能。

## 环境要求

- Java 8 或更高版本
- Maven 3.x
- Docker (用于运行 TTS 容器)

## 容器运行方法

使用以下 Docker 命令启动 Azure 神经网络 TTS 容器:

```bash
docker pull mcr.microsoft.com/azure-cognitive-services/speechservices/neural-text-to-speech:4.0.0-preview-amd64-zh-cn-xiaoxiaoneural
docker run --rm -it -p 5000:5000 --memory 12g --cpus 6 \
  mcr.microsoft.com/azure-cognitive-services/speechservices/neural-text-to-speech:4.0.0-preview-amd64-zh-cn-xiaoxiaoneural \
  Eula=accept \
  Billing=https://eastus.api.cognitive.microsoft.com \
  ApiKey=<your-api-key>
```

**注意**: 
- 容器会通过 `ApiKey` 和 `Billing` 地址进行鉴权和计费
- 请将 `<your-api-key>` 替换为您的 Azure Speech 服务密钥
- 容器需要至少 12GB 内存和 6 个 CPU 核心

## 项目配置

### 依赖项

项目使用 Azure 认知服务 Speech SDK,在 `pom.xml` 中配置 Maven 依赖。

### 端点配置

在 `SpeechSynthesis.java` 中配置容器端点:

```java
private static String endpoint = "ws://<your-container-ip>:5000/";
```

将 `<your-container-ip>` 替换为运行容器的服务器 IP 地址(本地运行使用 `localhost` 或 `127.0.0.1`)。

### 语音配置

当前配置使用中文(中国)女声 - 晓晓(Xiaoxiao):

```java
speechConfig.setSpeechSynthesisVoiceName("zh-CN-XiaoxiaoNeural");
```

## 构建项目

使用 Maven 构建项目:

```bash
mvn clean package
```

## 运行程序

构建成功后,运行主类:

```bash
java -cp target/speech-tts-1.0-SNAPSHOT.jar com.azure.speech.tts.SpeechSynthesis
```

或使用 Maven 运行:

```bash
mvn exec:java -Dexec.mainClass="com.azure.speech.tts.SpeechSynthesis"
```

## 使用说明

1. 启动程序后,会提示输入要合成的文本:
   ```
   Enter some text that you want to speak >
   ```

2. 输入中文文本,按回车键

3. 程序会将文本发送到 TTS 容器,并通过默认扬声器播放合成的语音

4. 合成成功会显示:
   ```
   Speech synthesized to speaker for text [您输入的文本]
   ```

## 代码说明

### 核心实现

项目使用 Azure Speech SDK 的关键步骤:

1. **创建 Speech 配置**:
   ```java
   SpeechConfig speechConfig = SpeechConfig.fromHost(new URI(endpoint));
   ```
   使用 `fromHost()` 方法连接到容器端点(无需 API 密钥,因为容器本身已鉴权)

2. **设置语音**:
   ```java
   speechConfig.setSpeechSynthesisVoiceName("zh-CN-XiaoxiaoNeural");
   ```

3. **创建合成器**:
   ```java
   SpeechSynthesizer speechSynthesizer = new SpeechSynthesizer(speechConfig);
   ```

4. **异步合成语音**:
   ```java
   SpeechSynthesisResult result = speechSynthesizer.SpeakTextAsync(text).get();
   ```

### 错误处理

程序包含完整的错误处理逻辑:
- 检查合成结果状态 (`ResultReason.SynthesizingAudioCompleted`)
- 捕获取消事件并输出详细错误信息
- 显示错误代码和错误详情

## 参考文档

- [Azure Speech 服务容器 - Neural TTS](https://learn.microsoft.com/en-us/azure/ai-services/speech-service/speech-container-ntts?tabs=container&pivots=programming-language-java)
- [Azure Speech SDK for Java](https://learn.microsoft.com/en-us/java/api/overview/azure/cognitiveservices/client/speechservice)

## 注意事项

- 确保 Docker 容器正在运行且端口 5000 可访问
- 容器首次启动可能需要较长时间
- 如遇到连接问题,请检查防火墙设置和网络连接
- 空输入会直接退出程序
