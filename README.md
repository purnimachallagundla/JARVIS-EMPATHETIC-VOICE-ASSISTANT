# Jarvis - Empathetic Voice Assistant

Jarvis is a compassionate voice assistant application designed to provide emotional support through natural conversation. Built with Spring Boot (Java 17+) and modern web technologies, it uses the Web Speech API for voice interaction and optionally integrates with OpenAI for intelligent responses.

## Features

- 🎤 **Voice Interaction**: Full speech-to-text and text-to-speech support using Web Speech API
- 💬 **Text Fallback**: Type messages when voice isn't available or preferred
- 🤖 **Intelligent Responses**: Optional OpenAI integration with empathetic fallback responses
- 🚨 **Crisis Detection**: Automatic detection of crisis situations with appropriate triage resources
- 📱 **Mobile-Friendly**: Responsive design that works on all devices
- 🎨 **Modern UI**: Beautiful, calming interface with smooth animations
- 🔒 **Privacy-Focused**: Sessions stored in memory, no audio recording on server

## Tech Stack

### Backend
- **Java 17+**
- **Spring Boot 3.2.0** (Maven)
- **Spring Web** for REST API
- **Spring WebFlux** for optional OpenAI HTTP client
- **Jackson** for JSON processing

### Frontend
- **HTML5/CSS3/JavaScript**
- **Tailwind CSS** (CDN) for styling
- **Web Speech API** for voice recognition and synthesis
- **Vanilla JavaScript** (no frameworks required)

## Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Modern web browser with Web Speech API support (Chrome, Edge, Safari)

### Running the Application

1. **Clone or download the project**

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```
   
   Or if you prefer:
   ```bash
   java -jar target/jarvis-1.0.0.jar
   ```

4. **Open in browser**
   Navigate to: `http://localhost:8080`

### Optional: Enable OpenAI Integration

To use OpenAI for more intelligent responses:

