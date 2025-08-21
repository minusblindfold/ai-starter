
# AI Starter Project

<div align="center">
<img src="src/main/resources/static/images/logo.svg" alt="AI Starter Logo" width="80" height="80">
</div>

## 🚀 Features

- **AI-Powered Chat Interface**: Modern chat widget with Azure OpenAI integration
- **RAG Implementation**: Upload text documents and query them using vector similarity search
- **Tool Integration**: Calculator tools demonstrating function calling capabilities
- **Chat History & Analytics**: Track conversations and view usage statistics
- **Vector Database**: PostgreSQL with PGVector extension for document embeddings

## 🏗️ Architecture Overview

### Application Structure

```
src/main/java/com/pcc/
├── Application.java                    # Main Spring Boot application entry point
├── controller/                         # REST controllers handling web requests
│   ├── ChatController.java            # Chat interface and message handling
│   ├── ChatMetricsController.java     # Chat analytics and statistics endpoints
│   └── RagController.java             # Document upload and RAG functionality
├── service/                           # Business logic and service layer
│   ├── AzureChatService.java          # Azure OpenAI integration and chat processing
│   ├── ChatLogService.java            # Chat history management and persistence
│   └── VectorStoreService.java        # Document processing and vector storage
├── entity/                            # JPA entities for database mapping
│   └── ChatLog.java                   # Chat message persistence entity
├── repository/                        # Data access layer
│   └── ChatLogRepository.java         # JPA repository for chat logs
├── tools/                             # AI function tools
│   └── CalculatorTools.java           # Mathematical operations for AI
└── constants/                         # Application constants
    ├── NavigationConstants.java       # View names and navigation
    ├── WebConstants.java              # Web-related constants
    ├── StatusConstants.java           # Status and response constants
    ├── MetricsConstants.java          # Analytics constants
    └── PromptConstants.java            # AI prompt templates
```

### Key Components

#### Controllers
- **ChatController**: Handles chat interface rendering and message processing
- **ChatMetricsController**: Provides analytics endpoints for chat statistics
- **RagController**: Manages document uploads and vector database operations

#### Services
- **AzureChatService**: Core AI integration with Azure OpenAI, handles message processing and tool execution
- **ChatLogService**: Manages chat history persistence and retrieval
- **VectorStoreService**: Processes documents into chunks, manages vector embeddings

#### Tools (MCP Function Calling)
- **CalculatorTools**: Demonstrates Spring AI's function calling capabilities with mathematical operations

## 🛠️ Setup Instructions

### Prerequisites

- Java 17+
- Docker and Docker Compose
- Azure OpenAI API key and endpoint

### 1. Clone and Setup

```bash
git clone <repository-url>
cd ai-starter
```

### 2. Database Setup with Docker

Start the PostgreSQL database with PGVector extension:

```bash
docker-compose up -d
```

This creates a PostgreSQL container with:
- **Database**: `db`
- **Username**: `user`
- **Password**: `s3cr3t`
- **Port**: `5432`
- **Extensions**: PGVector for vector similarity search

### 3. Azure OpenAI Configuration

Create or update `src/main/resources/application-local.properties`:

```properties
spring.ai.azure.openai.api-key=YOUR_AZURE_OPENAI_API_KEY
spring.ai.azure.openai.endpoint=https://YOUR-RESOURCE.openai.azure.com/
```

### 4. Run the Application

```bash
./gradlew bootRun
```

The application will be available at `http://localhost:8080`

### 5. Build for Production

```bash
./gradlew build
java -jar build/libs/ai-starter-0.0.1-SNAPSHOT.jar
```

## 🗄️ Database Structure

### Tables

#### chat_logs
Stores all chat interactions:
```sql
CREATE TABLE chat_logs (
    id BIGSERIAL PRIMARY KEY,
    session_id VARCHAR(255) NOT NULL,
    user_message TEXT NOT NULL,
    assistant_response TEXT NOT NULL,
    response_time_ms INTEGER,
    token_usage INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) DEFAULT 'COMPLETED'
);
```

#### vector_store
Managed by Spring AI PGVector integration: (These will be automatically created by the application)
```sql
CREATE TABLE vector_store (
    id UUID PRIMARY KEY,
    content TEXT NOT NULL,
    metadata JSONB,
    embedding VECTOR(1536)  -- Azure OpenAI ada-002 embedding dimension
);
```

