# Jarvis - Project Structure

This document describes the organized file structure of the Jarvis project.

## Directory Tree

```
jarvis/
├── .mvn/                          # Maven Wrapper configuration
│   └── wrapper/
│       ├── maven-wrapper.jar      # Maven Wrapper JAR
│       └── maven-wrapper.properties
│
├── docs/                          # Documentation
│   └── PROJECT_STRUCTURE.md       # This file
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── voiceassistant/
│   │   │           ├── JarvisApplication.java    # Spring Boot main class
│   │   │           ├── controller/                  # REST Controllers
│   │   │           │   └── MessageController.java
│   │   │           ├── model/                        # Data Transfer Objects
│   │   │           │   ├── MessageRequest.java
│   │   │           │   └── MessageResponse.java
│   │   │           └── service/                      # Business Logic
│   │   │               ├── ResponseService.java      # Response generation (OpenAI + fallback)
│   │   │               ├── SafetyService.java        # Crisis detection
│   │   │               └── SessionService.java       # Session management
│   │   │
│   │   └── resources/
│   │       ├── application.properties                # Application configuration
│   │       └── static/                              # Frontend static files
│   │           ├── index.html                        # Main HTML page
│   │           ├── css/
│   │           │   └── styles.css                   # Custom CSS styles
│   │           └── js/
│   │               └── app.js                        # Frontend JavaScript
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── voiceassistant/
│                   ├── controller/
│                   │   └── MessageControllerTest.java
│                   └── service/
│                       └── SafetyServiceTest.java
│
├── target/                         # Build output (generated, not in version control)
│   ├── classes/                    # Compiled classes
│   ├── test-classes/              # Compiled test classes
│   └── jarvis-1.0.0.jar        # Final JAR file
│
├── .gitignore                      # Git ignore rules
├── mvnw.cmd                        # Maven Wrapper for Windows
├── pom.xml                         # Maven project configuration
└── README.md                       # Project documentation
```

## Package Organization

### Backend (Java)

- **`com.voiceassistant`** - Root package
  - **`controller`** - REST API endpoints
  - **`model`** - Data models (DTOs)
  - **`service`** - Business logic services

### Frontend (Static Resources)

- **`static/`** - Root of static file serving
  - **`index.html`** - Main entry point (served at `/`)
  - **`css/`** - Stylesheets
  - **`js/`** - JavaScript files

## File Descriptions

### Root Level

- **`pom.xml`** - Maven project configuration with dependencies
- **`README.md`** - Main project documentation
- **`.gitignore`** - Git ignore patterns
- **`mvnw.cmd`** - Maven Wrapper script for Windows (allows running without installing Maven)

### Backend Files

- **`JarvisApplication.java`** - Spring Boot application entry point
- **`MessageController.java`** - REST API controller handling `/api/message` endpoint
- **`MessageRequest.java`** - Request DTO for incoming messages
- **`MessageResponse.java`** - Response DTO with reply and metadata
- **`ResponseService.java`** - Generates empathetic responses (OpenAI or templated)
- **`SafetyService.java`** - Detects crisis situations and provides triage resources
- **`SessionService.java`** - Manages in-memory session storage

### Frontend Files

- **`index.html`** - Main HTML page with chat interface
- **`css/styles.css`** - Custom CSS with animations and responsive styles
- **`js/app.js`** - JavaScript for Web Speech API, UI interactions, and backend communication

### Configuration

- **`application.properties`** - Spring Boot configuration (API keys, ports, crisis hotlines, etc.)

### Tests

- **`MessageControllerTest.java`** - Unit tests for the REST controller
- **`SafetyServiceTest.java`** - Integration tests for crisis detection

## Build Output

The `target/` directory contains:
- Compiled Java classes
- Packaged JAR file
- Test results
- Generated files

**Note:** The `target/` directory is excluded from version control (see `.gitignore`).

## Maven Wrapper

The `.mvn/` directory contains Maven Wrapper files that allow building and running the project without installing Maven globally.

## Accessing Files

- **Frontend:** Accessible at `http://localhost:8080/` (index.html)
- **CSS:** `http://localhost:8080/css/styles.css`
- **JS:** `http://localhost:8080/js/app.js`
- **API:** `http://localhost:8080/api/message` (POST)

## Best Practices

1. **Separation of Concerns:** Controllers handle HTTP, Services handle business logic
2. **Package Organization:** Clear package structure following Java conventions
3. **Static File Organization:** CSS and JS in separate subdirectories for clarity
4. **Configuration:** All configurable values in `application.properties`
5. **Testing:** Tests mirror the source structure in `src/test/`

