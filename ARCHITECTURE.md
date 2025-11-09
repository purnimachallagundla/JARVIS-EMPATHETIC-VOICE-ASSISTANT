# Jarvis - Architecture Overview

## System Architecture

Jarvis follows a standard Spring Boot MVC architecture with a clear separation between frontend and backend.

## Component Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                        Frontend (Browser)                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  index.html  │  │  styles.css  │  │   app.js     │      │
│  │   (UI)       │  │  (Styling)   │  │  (Logic)     │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│         │                  │                  │               │
│         └──────────────────┴──────────────────┘             │
│                            │                                 │
│                    Web Speech API                            │
│              (Speech Recognition & Synthesis)                 │
└────────────────────────────┼─────────────────────────────────┘
                             │
                    HTTP REST API
                             │
┌────────────────────────────┼─────────────────────────────────┐
│                    Backend (Spring Boot)                      │
│                             │                                 │
│         ┌───────────────────┴───────────────────┐           │
│         │                                         │           │
│  ┌──────────────┐                      ┌──────────────┐     │
│  │  Controller  │                      │   Service    │     │
│  │   Layer      │◄─────────────────────┤   Layer      │     │
│  └──────────────┘                      └──────────────┘     │
│         │                              │         │          │
│         │                              │         │          │
│  ┌──────────────┐              ┌────────┴──┐  ┌──┴──────┐  │
│  │     Model    │              │ Response │  │ Safety  │  │
│  │     (DTOs)   │              │  Service │  │ Service │  │
│  └──────────────┘              └──────────┘  └─────────┘  │
│                                        │         │          │
│                                        │         │          │
│                              ┌─────────┴─────────┴──────┐   │
│                              │   Session Service       │   │
│                              │   (In-Memory Storage)   │   │
│                              └─────────────────────────┘   │
│                                        │                    │
│                              ┌─────────┴─────────┐         │
│                              │  OpenAI API        │         │
│                              │  (Optional)        │         │
│                              └────────────────────┘         │
└─────────────────────────────────────────────────────────────┘
```

## Request Flow

1. **User Input** → Frontend captures voice or text input
2. **API Request** → Frontend sends POST to `/api/message`
3. **Controller** → `MessageController` receives request
4. **Safety Check** → `SafetyService` checks for crisis keywords
5. **Response Generation** → `ResponseService` generates reply (OpenAI or templated)
6. **Session Storage** → `SessionService` stores conversation
7. **API Response** → Controller returns JSON response
8. **Frontend Display** → UI shows message and speaks reply

## Data Flow

```
User Message
    ↓
MessageRequest { text, sessionId }
    ↓
MessageController.handleMessage()
    ↓
SafetyService.isCrisisMessage()?
    ├─ YES → SafetyService.getCrisisResponse()
    │         ↓
    │    CrisisResources + Triage Message
    │
    └─ NO → ResponseService.generateResponse()
            ↓
        OpenAI API? (if key set)
        ├─ YES → OpenAI Chat Completions
        │         ↓
        │    AI-generated response
        │
        └─ NO → Templated empathetic response
                ↓
            Keyword-based response
    ↓
MessageResponse { reply, speak, isCrisis, crisisResources }
    ↓
SessionService.addMessage() (stores in memory)
    ↓
Frontend displays and speaks response
```

## Key Components

### Frontend Layer
- **HTML**: Structure and UI components
- **CSS**: Styling and animations
- **JavaScript**: Web Speech API integration, API calls, UI interactions

### Backend Layer

#### Controller
- **MessageController**: Handles HTTP requests/responses
- Endpoints: `/api/message` (POST), `/api/health` (GET)

#### Service Layer
- **ResponseService**: Generates empathetic responses
  - Tries OpenAI API if key is set
  - Falls back to templated responses
- **SafetyService**: Crisis detection and triage
  - Keyword-based detection
  - Provides emergency resources
- **SessionService**: Session management
  - In-memory storage
  - Conversation history

#### Model Layer
- **MessageRequest**: Input DTO
- **MessageResponse**: Output DTO with crisis resources

## Security & Privacy

- **No Audio Storage**: All speech processing happens in browser
- **In-Memory Sessions**: No persistent storage of conversations
- **Crisis Logging**: Server-side logging (no personal data)
- **HTTPS Recommended**: For production deployment

## Configuration

All configuration in `application.properties`:
- Server port
- OpenAI API settings
- Crisis hotline numbers
- Session timeout
- Response length limits

## External Dependencies

- **OpenAI API** (optional): For intelligent responses
- **Web Speech API**: Browser-based speech recognition/synthesis
- **Spring Boot**: Backend framework
- **Maven**: Build tool

