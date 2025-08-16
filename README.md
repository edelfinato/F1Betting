# F1 Betting Application

A Spring Boot application for managing Formula 1 betting. This application fetches F1 race data from OpenF1 API and allows users to place bets on race sessions.

## How to Run the Project

### Prerequisites
- Java 21
- Maven

#### Installing Java 21 and Maven with SDKMAN
[SDKMAN](https://sdkman.io/) is a tool for managing parallel versions of multiple Software Development Kits on most Unix-based systems.

1. Install SDKMAN:
   ```
   curl -s "https://get.sdkman.io" | bash
   source "$HOME/.sdkman/bin/sdkman-init.sh"
   ```

2. Install Java 21:
   ```
   sdk install java 21-open
   ```

3. Install Maven:
   ```
   sdk install maven
   ```

4. Verify installations:
   ```
   java -version
   mvn -version
   ```

### Steps to Run

1. Clone the repository:
   ```
   git clone <repository-url>
   cd F1Betting
   ```

2. Build the project with Maven:
   ```
   ./mvnw clean install
   ```

3. Run the application:
   ```
   ./mvnw spring-boot:run
   ```

4. Access the application:
   - The application runs on `http://localhost:8080`
   - H2 Console is available at `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:f1betting`
     - Username: `sa`
     - Password: (empty)

## Code Structure

The application follows a typical Spring Boot project structure:

```
src/main/java/it/elia/f1betting/
├── F1BettingApplication.java      # Main application entry point
├── config/                        # Configuration classes
├── controller/                    # REST API controllers
│   └── model/                     # Request/response models
├── openf1/                        # OpenF1 API integration
│   ├── client/                    # API client for OpenF1
│   ├── config/                    # OpenF1 specific configuration
│   ├── model/                     # DTOs for OpenF1 API responses
│   └── service/                   # Services that use OpenF1 API
├── persistence/                   # Database related components
│   ├── entity/                    # JPA entities
│   └── repository/                # Spring Data JPA repositories
└── service/                       # Business logic services
    ├── bet/                       # Betting related services
    ├── exception/                 # Custom exceptions
    └── session/                   # F1 session management services
```

Key components:
- **Controllers**: Handle HTTP requests and responses
- **Services**: Contain business logic
- **Repositories**: Interface with the database
- **Entities**: Database tables and relationships
- **DTOs**: Data transfer objects for API communication

## Data Initialization

The application automatically initializes the database with F1 data when it starts:

1. The initialization process begins in `DataInitializationService`, which listens for the `ApplicationReadyEvent` and triggers the asynchronous data loading process.

2. `DataInitializationAsyncService` then:
   - Fetches F1 session data for predefined countries (Italy, United Kingdom, Spain, Monaco) using the `SessionReaderService`
   - Processes the data asynchronously using `CompletableFuture` for parallel execution
   - Stores sessions and drivers through the `SessionWriterService`
   - Handles duplicates by tracking drivers in a concurrent map

3. The data is fetched from OpenF1 API through `SessionReaderOpenF1Service` which implements the `SessionReaderService` interface

4. Once the data is loaded, the application is ready to accept bets on F1 sessions

## Adding a New F1 Data Provider

The application is designed with loose coupling to support different F1 data providers. To add a new provider:

1. **Implement the SessionReaderService Interface**:
   Create a new implementation of `SessionReaderService` interface for your provider:

   ```java
   @Service
   public class SessionReaderNewProviderService implements SessionReaderService {
       
       private final NewProviderClient newProviderClient;
       
       @Override
       public List<SessionResponse> listSessions(String sessionType, Integer year, String country) {
           // Fetch data from your new provider
           // Transform it into SessionResponse objects
           return transformedSessions;
       }
   }
   ```

2. **Create a Client for the New Provider**:
   Similar to the OpenF1Client, create a client to interact with your new API:

   ```java
   @Component
   public class NewProviderClient {
       // Implementation to call the new provider's API
   }
   ```

3. **Configure Spring to Use Your New Implementation**:
   Use Spring's configuration capabilities to determine which implementation to use. For example:

   ```java
   @Configuration
   public class F1ProviderConfig {
       
       @Bean
       @ConditionalOnProperty(name = "f1.provider", havingValue = "newProvider")
       public SessionReaderService sessionReaderNewProviderService(NewProviderClient client) {
           return new SessionReaderNewProviderService(client);
       }
       
       @Bean
       @ConditionalOnProperty(name = "f1.provider", havingValue = "openF1", matchIfMissing = true)
       public SessionReaderService sessionReaderOpenF1Service(OpenF1Client client) {
           return new SessionReaderOpenF1Service(client);
       }
   }
   ```

4. **Update Application Properties**:
   Configure which provider to use in application.properties:
   ```
   f1.provider=newProvider
   ```

### How the Architecture Supports Multiple Providers

The application follows these design principles for loose coupling:

1. **Interface-based Programming**: 
   - The `SessionReaderService` interface defines a contract that any provider implementation must follow
   - The rest of the application depends on this interface, not the concrete implementations

2. **Dependency Injection**:
   - Spring's DI container manages which implementation to use
   - The `DataInitializationAsyncService` depends on the interface, not the implementation

3. **Provider-Specific Packages**:
   - The OpenF1-specific code is contained in its own package structure
   - This separation makes it easy to add new providers without modifying existing code

4. **Data Transformation**:
   - Each provider is responsible for transforming its data format into the common domain model
   - This ensures the rest of the application remains unaffected by provider-specific data structures

By following these patterns, you can add new F1 data providers without modifying the core application logic.

## API Documentation and Testing

### Postman Collection

A Postman collection is included in the project root directory (`F1Betting.postman_collection.json`) that provides example requests for all available API endpoints. This collection makes it easy to test and interact with the application's REST API.

To use the collection:

1. Install [Postman](https://www.postman.com/downloads/) if you don't already have it
2. Import the collection file:
   - Open Postman
   - Click "Import" button
   - Select the `F1 Betting API.postman_collection.json` file
3. Set up your environment:
   - The collection uses a variable `{{baseUrl}}` which is set to `http://localhost:8080/api` by default
   - You can modify this in the collection's variables if your application runs on a different port

The collection includes the following requests:

- **Sessions**
  - List Sessions (with filters for type, year, and country)
  - List All Sessions (without filters)
  - List Sessions by Type (filtered by session type)

- **Bets**
  - Place Bet (example request for placing a bet on a driver)

- **Session Outcomes**
  - Process Session Outcome (record the winner of a session)

Each request includes descriptions, example request bodies (for POST requests), and example responses to help you understand how to use the API.