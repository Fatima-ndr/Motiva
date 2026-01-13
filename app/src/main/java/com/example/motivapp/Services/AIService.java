package com.example.motivapp.Services;

/**
 * AIService interface for AI chat integration.
 * 
 * INTEGRATION GUIDE:
 * 1. Implement this interface with your preferred AI service (OpenAI, Google AI, custom server)
 * 2. Pass user context (level, recent lessons, language) to provide personalized responses
 * 3. Handle API errors and rate limiting appropriately
 * 4. Consider caching responses for common queries
 */
public interface AIService {
    
    /**
     * Send a message to the AI and get a response.
     * 
     * @param userId User's unique identifier (email or ID)
     * @param language Target language for learning (e.g., "English", "French")
     * @param message User's message/question
     * @param context Additional context (user level, recent lessons, conversation history)
     * @return AI's response text
     * 
     * REAL IMPLEMENTATION EXAMPLE (OpenAI):
     * 
     * // 1. Add OpenAI dependency to build.gradle
     * // implementation 'com.theokanning.openai-gpt3-java:service:0.18.2'
     * 
     * // 2. Initialize OpenAI client
     * // OpenAiService service = new OpenAiService("YOUR_API_KEY");
     * 
     * // 3. Build context-aware prompt
     * // String systemPrompt = "You are a language tutor for " + language + 
     * //                       ". User level: " + context.getUserLevel() + 
     * //                       ". Recent lessons: " + context.getRecentLessons();
     * 
     * // 4. Create chat completion request
     * // ChatCompletionRequest request = ChatCompletionRequest.builder()
     * //     .model("gpt-3.5-turbo")
     * //     .messages(Arrays.asList(
     * //         new ChatMessage("system", systemPrompt),
     * //         new ChatMessage("user", message)
     * //     ))
     * //     .build();
     * 
     * // 5. Get response
     * // ChatCompletionResult result = service.createChatCompletion(request);
     * // return result.getChoices().get(0).getMessage().getContent();
     */
    String sendMessage(String userId, String language, String message, AIContext context);
    
    /**
     * Context object to pass additional information to the AI.
     */
    class AIContext {
        private String userLevel;
        private String recentLessons;
        private int conversationLength;
        
        public AIContext(String userLevel, String recentLessons, int conversationLength) {
            this.userLevel = userLevel;
            this.recentLessons = recentLessons;
            this.conversationLength = conversationLength;
        }
        
        public String getUserLevel() { return userLevel; }
        public String getRecentLessons() { return recentLessons; }
        public int getConversationLength() { return conversationLength; }
    }
}
