# Azure TestNG Integration

A reusable Maven library for integrating TestNG with Azure DevOps Test Plans, providing real-time test result publishing.

## Features

- Modular Java framework packaged as Maven JAR
- Custom TestNG listener for real-time result publishing
- Azure DevOps REST API integration
- Custom annotation for Test Case mapping
- Configuration via Maven system properties
- Batching for performance
- Thread-safe for parallel execution

## Project Structure

```
azure-testng-integration/
├── pom.xml
└── src/main/java/com/example/azuretestng/
    ├── annotation/
    │   └── AzureTestCase.java
    ├── client/
    │   └── AzureDevOpsClient.java
    ├── config/
    │   └── AzureConfig.java
    ├── listener/
    │   └── AzureTestListener.java
    ├── model/
    │   ├── TestResult.java
    │   ├── TestRunRequest.java
    │   └── TestRunResponse.java
    └── utils/
        └── BatchProcessor.java
```

## Installation

1. Build the library:
   ```bash
   mvn clean package
   ```

2. Install to local Maven repository:
   ```bash
   mvn install
   ```

## Usage in Your Project

1. Add the dependency to your `pom.xml`:
   ```xml
   <dependency>
       <groupId>com.example</groupId>
       <artifactId>azure-testng-integration</artifactId>
       <version>1.0-SNAPSHOT</version>
   </dependency>
   ```

2. Configure Maven Surefire Plugin to register the listener:
   ```xml
   <build>
       <plugins>
           <plugin>
               <groupId>org.apache.maven.plugins</groupId>
               <artifactId>maven-surefire-plugin</artifactId>
               <version>3.0.0-M9</version>
               <configuration>
                   <listeners>
                       <listener>com.example.azuretestng.listener.AzureTestListener</listener>
                   </listeners>
               </configuration>
           </plugin>
       </plugins>
   </build>
   ```

3. Annotate your test methods:
   ```java
   @Test
   @AzureTestCase(id = 12345)
   public void myTest() {
       // Your test code
   }
   ```

4. Run tests with Azure configuration:
   ```bash
   mvn test -Dazure.org=your-org -Dazure.project=your-project -Dazure.pat=your-pat
   ```

## Configuration

Set the following system properties:

- `azure.org`: Your Azure DevOps organization name
- `azure.project`: Your Azure DevOps project name
- `azure.pat`: Your Personal Access Token with Test Management permissions

## Example

See the `example/` directory for a complete working example.

To run the example:
```bash
cd example
mvn test -Dazure.org=your-org -Dazure.project=your-project -Dazure.pat=your-pat
```

## Enhancements

- **Batching**: Results are batched in groups of 10 or every 30 seconds for performance.
- **Parallel Execution**: Thread-safe implementation supports parallel test execution.
- **Error Handling**: Comprehensive error handling with logging.
- **Attachments**: Can be extended to attach screenshots/logs on failure.

## Dependencies

- TestNG (provided)
- OkHttp for HTTP client
- Jackson for JSON processing
- SLF4J with Logback for logging

## License

This project is provided as-is for demonstration purposes.