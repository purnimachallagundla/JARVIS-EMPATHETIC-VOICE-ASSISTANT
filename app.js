/**
 * Jarvis - Main Application JavaScript
 * 
 * Handles Web Speech API integration, UI interactions, and backend communication.
 */

// Application state
const appState = {
    sessionId: null,
    recognition: null,
    synthesis: window.speechSynthesis,
    isListening: false,
    voiceEnabled: true,
    currentVoice: null,
    speechRate: 1.0,
    volume: 1.0,
    voices: []
};

// API endpoint
const API_BASE_URL = '/api';

/**
 * Initialize the application
 */
function init() {
    // Generate or retrieve session ID
    appState.sessionId = localStorage.getItem('jarvis_session_id') || generateSessionId();
    localStorage.setItem('jarvis_session_id', appState.sessionId);
    
    // Initialize Web Speech API
    initSpeechRecognition();
    initSpeechSynthesis();
    
    // Setup event listeners
    setupEventListeners();
    
    // Load voices
    loadVoices();
    
    console.log('Jarvis initialized');
}

/**
 * Generate a unique session ID
 */
function generateSessionId() {
    return 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
}

/**
 * Initialize Speech Recognition API
 */
function initSpeechRecognition() {
    if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
        console.warn('Speech Recognition API not supported in this browser');
        document.getElementById('speakButton').disabled = true;
        document.getElementById('speakButtonText').textContent = 'Voice Not Supported';
        return;
    }
    
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    appState.recognition = new SpeechRecognition();
    
    appState.recognition.continuous = false;
    appState.recognition.interimResults = true;
    appState.recognition.lang = 'en-US';
    
    appState.recognition.onstart = () => {
        appState.isListening = true;
        document.getElementById('listeningIndicator').classList.remove('hidden');
        document.getElementById('speakButtonText').textContent = 'Listening...';
        document.getElementById('speakButton').classList.add('bg-red-500');
    };
    
    appState.recognition.onresult = (event) => {
        let interimTranscript = '';
        let finalTranscript = '';
        
        for (let i = event.resultIndex; i < event.results.length; i++) {
            const transcript = event.results[i][0].transcript;
            if (event.results[i].isFinal) {
                finalTranscript += transcript + ' ';
            } else {
                interimTranscript += transcript;
            }
        }
        
        // Update input field with live transcript
        const input = document.getElementById('messageInput');
        if (finalTranscript) {
            input.value = finalTranscript.trim();
        } else if (interimTranscript) {
            input.value = interimTranscript;
        }
        
        // Auto-send when final result is received
        if (finalTranscript.trim()) {
            setTimeout(() => {
                sendMessage(finalTranscript.trim());
            }, 500);
        }
    };
    
    appState.recognition.onerror = (event) => {
        console.error('Speech recognition error:', event.error);
        stopListening();
        if (event.error === 'no-speech') {
            showNotification('No speech detected. Please try again.');
        } else if (event.error === 'not-allowed') {
            showNotification('Microphone permission denied. Please enable microphone access.');
        }
    };
    
    appState.recognition.onend = () => {
        stopListening();
    };
}

/**
 * Initialize Speech Synthesis API
 */
function initSpeechSynthesis() {
    if (!('speechSynthesis' in window)) {
        console.warn('Speech Synthesis API not supported in this browser');
        document.getElementById('voiceToggle').disabled = true;
        return;
    }
    
    // Load voices when they become available
    if (appState.synthesis.getVoices().length > 0) {
        loadVoices();
    } else {
        appState.synthesis.onvoiceschanged = loadVoices;
    }
}

/**
 * Load available voices
 */
function loadVoices() {
    appState.voices = appState.synthesis.getVoices();
    const voiceSelect = document.getElementById('voiceSelect');
    
    // Clear existing options (except default)
    while (voiceSelect.children.length > 1) {
        voiceSelect.removeChild(voiceSelect.lastChild);
    }
    
    // Add voices to dropdown
    appState.voices.forEach((voice, index) => {
        const option = document.createElement('option');
        option.value = index;
        option.textContent = `${voice.name} (${voice.lang})`;
        voiceSelect.appendChild(option);
    });
    
    // Set default voice
    if (appState.voices.length > 0) {
        const defaultVoice = appState.voices.find(v => v.lang.startsWith('en')) || appState.voices[0];
        appState.currentVoice = defaultVoice;
    }
}

