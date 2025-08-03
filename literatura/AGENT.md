# Literatura Project - Spring Boot Application

## Build/Test Commands
- **Build**: `mvn clean compile` or `mvn clean package`
- **Run**: `mvn spring-boot:run` or `java -jar target/literatura-0.0.1-SNAPSHOT.jar`
- **Test**: `mvn test` or `mvn test -Dtest=ClassName` for single test
- **Full build with tests**: `mvn clean install`

## Architecture
- **Framework**: Spring Boot 3.2.3 with Java 17
- **Database**: PostgreSQL with JPA/Hibernate
- **API**: Gutendex books API integration via HttpClient
- **Structure**: Layered architecture (api/, model/, service/, repository/, principal/, config/, ui/, util/)
- **Main class**: `LiteraturaApplication` implements CommandLineRunner for console app

## Code Style Guidelines
- **Package**: `com.melekdev.proyectos.literatura`
- **Imports**: Standard Java imports, Spring annotations (@Service, @Entity, @Autowired, etc.)
- **Naming**: Spanish names (camelCase methods, PascalCase classes)
- **Entities**: JPA entities in model/ package with proper annotations (@Entity, @Table, @Id, @GeneratedValue)
- **Services**: Business logic in service/ package with @Service annotation
- **Records**: Use for DTOs (LibroRecord, AutorRecord)
- **Error handling**: RuntimeException wrapping with Spanish messages
- **Console output**: Spanish text with formatted output methods (imprimirInformacion())
