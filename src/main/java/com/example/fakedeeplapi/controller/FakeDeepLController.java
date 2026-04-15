package com.example.fakedeeplapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v2")
public class FakeDeepLController {
    @PostMapping("/translate")
    public ResponseEntity<?> translate() {
        return ResponseEntity.ok("""
                {
                  "translations": [
                    {
                      "detected_source_language": "EN",
                      "text": "Hallo, Welt!",
                      "billed_characters": 42,
                      "model_type_used": "quality_optimized"
                    }
                  ]
                }
                """);
    }

    @PostMapping("/mock/connect-timeout")
    public void connectTimeout() throws InterruptedException {
        Thread.sleep(30_000); // sleep lâu hơn client timeout
    }

    @PostMapping("/mock/response-timeout")
    public ResponseEntity<?> responseTimeout() throws InterruptedException {
        Thread.sleep(15_000);
        return ResponseEntity.ok(message("Delayed response"));
    }

    @PostMapping("/mock/400")
    public ResponseEntity<?> badRequest() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message("Bad request. Please check error message and your parameters."));
    }

    @PostMapping("/mock/403")
    public ResponseEntity<?> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(message("Authorization failed. Please supply a valid DeepL-Auth-Key via the Authorization header."));
    }

    @PostMapping("/mock/404")
    public ResponseEntity<?> notFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message("The requested resource could not be found."));
    }

    @PostMapping("/mock/413")
    public ResponseEntity<?> payloadTooLarge() {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(message("The request size exceeds the limit."));
    }

    @PostMapping("/mock/429")
    public ResponseEntity<?> tooManyRequests() {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(message("Too many requests. Please wait and resend your request."));
    }

    @PostMapping("/mock/500")
    public ResponseEntity<?> internalError() {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(message("Internal error."));
    }

    @PostMapping("/mock/504")
    public ResponseEntity<?> gatewayTimeout() {
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(message("Resource currently unavailable. Try again later."));
    }

    private Object message(String msg) {
        return java.util.Map.of("message", msg);
    }
}