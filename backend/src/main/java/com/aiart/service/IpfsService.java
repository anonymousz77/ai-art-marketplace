package com.aiart.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Base64;
import java.util.Map;

/**
 * IPFS Service for uploading and pinning files using Pinata API
 * 
 * @author AI Art NFT Marketplace
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IpfsService {

    private final WebClient webClient;

    @Value("${app.ipfs.pinata.api-key}")
    private String pinataApiKey;

    @Value("${app.ipfs.pinata.api-secret}")
    private String pinataApiSecret;

    @Value("${app.ipfs.pinata.jwt}")
    private String pinataJwt;

    @Value("${app.ipfs.pinata.base-url}")
    private String pinataBaseUrl;

    /**
     * Upload image to IPFS using Pinata
     * 
     * @param imageData Base64 encoded image data
     * @param fileName Name of the file
     * @return IPFS hash
     */
    public Mono<String> uploadImage(String imageData, String fileName) {
        byte[] imageBytes = Base64.getDecoder().decode(imageData);
        
        return webClient.post()
                .uri(pinataBaseUrl + "/pinning/pinFileToIPFS")
                .header("Authorization", "Bearer " + pinataJwt)
                .header("Content-Type", "multipart/form-data")
                .bodyValue(createMultipartBody(imageBytes, fileName))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    try {
                        String ipfsHash = (String) response.get("IpfsHash");
                        log.info("Image uploaded to IPFS: {}", ipfsHash);
                        return ipfsHash;
                    } catch (Exception e) {
                        log.error("Error parsing Pinata response", e);
                        throw new RuntimeException("Failed to upload image to IPFS");
                    }
                })
                .onErrorResume(e -> {
                    log.error("Error uploading image to IPFS", e);
                    return Mono.error(new RuntimeException("IPFS upload failed"));
                });
    }

    /**
     * Upload JSON metadata to IPFS
     * 
     * @param metadata NFT metadata as JSON string
     * @param fileName Name of the metadata file
     * @return IPFS hash
     */
    public Mono<String> uploadMetadata(String metadata, String fileName) {
        return webClient.post()
                .uri(pinataBaseUrl + "/pinning/pinJSONToIPFS")
                .header("Authorization", "Bearer " + pinataJwt)
                .header("Content-Type", "application/json")
                .bodyValue(Map.of(
                    "pinataMetadata", Map.of("name", fileName),
                    "pinataContent", metadata
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    try {
                        String ipfsHash = (String) response.get("IpfsHash");
                        log.info("Metadata uploaded to IPFS: {}", ipfsHash);
                        return ipfsHash;
                    } catch (Exception e) {
                        log.error("Error parsing Pinata response", e);
                        throw new RuntimeException("Failed to upload metadata to IPFS");
                    }
                })
                .onErrorResume(e -> {
                    log.error("Error uploading metadata to IPFS", e);
                    return Mono.error(new RuntimeException("IPFS metadata upload failed"));
                });
    }

    /**
     * Pin existing IPFS hash
     * 
     * @param ipfsHash The IPFS hash to pin
     * @return Success status
     */
    public Mono<Boolean> pinHash(String ipfsHash) {
        return webClient.post()
                .uri(pinataBaseUrl + "/pinning/pinByHash")
                .header("Authorization", "Bearer " + pinataJwt)
                .header("Content-Type", "application/json")
                .bodyValue(Map.of(
                    "hashToPin", ipfsHash,
                    "pinataMetadata", Map.of("name", "Pinned Hash: " + ipfsHash)
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    log.info("IPFS hash pinned: {}", ipfsHash);
                    return true;
                })
                .onErrorResume(e -> {
                    log.error("Error pinning IPFS hash: {}", ipfsHash, e);
                    return Mono.just(false);
                });
    }

    /**
     * Get IPFS gateway URL
     * 
     * @param ipfsHash The IPFS hash
     * @return Gateway URL
     */
    public String getGatewayUrl(String ipfsHash) {
        return "https://gateway.pinata.cloud/ipfs/" + ipfsHash;
    }

    /**
     * Create multipart form data for file upload
     */
    private Map<String, Object> createMultipartBody(byte[] fileData, String fileName) {
        // This is a simplified version - in production, use proper multipart handling
        return Map.of(
            "file", fileData,
            "pinataMetadata", Map.of("name", fileName),
            "pinataOptions", Map.of("cidVersion", 1)
        );
    }

    /**
     * Test IPFS connection
     * 
     * @return Connection status
     */
    public Mono<Boolean> testConnection() {
        return webClient.get()
                .uri(pinataBaseUrl + "/data/testAuthentication")
                .header("Authorization", "Bearer " + pinataJwt)
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    log.info("IPFS connection test successful");
                    return true;
                })
                .onErrorResume(e -> {
                    log.error("IPFS connection test failed", e);
                    return Mono.just(false);
                });
    }
} 