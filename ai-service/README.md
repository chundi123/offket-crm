# AI Service

A comprehensive microservice providing AI-powered features including lead scoring, deal prediction, sentiment analysis, auto-replies, document generation, and fraud detection.

## Features

### 1. AI Lead Scoring
- **Automated Scoring**: AI-powered lead scoring based on multiple factors
- **Score Levels**: LOW, MEDIUM, HIGH, VERY_HIGH
- **Reasoning**: AI-generated explanations for scores
- **Confidence Scores**: Reliability indicators for each score
- **Factors Analysis**: Detailed breakdown of scoring factors

### 2. Deal Prediction
- **Win Probability**: Predict likelihood of deal closure
- **Close Date Prediction**: Forecast expected close dates
- **Amount Prediction**: Predict deal value
- **Risk Factors**: Identify potential risks
- **Recommendations**: AI-generated action recommendations

### 3. Ticket Sentiment Analysis
- **Sentiment Detection**: Analyze sentiment (POSITIVE, NEUTRAL, NEGATIVE, VERY_POSITIVE, VERY_NEGATIVE)
- **Sentiment Scores**: Detailed scores for positive, neutral, and negative sentiment
- **Keyword Extraction**: Identify key terms and phrases
- **Summary Generation**: AI-generated summaries of sentiment

### 4. Smart Auto Replies
- **Context-Aware**: Generate replies based on ticket context
- **Tone Customization**: Professional, friendly, formal tones
- **Approval Workflow**: Review and approve before sending
- **Confidence Scoring**: Reliability indicators for generated replies

### 5. Document Generation
- **Multiple Formats**: PDF, DOCX, HTML
- **Template System**: Customizable document templates
- **AI Enhancement**: Optional AI-powered content enhancement
- **Variable Substitution**: Dynamic content insertion
- **Document Types**: Proposals, contracts, quotes, invoices, reports, emails, letters

### 6. Fraud Detection
- **Risk Scoring**: 0-1 risk score calculation
- **Risk Levels**: LOW, MEDIUM, HIGH, CRITICAL
- **Pattern Detection**: Identify suspicious patterns
- **Risk Factors**: Detailed risk factor analysis
- **Review Workflow**: Flag and review suspicious entities

## Project Structure

```
ai-service/
├── src/main/java/com/offket/aiservice/
│   ├── model/
│   │   ├── LeadScore.java
│   │   ├── DealPrediction.java
│   │   ├── SentimentAnalysis.java
│   │   ├── AutoReply.java
│   │   ├── DocumentTemplate.java
│   │   ├── FraudDetection.java
│   │   └── Enums (ScoreLevel, SentimentType, FraudRiskLevel, DocumentType)
│   ├── dto/
│   │   ├── LeadScoreRequest.java / LeadScoreResponse.java
│   │   ├── DealPredictionRequest.java / DealPredictionResponse.java
│   │   ├── SentimentAnalysisRequest.java / SentimentAnalysisResponse.java
│   │   ├── AutoReplyRequest.java / AutoReplyResponse.java
│   │   ├── DocumentGenerationRequest.java / DocumentGenerationResponse.java
│   │   ├── DocumentTemplateRequest.java / DocumentTemplateResponse.java
│   │   └── FraudDetectionRequest.java / FraudDetectionResponse.java
│   ├── repository/
│   │   ├── LeadScoreRepository.java
│   │   ├── DealPredictionRepository.java
│   │   ├── SentimentAnalysisRepository.java
│   │   ├── AutoReplyRepository.java
│   │   ├── DocumentTemplateRepository.java
│   │   └── FraudDetectionRepository.java
│   ├── service/
│   │   ├── AiClientService.java (Base AI service)
│   │   ├── LeadScoringService.java
│   │   ├── DealPredictionService.java
│   │   ├── SentimentAnalysisService.java
│   │   ├── AutoReplyService.java
│   │   ├── DocumentGenerationService.java
│   │   ├── FraudDetectionService.java
│   │   └── ExternalServiceClient.java
│   ├── controller/
│   │   ├── LeadScoringController.java
│   │   ├── DealPredictionController.java
│   │   ├── SentimentAnalysisController.java
│   │   ├── AutoReplyController.java
│   │   ├── DocumentGenerationController.java
│   │   └── FraudDetectionController.java
│   ├── security/
│   │   ├── JwtService.java
│   │   └── JwtAuthenticationFilter.java
│   └── config/
│       ├── SecurityConfig.java
│       └── WebClientConfig.java
└── src/main/resources/
    └── application.yml
```