1. **Get an OpenAI API key**
   - Sign up at [OpenAI](https://platform.openai.com/)
   - Generate an API key from your dashboard

2. **Set the environment variable**
   
   **Windows (PowerShell):**
   ```powershell
   $env:OPENAI_API_KEY="sk-your-api-key-here"
   ```
   
   **Windows (CMD):**
   ```cmd
   set OPENAI_API_KEY=sk-your-api-key-here
   ```
   
   **Linux/Mac:**
   ```bash
   export OPENAI_API_KEY=sk-your-api-key-here
   ```

3. **Restart the application**
   The application will automatically detect the API key and use OpenAI. If the key is not set or API calls fail, it will gracefully fall back to templated empathetic responses.

## Configuration

Edit `src/main/resources/application.properties` to customize:

- **OpenAI Settings**: Model, max tokens, temperature
- **Crisis Hotlines**: Phone numbers for different countries
- **Response Length**: Maximum reply length
- **Session Timeout**: How long sessions remain active

### Customizing Crisis Detection

Edit `src/main/java/com/voiceassistant/service/SafetyService.java`:

1. Modify the `CRISIS_KEYWORDS` list to add/remove detection phrases
2. Update `getCrisisResponse()` to customize country detection logic
3. Adjust phone numbers in `application.properties`

## Testing

### Run Unit Tests
```bash
mvn test
```

### Test Endpoints Manually

**Health Check:**
```bash
curl http://localhost:8080/api/health
```

**Send a Message:**
```bash
curl -X POST http://localhost:8080/api/message \
  -H "Content-Type: application/json" \
  -d '{"text": "Hello, I am feeling sad", "sessionId": "test-session"}'
```

## Project Structure

```
jarvis/
├── pom.xml                                    # Maven configuration
├── README.md                                  # This file
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/voiceassistant/
│   │   │       ├── JarvisApplication.java # Spring Boot main class
│   │   │       ├── controller/
│   │   │       │   └── MessageController.java # REST API endpoints
│   │   │       ├── model/
│   │   │       │   ├── MessageRequest.java   # Request DTO
│   │   │       │   └── MessageResponse.java  # Response DTO
│   │   │       └── service/
│   │   │           ├── ResponseService.java  # Response generation (OpenAI + fallback)
│   │   │           ├── SafetyService.java    # Crisis detection
│   │   │           └── SessionService.java   # Session management
│   │   └── resources/
│   │       ├── application.properties        # Configuration
│   │       └── static/
│   │           ├── index.html                # Main HTML page
│   │           ├── styles.css                # Custom CSS
│   │           └── app.js                    # Frontend JavaScript
│   └── test/
│       └── java/
│           └── com/voiceassistant/
│               ├── controller/
│               │   └── MessageControllerTest.java # Controller tests
│               └── service/
│                   └── SafetyServiceTest.java     # Service tests
```

## How Each File Works

### Backend Files

- **`JarvisApplication.java`**: Spring Boot entry point that starts the application
- **`MessageController.java`**: Handles HTTP requests to `/api/message`, validates input, checks for crises, generates responses
- **`MessageRequest.java`**: Data model for incoming messages (text + sessionId)
- **`MessageResponse.java`**: Data model for responses (reply, speak flag, crisis info)
- **`ResponseService.java`**: Core logic for generating responses. Tries OpenAI first, falls back to templated empathetic responses
- **`SafetyService.java`**: Detects crisis keywords and generates appropriate triage responses with emergency resources
- **`SessionService.java`**: Manages in-memory session storage and conversation history

### Frontend Files

- **`index.html`**: Main page structure with chat interface, voice controls, and crisis card modal
- **`styles.css`**: Custom animations (pulse, fade-in, slide-in) and responsive styling
- **`app.js`**: Web Speech API integration, UI interactions, backend communication, crisis card display

### Configuration

- **`application.properties`**: All configurable settings (API keys, phone numbers, timeouts, etc.)
- **`pom.xml`**: Maven dependencies and build configuration

## Usage Guide

### Voice Interaction

1. **Hold the "Hold to Speak" button** (or tap on mobile)
2. Speak your message clearly
3. Release the button when done
4. The transcript appears in the input field
5. The message is automatically sent
6. The assistant's reply is spoken aloud (if voice is enabled)

### Text Interaction

1. Type your message in the text area
2. Click "Send" or press Enter
3. The assistant responds in the chat

### Feeling Chips

Click any feeling chip (Anxious, Lonely, Stressed, Sad, Happy) to quickly populate the input with that feeling.

### Voice Settings

- **Voice On/Off**: Toggle text-to-speech
- **Voice Selection**: Choose from available system voices
- **Speech Rate**: Adjust how fast the assistant speaks (0.5x - 2.0x)
- **Volume**: Control speech volume (0.0 - 1.0)

## Safety & Privacy

### Safety Features

- **Crisis Detection**: Automatically detects phrases indicating self-harm, suicidal ideation, or abuse
- **Triage Response**: Provides appropriate emergency resources and crisis hotline numbers
- **Crisis Card**: Large, visible modal with emergency contact buttons
- **Server-Side Logging**: Crisis detections are logged (no personal data stored)

### Privacy Features

- **No Audio Storage**: Audio is processed in the browser only, never sent to the server
- **In-Memory Sessions**: Conversation history stored only in server memory (cleared on restart)
- **No Persistent Storage**: No database, no file storage of conversations
- **HTTPS Recommended**: For production, always use HTTPS

### Important Disclaimers

⚠️ **This application is NOT a replacement for professional mental health care.**

- It is designed for emotional support and active listening
- It does not provide medical advice, diagnosis, or treatment
- In crisis situations, users should contact professional help immediately
- The crisis detection is a basic keyword filter and may not catch all situations

## Customization

### Adding Custom Crisis Keywords

Edit `SafetyService.java` and modify the `CRISIS_KEYWORDS` list:

```java
private static final List<String> CRISIS_KEYWORDS = Arrays.asList(
    "kill myself",
    "your custom phrase here",
    // ... add more
);
```

### Changing Crisis Phone Numbers

Edit `application.properties`:

```properties
crisis.emergency.number.us=911
crisis.suicide.hotline.us=988
# Add more countries as needed
```

### Customizing Response Templates

Edit `ResponseService.java` and modify the response lists (e.g., `SAD_RESPONSES`, `ANXIOUS_RESPONSES`, etc.).

## Troubleshooting

### Voice Not Working

- **Check browser compatibility**: Web Speech API works best in Chrome, Edge, or Safari
- **Check microphone permissions**: Ensure the browser has microphone access
- **HTTPS required**: Some browsers require HTTPS for Web Speech API (localhost is OK)

### OpenAI Not Working

- **Check API key**: Ensure `OPENAI_API_KEY` environment variable is set correctly
- **Check network**: Ensure the server can reach `api.openai.com`
- **Check logs**: Look for error messages in the console
- **Fallback works**: The app will automatically use templated responses if OpenAI fails

### Port Already in Use

Change the port in `application.properties`:

```properties
server.port=8081
```

## Running in Replit/Cursor

### Replit

1. Import the project into Replit
2. Set environment variable: `OPENAI_API_KEY` in Replit secrets
3. Run: `mvn spring-boot:run`
4. The app will be available at the Replit URL

### Cursor

1. Open the project folder in Cursor
2. Open terminal: `Ctrl+`` (backtick)
3. Run: `mvn spring-boot:run`
4. Open browser: `http://localhost:8080`

## Demo Flows

### Normal Conversation Flow

1. User clicks "Anxious" feeling chip
2. Input field populates: "I'm feeling anxious."
3. User clicks "Send"
4. Assistant responds with empathetic message about anxiety
5. Response is spoken aloud (if voice enabled)

### Voice Flow

1. User holds "Hold to Speak" button
2. User says: "I'm feeling really stressed about work"
3. Transcript appears in input field
4. Message auto-sends
5. Assistant responds and speaks the reply

### Crisis Flow

1. User types: "I want to kill myself"
2. System detects crisis keywords
3. Crisis card modal appears with emergency resources
4. Response includes crisis hotline information
5. User can click buttons to call emergency services

## Browser Compatibility

- ✅ **Chrome/Edge**: Full support (recommended)
- ✅ **Safari**: Full support
- ⚠️ **Firefox**: Limited Web Speech API support
- ❌ **Internet Explorer**: Not supported

## License

This project is provided as-is for educational and support purposes.

## Contributing

This is a standalone project, but suggestions and improvements are welcome. Key areas for enhancement:

- Additional language support
- Better sentiment analysis
- Persistent session storage (optional)
- Mood tracking features
- Additional LLM integrations

## Support

For issues or questions:
1. Check the troubleshooting section
2. Review the code comments (especially in `SafetyService.java` and `ResponseService.java`)
3. Check server logs for error messages

---

**Remember**: Jarvis is a tool for emotional support, not professional mental health care. Always seek professional help for serious mental health concerns.

