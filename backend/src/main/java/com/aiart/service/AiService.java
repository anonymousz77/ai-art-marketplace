package com.aiart.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * AI Service for art generation using Google Gemini and Stability AI
 * 
 * @author AI Art NFT Marketplace
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final WebClient webClient;

    @Value("${app.ai.gemini.api-key}")
    private String geminiApiKey;

    @Value("${app.ai.gemini.base-url}")
    private String geminiBaseUrl;

    @Value("${app.ai.stability.api-key}")
    private String stabilityApiKey;

    @Value("${app.ai.stability.base-url}")
    private String stabilityBaseUrl;

    /**
     * Generate art title and description using Google Gemini
     * 
     * @param prompt The art prompt
     * @return Generated title and description
     */
    public Mono<ArtMetadata> generateArtMetadata(String prompt) {
        String geminiPrompt = String.format(
            "Generate a creative title and description for an AI-generated artwork based on this prompt: '%s'. " +
            "Return the response in JSON format with 'title' and 'description' fields. " +
            "Make it engaging and artistic.",
            prompt
        );

        return webClient.post()
                .uri(geminiBaseUrl + "/gemini-pro:generateContent?key=" + geminiApiKey)
                .bodyValue(Map.of(
                    "contents", Map.of(
                        "parts", Map.of("text", geminiPrompt)
                    )
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    try {
                        Map<String, Object> candidates = (Map<String, Object>) response.get("candidates");
                        Map<String, Object> content = (Map<String, Object>) candidates.get("content");
                        Map<String, Object> parts = (Map<String, Object>) content.get("parts");
                        String text = (String) parts.get("text");
                        
                        // Parse the JSON response from Gemini
                        // This is a simplified parser - in production, use proper JSON parsing
                        String title = extractField(text, "title");
                        String description = extractField(text, "description");
                        
                        return ArtMetadata.builder()
                                .title(title)
                                .description(description)
                                .build();
                    } catch (Exception e) {
                        log.error("Error parsing Gemini response", e);
                        return ArtMetadata.builder()
                                .title("AI Generated Art")
                                .description("A unique piece of AI-generated artwork")
                                .build();
                    }
                })
                .onErrorResume(e -> {
                    log.error("Error calling Gemini API", e);
                    return Mono.just(ArtMetadata.builder()
                            .title("AI Generated Art")
                            .description("A unique piece of AI-generated artwork")
                            .build());
                });
    }

    /**
     * Generate image using Stability AI
     * 
     * @param prompt The image generation prompt
     * @param style The art style
     * @return Generated image data
     */
    public Mono<GeneratedImage> generateImage(String prompt, String style) {
        String enhancedPrompt = String.format(
            "%s, %s style, high quality, detailed, artistic, masterpiece",
            prompt, style
        );

        return webClient.post()
                .uri(stabilityBaseUrl + "/stable-diffusion-xl-1024-v1-0/text-to-image")
                .header("Authorization", "Bearer " + stabilityApiKey)
                .header("Content-Type", "application/json")
                .bodyValue(Map.of(
                    "text_prompts", Map.of("text", enhancedPrompt),
                    "cfg_scale", 7,
                    "height", 1024,
                    "width", 1024,
                    "samples", 1,
                    "steps", 30
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    try {
                        Map<String, Object> artifacts = (Map<String, Object>) response.get("artifacts");
                        String base64Image = (String) artifacts.get("base64");
                        
                        return GeneratedImage.builder()
                                .imageData(base64Image)
                                .prompt(enhancedPrompt)
                                .model("stable-diffusion-xl-1024-v1-0")
                                .build();
                    } catch (Exception e) {
                        log.error("Error parsing Stability AI response", e);
                        throw new RuntimeException("Failed to generate image");
                    }
                })
                .onErrorResume(e -> {
                    log.error("Error calling Stability AI API", e);
                    return Mono.error(new RuntimeException("Image generation failed"));
                });
    }

    /**
     * Generate complete art piece with metadata and image
     * 
     * @param prompt The art prompt
     * @param style The art style
     * @return Complete art piece
     */
    public Mono<ArtPiece> generateArtPiece(String prompt, String style) {
        return generateArtMetadata(prompt)
                .flatMap(metadata -> 
                    generateImage(prompt, style)
                        .map(image -> ArtPiece.builder()
                                .metadata(metadata)
                                .image(image)
                                .prompt(prompt)
                                .style(style)
                                .build())
                );
    }

    /**
     * Extract field from JSON-like string
     */
    private String extractField(String text, String field) {
        try {
            int startIndex = text.indexOf("\"" + field + "\":");
            if (startIndex == -1) return "";
            
            startIndex = text.indexOf("\"", startIndex + field.length() + 3);
            if (startIndex == -1) return "";
            
            int endIndex = text.indexOf("\"", startIndex + 1);
            if (endIndex == -1) return "";
            
            return text.substring(startIndex + 1, endIndex);
        } catch (Exception e) {
            log.error("Error extracting field: " + field, e);
            return "";
        }
    }

    /**
     * Art metadata DTO
     */
    public static class ArtMetadata {
        private String title;
        private String description;

        public static ArtMetadataBuilder builder() {
            return new ArtMetadataBuilder();
        }

        public static class ArtMetadataBuilder {
            private String title;
            private String description;

            public ArtMetadataBuilder title(String title) {
                this.title = title;
                return this;
            }

            public ArtMetadataBuilder description(String description) {
                this.description = description;
                return this;
            }

            public ArtMetadata build() {
                ArtMetadata metadata = new ArtMetadata();
                metadata.title = this.title;
                metadata.description = this.description;
                return metadata;
            }
        }

        // Getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    /**
     * Generated image DTO
     */
    public static class GeneratedImage {
        private String imageData;
        private String prompt;
        private String model;

        public static GeneratedImageBuilder builder() {
            return new GeneratedImageBuilder();
        }

        public static class GeneratedImageBuilder {
            private String imageData;
            private String prompt;
            private String model;

            public GeneratedImageBuilder imageData(String imageData) {
                this.imageData = imageData;
                return this;
            }

            public GeneratedImageBuilder prompt(String prompt) {
                this.prompt = prompt;
                return this;
            }

            public GeneratedImageBuilder model(String model) {
                this.model = model;
                return this;
            }

            public GeneratedImage build() {
                GeneratedImage image = new GeneratedImage();
                image.imageData = this.imageData;
                image.prompt = this.prompt;
                image.model = this.model;
                return image;
            }
        }

        // Getters and setters
        public String getImageData() { return imageData; }
        public void setImageData(String imageData) { this.imageData = imageData; }
        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
    }

    /**
     * Complete art piece DTO
     */
    public static class ArtPiece {
        private ArtMetadata metadata;
        private GeneratedImage image;
        private String prompt;
        private String style;

        public static ArtPieceBuilder builder() {
            return new ArtPieceBuilder();
        }

        public static class ArtPieceBuilder {
            private ArtMetadata metadata;
            private GeneratedImage image;
            private String prompt;
            private String style;

            public ArtPieceBuilder metadata(ArtMetadata metadata) {
                this.metadata = metadata;
                return this;
            }

            public ArtPieceBuilder image(GeneratedImage image) {
                this.image = image;
                return this;
            }

            public ArtPieceBuilder prompt(String prompt) {
                this.prompt = prompt;
                return this;
            }

            public ArtPieceBuilder style(String style) {
                this.style = style;
                return this;
            }

            public ArtPiece build() {
                ArtPiece piece = new ArtPiece();
                piece.metadata = this.metadata;
                piece.image = this.image;
                piece.prompt = this.prompt;
                piece.style = this.style;
                return piece;
            }
        }

        // Getters and setters
        public ArtMetadata getMetadata() { return metadata; }
        public void setMetadata(ArtMetadata metadata) { this.metadata = metadata; }
        public GeneratedImage getImage() { return image; }
        public void setImage(GeneratedImage image) { this.image = image; }
        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
        public String getStyle() { return style; }
        public void setStyle(String style) { this.style = style; }
    }
} 