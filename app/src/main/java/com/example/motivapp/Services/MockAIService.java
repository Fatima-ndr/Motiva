package com.example.motivapp.Services;

import java.util.Random;

/**
 * Mock implementation of AIService for testing and development.
 * Replace this with a real AI service implementation when ready.
 */
public class MockAIService implements AIService {
    
    private Random random = new Random();
    
    @Override
    public String sendMessage(String userId, String language, String message, AIContext context) {
        // Simulate network delay
        try {
            Thread.sleep(500 + random.nextInt(1000));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Return canned responses based on message content
        String lowerMessage = message.toLowerCase();
        
        if (lowerMessage.contains("correct") || lowerMessage.contains("check")) {
            return getCorrectionResponse(message, language);
        } else if (lowerMessage.contains("grammar") || lowerMessage.contains("explain")) {
            return getGrammarResponse(language);
        } else if (lowerMessage.contains("practice") || lowerMessage.contains("dialogue")) {
            return getPracticeResponse(language);
        } else if (lowerMessage.contains("hello") || lowerMessage.contains("hi")) {
            return getGreetingResponse(language, context);
        } else {
            return getGeneralResponse(language, context);
        }
    }
    
    private String getCorrectionResponse(String message, String language) {
        return "✅ Your text looks good! Here's a small tip: In " + language + 
               ", remember to use proper punctuation. Keep practicing!";
    }
    
    private String getGrammarResponse(String language) {
        String[] tips = {
            "📚 In " + language + ", adjectives typically come before nouns. For example: 'the red car' not 'the car red'.",
            "📖 Remember: Present tense is used for current actions. Past tense for completed actions.",
            "✏️ Don't forget to conjugate verbs based on the subject (I, you, he/she, we, they)."
        };
        return tips[random.nextInt(tips.length)];
    }
    
    private String getPracticeResponse(String language) {
        String[] dialogues = {
            "🗣️ Let's practice! Try saying: 'Hello, how are you today?' in " + language + ".",
            "💬 Great! Now try: 'I would like to order coffee, please.'",
            "🎯 Practice this: 'Where is the nearest train station?'"
        };
        return dialogues[random.nextInt(dialogues.length)];
    }
    
    private String getGreetingResponse(String language, AIContext context) {
        return "👋 Hello! I'm your " + language + " learning assistant. " +
               "You're currently at level " + context.getUserLevel() + ". " +
               "How can I help you today?";
    }
    
    private String getGeneralResponse(String language, AIContext context) {
        String[] responses = {
            "That's a great question! In " + language + ", we would say it like this...",
            "I'm here to help you learn " + language + "! Can you be more specific about what you'd like to practice?",
            "Interesting! Let me explain that concept in simpler terms...",
            "Good thinking! Here's what you need to know about that..."
        };
        return responses[random.nextInt(responses.length)];
    }
}