## API Endpoints

### Lead Scoring
- `POST /api/ai/lead-scoring` - Score a lead
- `GET /api/ai/lead-scoring/{leadId}` - Get lead score
- `POST /api/ai/lead-scoring/recalculate-all` - Recalculate all scores

### Deal Prediction
- `POST /api/ai/deal-prediction` - Predict deal outcome
- `GET /api/ai/deal-prediction/{dealId}` - Get deal prediction

### Sentiment Analysis
- `POST /api/ai/sentiment-analysis` - Analyze sentiment
- `GET /api/ai/sentiment-analysis/ticket/{ticketId}` - Get sentiment for ticket

### Auto Reply
- `POST /api/ai/auto-reply` - Generate auto-reply
- `POST /api/ai/auto-reply/{id}/approve` - Approve auto-reply
- `POST /api/ai/auto-reply/{id}/reject` - Reject auto-reply
- `GET /api/ai/auto-reply/ticket/{ticketId}` - Get auto-replies for ticket

### Document Generation
- `POST /api/ai/documents/generate` - Generate document
- `POST /api/ai/documents/templates` - Create template
- `PUT /api/ai/documents/templates/{id}` - Update template
- `GET /api/ai/documents/templates/{id}` - Get template
- `GET /api/ai/documents/templates/type/{documentType}` - Get templates by type
- `DELETE /api/ai/documents/templates/{id}` - Delete template

### Fraud Detection
- `POST /api/ai/fraud-detection` - Detect fraud
- `GET /api/ai/fraud-detection/{entityType}/{entityId}` - Get fraud detection
- `GET /api/ai/fraud-detection/high-risk` - Get high-risk frauds
- `POST /api/ai/fraud-detection/{id}/review` - Review fraud detection

## Configuration

### application.yml

```yaml
spring:
  application:
    name: ai-service
  datasource:
    url: jdbc:mysql://localhost:3306/ai_service
    username: root
    password: your_password

server:
  port: 8090

ai:
  openai:
    api-key: ${OPENAI_API_KEY:your-openai-api-key}
    model: gpt-4
    temperature: 0.7
    max-tokens: 2000
  lead-scoring:
    enabled: true
    high-score-threshold: 75
    medium-score-threshold: 50
  deal-prediction:
    enabled: true
    confidence-threshold: 0.7
  fraud-detection:
    enabled: true
    risk-threshold: 0.7
```

## Dependencies

- Spring Boot 3.5.7
- Spring Data JPA
- Spring Security with JWT
- MySQL Connector
- OpenAI GPT (via openai-gpt3-java)
- Stanford CoreNLP (for NLP)
- iText PDF (for PDF generation)
- Apache POI (for DOCX generation)
- WebFlux (for external service calls)
- OpenAPI/Swagger

## Setup and Running

1. **Database Setup**
   ```sql
   CREATE DATABASE ai_service;
   ```

2. **Update Configuration**
   - Update `application.yml` with your database credentials
   - Set `OPENAI_API_KEY` environment variable (optional for mock mode)
   - Update service URLs if different

3. **Build and Run**
   ```bash
   cd ai-service
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access Swagger UI**
   - http://localhost:8090/swagger-ui.html

## AI Integration

The service includes a mock AI client implementation that simulates AI behavior. For production use:

1. **OpenAI Integration**: Replace `AiClientServiceImpl` with actual OpenAI API calls
2. **Custom ML Models**: Integrate custom machine learning models
3. **NLP Libraries**: Use Stanford CoreNLP or other NLP libraries for advanced analysis

## Integration with Other Services

The AI Service integrates with:
- **Lead Service**: For lead data and scoring
- **Deal Service**: For deal data and predictions
- **Ticket Service**: For ticket data and sentiment analysis
- **Contact Service**: For contact data and fraud detection

## Next Steps

1. Integrate actual OpenAI API or other LLM providers
2. Implement custom ML models for specific use cases
3. Add model training and retraining capabilities
4. Implement A/B testing for AI models
5. Add model versioning and rollback
6. Implement caching for AI responses
7. Add rate limiting for AI API calls
8. Implement batch processing for bulk operations
9. Add monitoring and analytics for AI performance
10. Implement feedback loops for model improvement