/**
 * Setup event listeners
 */
function setupEventListeners() {
    // Speak button (hold to speak)
    const speakButton = document.getElementById('speakButton');
    speakButton.addEventListener('mousedown', startListening);
    speakButton.addEventListener('mouseup', stopListening);
    speakButton.addEventListener('mouseleave', stopListening);
    speakButton.addEventListener('touchstart', (e) => {
        e.preventDefault();
        startListening();
    });
    speakButton.addEventListener('touchend', (e) => {
        e.preventDefault();
        stopListening();
    });
    
    // Send button
    document.getElementById('sendButton').addEventListener('click', () => {
        const input = document.getElementById('messageInput');
        if (input.value.trim()) {
            sendMessage(input.value.trim());
        }
    });
    
    // Enter key to send (Shift+Enter for new line)
    document.getElementById('messageInput').addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            if (e.target.value.trim()) {
                sendMessage(e.target.value.trim());
            }
        }
    });
    
    // Space key to start voice (when input is focused and empty)
    document.getElementById('messageInput').addEventListener('keydown', (e) => {
        if (e.key === ' ' && e.target.value.trim() === '' && !appState.isListening) {
            e.preventDefault();
            startListening();
        }
    });
    
    // Feeling chips
    document.querySelectorAll('.feeling-chip').forEach(chip => {
        chip.addEventListener('click', () => {
            const feeling = chip.getAttribute('data-feeling');
            document.getElementById('messageInput').value = `I'm feeling ${feeling}.`;
            document.getElementById('messageInput').focus();
        });
    });
    
    // Voice toggle
    document.getElementById('voiceToggle').addEventListener('click', () => {
        appState.voiceEnabled = !appState.voiceEnabled;
        const toggle = document.getElementById('voiceToggle');
        if (appState.voiceEnabled) {
            toggle.classList.add('active');
        } else {
            toggle.classList.remove('active');
        }
    });
    
    // Voice selection
    document.getElementById('voiceSelect').addEventListener('change', (e) => {
        const index = parseInt(e.target.value);
        if (index >= 0 && index < appState.voices.length) {
            appState.currentVoice = appState.voices[index];
        } else {
            appState.currentVoice = appState.voices.find(v => v.lang.startsWith('en')) || appState.voices[0];
        }
    });
    
    // Speech rate slider
    const rateSlider = document.getElementById('rateSlider');
    rateSlider.addEventListener('input', (e) => {
        appState.speechRate = parseFloat(e.target.value);
        document.getElementById('rateValue').textContent = appState.speechRate.toFixed(1);
    });
    
    // Volume slider
    const volumeSlider = document.getElementById('volumeSlider');
    volumeSlider.addEventListener('input', (e) => {
        appState.volume = parseFloat(e.target.value);
        document.getElementById('volumeValue').textContent = appState.volume.toFixed(1);
    });
    
    // Crisis card close button
    document.getElementById('closeCrisisCard').addEventListener('click', () => {
        document.getElementById('crisisCard').classList.add('hidden');
    });
}

/**
 * Start listening for speech
 */
function startListening() {
    if (!appState.recognition || appState.isListening) {
        return;
    }
    
    try {
        appState.recognition.start();
    } catch (error) {
        console.error('Error starting recognition:', error);
    }
}

/**
 * Stop listening for speech
 */
function stopListening() {
    if (appState.recognition && appState.isListening) {
        appState.recognition.stop();
    }
    
    appState.isListening = false;
    document.getElementById('listeningIndicator').classList.add('hidden');
    document.getElementById('speakButtonText').textContent = 'Hold to Speak';
    document.getElementById('speakButton').classList.remove('bg-red-500');
}

/**
 * Send message to backend
 */