### Database Configuration

Connection details from `compose.yaml`:
- **Host**: localhost
- **Port**: 5432
- **Database**: db
- **Username**: user
- **Password**: s3cr3t

The application automatically creates tables using JPA/Hibernate schema generation.

## 🔧 MCP Integration & Tools

This project demonstrates **Model Context Protocol (MCP)** concepts through Spring AI's function calling capabilities:

### Calculator Tools Example

```java
@Service
public class CalculatorTools {
    
    @Tool(description = "Add two numbers together")
    public double add(int a, int b) {
        return a + b;
    }
    
    @Tool(description = "Multiply two numbers")
    public double multiply(int a, int b) {
        return a * b;
    }
    // ... more tools
}
```

### How Tools Work

1. **Registration**: Tools are automatically registered with the AI model via Spring's `@Tool` annotation
2. **Discovery**: The AI can discover available tools and their descriptions
3. **Execution**: When the AI needs to perform calculations, it calls the appropriate tool
4. **Integration**: Results are seamlessly integrated into the conversation

### Adding New Tools

To add new AI capabilities:

1. Create a new service class in `com.pcc.tools`
2. Annotate methods with `@Tool(description = "...")`
3. Spring AI automatically registers and makes them available to the AI

Example:
```java
@Service
public class WeatherTools {
    
    @Tool(description = "Get current weather for a city")
    public String getCurrentWeather(String city) {
        // Implementation here
        return "Weather data for " + city;
    }
}
```

## 🌐 Application Pages

### Chat Interface (`/`)
- Modern chat widget with floating button
- Real-time message exchange with AI
- Tool integration for calculations
- Chat history persistence

### History & Analytics (`/history`)
- View past conversations
- Usage statistics and metrics
- Response time analytics

### RAG Document Upload (`/rag`)
- Upload `.txt` files for knowledge base
- Automatic text chunking (200 characters)
- Vector embedding generation
- Clear knowledge base functionality

## 🔌 API Endpoints

### Chat APIs
- `POST /api/chat/send` - Send message to AI
- `GET /api/chat/metrics` - Get chat statistics

### RAG APIs
- `POST /api/rag/upload` - Upload document to vector database
- `DELETE /api/rag/clear` - Clear entire knowledge base
- `GET /api/rag/status` - Get knowledge base statistics
- `GET /api/rag/recent-files` - List recently uploaded files

## 🎨 Frontend Technologies

- **HTML5**: Semantic markup with Thymeleaf templating
- **CSS3**: Modern styling with flexbox/grid layouts
- **JavaScript ES6+**: Async/await, fetch API, DOM manipulation

### Static Resources Structure
```
src/main/resources/static/
├── css/
│   ├── chat.css           # Chat widget styling
│   ├── history.css        # Analytics page styling
│   ├── navigation.css     # Navigation bar styling
│   └── rag.css           # Document upload page styling
└── js/
    ├── chat.js           # Chat functionality
    ├── history.js        # Analytics and metrics
    └── rag.js           # File upload and processing
```

## 🧪 Testing

Run the test suite:
```bash
./gradlew test
```

The project includes:
- Unit tests for services and controllers
- Integration tests with H2 in-memory database
- Mock-based testing for external dependencies

## 🚀 Development Tips

### Local Development
- Use `application-local.properties` for local configuration
- Docker Compose automatically starts/stops with the application
- Hot reload is enabled for static resources

### Adding New Features
1. Create controller for new endpoints
2. Implement service layer for business logic
3. Add entity and repository if data persistence is needed
4. Create corresponding HTML templates and static resources

### Debugging
- Enable debug logging in `application.properties`:
```properties
logging.level.com.pcc=DEBUG
logging.level.org.springframework.ai=DEBUG
```

---

**Quick Start Checklist:**
- [ ] Clone repository
- [ ] Start Docker containers (`docker-compose up -d`)
- [ ] Configure Azure OpenAI credentials
- [ ] Run application (`./gradlew bootRun`)
- [ ] Open `http://localhost:8080`
- [ ] Try the chat interface
- [ ] Upload a document via RAG page
- [ ] Explore analytics in History page

This starter project provides a solid foundation for building AI-powered applications with Spring Boot and Azure OpenAI. Extend it with your own tools, integrations, and business logic!

Good luck!