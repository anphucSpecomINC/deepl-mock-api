[Vietnamese Edition](README_VN.md)

# DeepL Integration & API Mock Server

A production-oriented Spring Boot project demonstrating best practices for third-party API integration, featuring a robust DeepL API Mock Server.

## Overview
This repository serves as a blueprint for developers to learn how to build resilient, maintainable, and scalable API clients in Spring Boot. It includes a functional mock server that simulates various real-world network conditions and error states (4xx, 500, Timeouts).

### Core Technologies
*   **Java 21** & **Spring Boot 3.4+**
*   **RestTemplate** (Classic Blocking)
*   **WebClient** (Modern Reactive)
*   **OpenAPI/Swagger** for API documentation

## Technical Objectives
*   **Integration Design:** Implementing a clean architecture for external communications.
*   **Performance Comparison:** Practical insights into Blocking vs. Non-blocking I/O.
*   **Resilience Testing:** Handling timeouts, rate limits, and gateway failures.
*   **Maintainability:** Writing decoupled code using interface-based design.

## Architecture
### Flow: Controller → Service → Client → External API
1.  **Service:** Orchestrates business logic without being tied to HTTP protocols.
2.  **Client Interface:** Defines the contract for external communication.
3.  **Client Implementation:** Concrete implementation using either RestTemplate or WebClient.
4.  **Mock API:** A local controller providing endpoints to simulate the DeepL API environment.

## Key Design Considerations
*   **Interface-based Design:** Decouples business logic from specific HTTP client libraries.
*   **Global Exception Handling:** Maps external HTTP errors to internal domain exceptions for better error clarity.
*   **Configuration Management:** All API keys, base URLs, and timeouts are externalized via `application.yml`.
*   **Strict Timeouts:** Essential for production to prevent cascading failures when external services are slow.

## API Mock Endpoints
Use these endpoints to test your integration's resilience:
*   `POST /v2/translate`: Returns a successful translation response.
*   `POST /mock/429`: Simulates rate-limiting.
*   `POST /mock/connect-timeout`: Simulates connection hangs (30s sleep).
*   `POST /mock/500`: Simulates internal server failure.
*   `POST /mock/504`: Simulates gateway timeout.

## Code Style & Principles
*   **Keep it Simple:** Prioritize readability over complex optimizations.
*   **Separation of Concerns:** Distinct packages for config, DTOs, clients, and services.
*   **Guard Clauses:** Use early returns to keep logic flat and readable.

## Limitations & Extensions
*   **Current State:** Basic integration structure.
*   **Extensions:** This project is ready for **Resilience4j** (Retry/Circuit Breaker) and **Redis Caching** integration.

## References
*   **Official DeepL API Docs:** [Request Translation Reference](https://developers.deepl.com/api-reference/translate/request-translation)

## License
Licensed under the [MIT License](LICENSE).