async function sendMessage(text) {
    if (!text.trim()) {
        return;
    }
    
    // Clear input
    document.getElementById('messageInput').value = '';
    
    // Add user message to chat
    addMessageToChat(text, 'user');
    
    // Show loading indicator
    const loadingId = addMessageToChat('Thinking...', 'assistant', true);
    
    try {
        const response = await fetch(`${API_BASE_URL}/message`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                text: text,
                sessionId: appState.sessionId
            })
        });
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const data = await response.json();
        
        // Remove loading message
        removeMessage(loadingId);
        
        // Add assistant reply
        addMessageToChat(data.reply, 'assistant');
        
        // Handle crisis response
        if (data.isCrisis) {
            showCrisisCard(data.reply, data.crisisResources);
        }
        
        // Speak the reply if voice is enabled
        if (appState.voiceEnabled && data.speak) {
            speakText(data.reply);
        }
        
    } catch (error) {
        console.error('Error sending message:', error);
        removeMessage(loadingId);
        addMessageToChat('Sorry, I encountered an error. Please try again.', 'assistant');
        showNotification('Error connecting to server. Please check your connection.');
    }
}

/**
 * Add message to chat history
 */
function addMessageToChat(text, sender, isLoading = false) {
    const chatHistory = document.getElementById('chatHistory');
    
    // Remove welcome message if present
    const welcomeMsg = chatHistory.querySelector('.text-center');
    if (welcomeMsg) {
        welcomeMsg.remove();
    }
    
    const messageId = 'msg_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
    const timestamp = new Date().toLocaleTimeString();
    
    const messageDiv = document.createElement('div');
    messageDiv.id = messageId;
    messageDiv.className = `message-bubble flex ${sender === 'user' ? 'justify-end' : 'justify-start'}`;
    
    const bubble = document.createElement('div');
    bubble.className = `max-w-[80%] rounded-2xl px-4 py-3 ${
        sender === 'user' 
            ? 'bg-indigo-500 text-white' 
            : 'bg-gray-200 text-gray-800'
    }`;
    
    const textDiv = document.createElement('div');
    textDiv.className = isLoading ? 'italic text-gray-500' : '';
    textDiv.textContent = text;
    
    const timeDiv = document.createElement('div');
    timeDiv.className = `text-xs mt-1 ${sender === 'user' ? 'text-indigo-100' : 'text-gray-500'}`;
    timeDiv.textContent = timestamp;
    
    bubble.appendChild(textDiv);
    bubble.appendChild(timeDiv);
    messageDiv.appendChild(bubble);
    
    chatHistory.appendChild(messageDiv);
    
    // Scroll to bottom
    chatHistory.scrollTop = chatHistory.scrollHeight;
    
    return messageId;
}

/**
 * Remove message from chat
 */
function removeMessage(messageId) {
    const message = document.getElementById(messageId);
    if (message) {
        message.remove();
    }
}

/**
 * Speak text using Speech Synthesis
 */
function speakText(text) {
    if (!appState.synthesis || !appState.voiceEnabled) {
        return;
    }
    
    // Cancel any ongoing speech
    appState.synthesis.cancel();
    
    const utterance = new SpeechSynthesisUtterance(text);
    
    if (appState.currentVoice) {
        utterance.voice = appState.currentVoice;
    }
    
    utterance.rate = appState.speechRate;
    utterance.volume = appState.volume;
    utterance.lang = 'en-US';
    
    utterance.onerror = (event) => {
        console.error('Speech synthesis error:', event.error);
    };
    
    appState.synthesis.speak(utterance);
}

/**
 * Show crisis card with resources
 */
function showCrisisCard(message, resources) {
    const crisisCard = document.getElementById('crisisCard');
    const crisisMessage = document.getElementById('crisisMessage');
    const emergencyButton = document.getElementById('emergencyButton');
    const crisisHotlineButton = document.getElementById('crisisHotlineButton');
    
    crisisMessage.textContent = message;
    
    if (resources) {
        emergencyButton.href = `tel:${resources.emergencyNumber}`;
        emergencyButton.textContent = `Call Emergency Services (${resources.emergencyNumber})`;
        
        crisisHotlineButton.href = `tel:${resources.crisisHotline}`;
        crisisHotlineButton.textContent = `Contact Crisis Hotline (${resources.crisisHotline})`;
    }
    
    crisisCard.classList.remove('hidden');
}

/**
 * Show notification
 */
function showNotification(message) {
    // Simple notification - could be enhanced with a toast library
    alert(message);
}

// Initialize app when DOM is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
} else {
    init();
}

