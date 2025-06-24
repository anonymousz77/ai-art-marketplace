package com.aiart.controller;

import com.aiart.model.Nft;
import com.aiart.service.AiService;
import com.aiart.service.BlockchainService;
import com.aiart.service.IpfsService;
import com.aiart.service.MarketplaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * Main API Controller for AI Art NFT Marketplace
 * 
 * @author AI Art NFT Marketplace
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ApiController {

    private final AiService aiService;
    private final IpfsService ipfsService;
    private final BlockchainService blockchainService;
    private final MarketplaceService marketplaceService;

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "AI Art NFT Marketplace API",
            "timestamp", System.currentTimeMillis()
        ));
    }

    /**
     * Generate AI art with metadata
     */
    @PostMapping("/generate")
    public ResponseEntity<?> generateArt(@RequestBody GenerateArtRequest request) {
        try {
            log.info("Generating AI art with prompt: {}", request.getPrompt());
            
            return aiService.generateArtPiece(request.getPrompt(), request.getStyle())
                    .map(artPiece -> {
                        GenerateArtResponse response = GenerateArtResponse.builder()
                                .success(true)
                                .metadata(artPiece.getMetadata())
                                .imageData(artPiece.getImage().getImageData())
                                .prompt(request.getPrompt())
                                .style(request.getStyle())
                                .build();
                        
                        return ResponseEntity.ok(response);
                    })
                    .block();
                    
        } catch (Exception e) {
            log.error("Error generating art", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Failed to generate art: " + e.getMessage()
            ));
        }
    }

    /**
     * Upload image to IPFS
     */
    @PostMapping("/ipfs/pin")
    public ResponseEntity<?> pinToIpfs(@RequestBody PinToIpfsRequest request) {
        try {
            log.info("Pinning image to IPFS");
            
            return ipfsService.uploadImage(request.getImageData(), request.getFileName())
                    .map(ipfsHash -> {
                        PinToIpfsResponse response = PinToIpfsResponse.builder()
                                .success(true)
                                .ipfsHash(ipfsHash)
                                .gatewayUrl(ipfsService.getGatewayUrl(ipfsHash))
                                .build();
                        
                        return ResponseEntity.ok(response);
                    })
                    .block();
                    
        } catch (Exception e) {
            log.error("Error pinning to IPFS", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Failed to pin to IPFS: " + e.getMessage()
            ));
        }
    }

    /**
     * Mint NFT
     */
    @PostMapping("/mint")
    public ResponseEntity<?> mintNFT(@RequestBody MintNftRequest request) {
        try {
            log.info("Minting NFT for address: {}", request.getToAddress());
            
            // Upload metadata to IPFS
            String metadataJson = createMetadataJson(request);
            String metadataHash = ipfsService.uploadMetadata(metadataJson, "metadata.json").block();
            String tokenURI = "ipfs://" + metadataHash;
            
            // Mint on blockchain
            String transactionHash = blockchainService.mintNFT(request.getToAddress(), tokenURI).get();
            
            // Save to database
            Nft nft = Nft.builder()
                    .tokenId(BigInteger.valueOf(System.currentTimeMillis())) // Placeholder
                    .contractAddress("0xplaceholder")
                    .creatorAddress(request.getToAddress())
                    .ownerAddress(request.getToAddress())
                    .tokenURI(tokenURI)
                    .transactionHash(transactionHash)
                    .name(request.getName())
                    .description(request.getDescription())
                    .imageUrl(request.getImageUrl())
                    .prompt(request.getPrompt())
                    .aiModel(request.getAiModel())
                    .style(request.getStyle())
                    .category(request.getCategory())
                    .isForSale(false)
                    .price(BigInteger.ZERO)
                    .build();
            
            marketplaceService.saveNFT(nft);
            
            MintNftResponse response = MintNftResponse.builder()
                    .success(true)
                    .tokenId(nft.getTokenId())
                    .transactionHash(transactionHash)
                    .tokenURI(tokenURI)
                    .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error minting NFT", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Failed to mint NFT: " + e.getMessage()
            ));
        }
    }

    /**
     * Get all NFTs
     */
    @GetMapping("/nfts")
    public ResponseEntity<?> getAllNFTs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String creator) {
        
        try {
            log.info("Fetching NFTs - page: {}, size: {}, category: {}, creator: {}", 
                    page, size, category, creator);
            
            List<Nft> nfts = marketplaceService.getAllNFTs(page, size, category, creator);
            long total = marketplaceService.getTotalNFTs(category, creator);
            
            GetAllNftsResponse response = GetAllNftsResponse.builder()
                    .success(true)
                    .nfts(nfts)
                    .total(total)
                    .page(page)
                    .size(size)
                    .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error fetching NFTs", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Failed to fetch NFTs: " + e.getMessage()
            ));
        }
    }

    /**
     * Get NFT by ID
     */
    @GetMapping("/nfts/{id}")
    public ResponseEntity<?> getNFTById(@PathVariable String id) {
        try {
            log.info("Fetching NFT with ID: {}", id);
            
            Nft nft = marketplaceService.getNFTById(id);
            if (nft == null) {
                return ResponseEntity.notFound().build();
            }
            
            GetNftResponse response = GetNftResponse.builder()
                    .success(true)
                    .nft(nft)
                    .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error fetching NFT", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Failed to fetch NFT: " + e.getMessage()
            ));
        }
    }

    /**
     * Set NFT price
     */
    @PutMapping("/nfts/{id}/price")
    public ResponseEntity<?> setNFTPrice(
            @PathVariable String id,
            @RequestBody SetPriceRequest request) {
        
        try {
            log.info("Setting price for NFT {} to {}", id, request.getPrice());
            
            Nft nft = marketplaceService.getNFTById(id);
            if (nft == null) {
                return ResponseEntity.notFound().build();
            }
            
            nft.setPrice(request.getPrice());
            nft.setIsForSale(true);
            marketplaceService.saveNFT(nft);
            
            // Update on blockchain
            blockchainService.listNFT(nft.getTokenId(), request.getPrice());
            
            SetPriceResponse response = SetPriceResponse.builder()
                    .success(true)
                    .message("Price updated successfully")
                    .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error setting NFT price", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Failed to set price: " + e.getMessage()
            ));
        }
    }

    /**
     * Buy NFT
     */
    @PostMapping("/nfts/{id}/buy")
    public ResponseEntity<?> buyNFT(
            @PathVariable String id,
            @RequestBody BuyNftRequest request) {
        
        try {
            log.info("Buying NFT {} by {}", id, request.getBuyerAddress());
            
            Nft nft = marketplaceService.getNFTById(id);
            if (nft == null) {
                return ResponseEntity.notFound().build();
            }
            
            if (!nft.getIsForSale()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "NFT is not for sale"
                ));
            }
            
            // Execute purchase on blockchain
            String transactionHash = blockchainService.buyNFT(nft.getTokenId(), nft.getPrice()).get();
            
            // Update in database
            nft.setOwnerAddress(request.getBuyerAddress());
            nft.setIsForSale(false);
            nft.setPrice(BigInteger.ZERO);
            nft.setSoldAt(java.time.LocalDateTime.now());
            nft.setBuyerAddress(request.getBuyerAddress());
            nft.setSalePrice(nft.getPrice());
            marketplaceService.saveNFT(nft);
            
            BuyNftResponse response = BuyNftResponse.builder()
                    .success(true)
                    .transactionHash(transactionHash)
                    .message("NFT purchased successfully")
                    .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error buying NFT", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Failed to buy NFT: " + e.getMessage()
            ));
        }
    }

    /**
     * Create metadata JSON for NFT
     */
    private String createMetadataJson(MintNftRequest request) {
        return String.format("""
            {
                "name": "%s",
                "description": "%s",
                "image": "%s",
                "attributes": [
                    {
                        "trait_type": "Prompt",
                        "value": "%s"
                    },
                    {
                        "trait_type": "AI Model",
                        "value": "%s"
                    },
                    {
                        "trait_type": "Style",
                        "value": "%s"
                    },
                    {
                        "trait_type": "Category",
                        "value": "%s"
                    }
                ]
            }
            """,
            request.getName(),
            request.getDescription(),
            request.getImageUrl(),
            request.getPrompt(),
            request.getAiModel(),
            request.getStyle(),
            request.getCategory()
        );
    }

    // Request/Response DTOs

    public static class GenerateArtRequest {
        private String prompt;
        private String style;

        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
        public String getStyle() { return style; }
        public void setStyle(String style) { this.style = style; }
    }

    public static class GenerateArtResponse {
        private boolean success;
        private AiService.ArtMetadata metadata;
        private String imageData;
        private String prompt;
        private String style;

        public static GenerateArtResponseBuilder builder() {
            return new GenerateArtResponseBuilder();
        }

        public static class GenerateArtResponseBuilder {
            private boolean success;
            private AiService.ArtMetadata metadata;
            private String imageData;
            private String prompt;
            private String style;

            public GenerateArtResponseBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public GenerateArtResponseBuilder metadata(AiService.ArtMetadata metadata) {
                this.metadata = metadata;
                return this;
            }

            public GenerateArtResponseBuilder imageData(String imageData) {
                this.imageData = imageData;
                return this;
            }

            public GenerateArtResponseBuilder prompt(String prompt) {
                this.prompt = prompt;
                return this;
            }

            public GenerateArtResponseBuilder style(String style) {
                this.style = style;
                return this;
            }

            public GenerateArtResponse build() {
                GenerateArtResponse response = new GenerateArtResponse();
                response.success = this.success;
                response.metadata = this.metadata;
                response.imageData = this.imageData;
                response.prompt = this.prompt;
                response.style = this.style;
                return response;
            }
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public AiService.ArtMetadata getMetadata() { return metadata; }
        public void setMetadata(AiService.ArtMetadata metadata) { this.metadata = metadata; }
        public String getImageData() { return imageData; }
        public void setImageData(String imageData) { this.imageData = imageData; }
        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
        public String getStyle() { return style; }
        public void setStyle(String style) { this.style = style; }
    }

    public static class PinToIpfsRequest {
        private String imageData;
        private String fileName;

        public String getImageData() { return imageData; }
        public void setImageData(String imageData) { this.imageData = imageData; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
    }

    public static class PinToIpfsResponse {
        private boolean success;
        private String ipfsHash;
        private String gatewayUrl;

        public static PinToIpfsResponseBuilder builder() {
            return new PinToIpfsResponseBuilder();
        }

        public static class PinToIpfsResponseBuilder {
            private boolean success;
            private String ipfsHash;
            private String gatewayUrl;

            public PinToIpfsResponseBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public PinToIpfsResponseBuilder ipfsHash(String ipfsHash) {
                this.ipfsHash = ipfsHash;
                return this;
            }

            public PinToIpfsResponseBuilder gatewayUrl(String gatewayUrl) {
                this.gatewayUrl = gatewayUrl;
                return this;
            }

            public PinToIpfsResponse build() {
                PinToIpfsResponse response = new PinToIpfsResponse();
                response.success = this.success;
                response.ipfsHash = this.ipfsHash;
                response.gatewayUrl = this.gatewayUrl;
                return response;
            }
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getIpfsHash() { return ipfsHash; }
        public void setIpfsHash(String ipfsHash) { this.ipfsHash = ipfsHash; }
        public String getGatewayUrl() { return gatewayUrl; }
        public void setGatewayUrl(String gatewayUrl) { this.gatewayUrl = gatewayUrl; }
    }

    public static class MintNftRequest {
        private String toAddress;
        private String name;
        private String description;
        private String imageUrl;
        private String prompt;
        private String aiModel;
        private String style;
        private String category;

        // Getters and setters
        public String getToAddress() { return toAddress; }
        public void setToAddress(String toAddress) { this.toAddress = toAddress; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
        public String getAiModel() { return aiModel; }
        public void setAiModel(String aiModel) { this.aiModel = aiModel; }
        public String getStyle() { return style; }
        public void setStyle(String style) { this.style = style; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
    }

    public static class MintNftResponse {
        private boolean success;
        private BigInteger tokenId;
        private String transactionHash;
        private String tokenURI;

        public static MintNftResponseBuilder builder() {
            return new MintNftResponseBuilder();
        }

        public static class MintNftResponseBuilder {
            private boolean success;
            private BigInteger tokenId;
            private String transactionHash;
            private String tokenURI;

            public MintNftResponseBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public MintNftResponseBuilder tokenId(BigInteger tokenId) {
                this.tokenId = tokenId;
                return this;
            }

            public MintNftResponseBuilder transactionHash(String transactionHash) {
                this.transactionHash = transactionHash;
                return this;
            }

            public MintNftResponseBuilder tokenURI(String tokenURI) {
                this.tokenURI = tokenURI;
                return this;
            }

            public MintNftResponse build() {
                MintNftResponse response = new MintNftResponse();
                response.success = this.success;
                response.tokenId = this.tokenId;
                response.transactionHash = this.transactionHash;
                response.tokenURI = this.tokenURI;
                return response;
            }
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public BigInteger getTokenId() { return tokenId; }
        public void setTokenId(BigInteger tokenId) { this.tokenId = tokenId; }
        public String getTransactionHash() { return transactionHash; }
        public void setTransactionHash(String transactionHash) { this.transactionHash = transactionHash; }
        public String getTokenURI() { return tokenURI; }
        public void setTokenURI(String tokenURI) { this.tokenURI = tokenURI; }
    }

    public static class GetAllNftsResponse {
        private boolean success;
        private List<Nft> nfts;
        private long total;
        private int page;
        private int size;

        public static GetAllNftsResponseBuilder builder() {
            return new GetAllNftsResponseBuilder();
        }

        public static class GetAllNftsResponseBuilder {
            private boolean success;
            private List<Nft> nfts;
            private long total;
            private int page;
            private int size;

            public GetAllNftsResponseBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public GetAllNftsResponseBuilder nfts(List<Nft> nfts) {
                this.nfts = nfts;
                return this;
            }

            public GetAllNftsResponseBuilder total(long total) {
                this.total = total;
                return this;
            }

            public GetAllNftsResponseBuilder page(int page) {
                this.page = page;
                return this;
            }

            public GetAllNftsResponseBuilder size(int size) {
                this.size = size;
                return this;
            }

            public GetAllNftsResponse build() {
                GetAllNftsResponse response = new GetAllNftsResponse();
                response.success = this.success;
                response.nfts = this.nfts;
                response.total = this.total;
                response.page = this.page;
                response.size = this.size;
                return response;
            }
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public List<Nft> getNfts() { return nfts; }
        public void setNfts(List<Nft> nfts) { this.nfts = nfts; }
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        public int getPage() { return page; }
        public void setPage(int page) { this.page = page; }
        public int getSize() { return size; }
        public void setSize(int size) { this.size = size; }
    }

    public static class GetNftResponse {
        private boolean success;
        private Nft nft;

        public static GetNftResponseBuilder builder() {
            return new GetNftResponseBuilder();
        }

        public static class GetNftResponseBuilder {
            private boolean success;
            private Nft nft;

            public GetNftResponseBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public GetNftResponseBuilder nft(Nft nft) {
                this.nft = nft;
                return this;
            }

            public GetNftResponse build() {
                GetNftResponse response = new GetNftResponse();
                response.success = this.success;
                response.nft = this.nft;
                return response;
            }
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public Nft getNft() { return nft; }
        public void setNft(Nft nft) { this.nft = nft; }
    }

    public static class SetPriceRequest {
        private BigInteger price;

        public BigInteger getPrice() { return price; }
        public void setPrice(BigInteger price) { this.price = price; }
    }

    public static class SetPriceResponse {
        private boolean success;
        private String message;

        public static SetPriceResponseBuilder builder() {
            return new SetPriceResponseBuilder();
        }

        public static class SetPriceResponseBuilder {
            private boolean success;
            private String message;

            public SetPriceResponseBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public SetPriceResponseBuilder message(String message) {
                this.message = message;
                return this;
            }

            public SetPriceResponse build() {
                SetPriceResponse response = new SetPriceResponse();
                response.success = this.success;
                response.message = this.message;
                return response;
            }
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    public static class BuyNftRequest {
        private String buyerAddress;

        public String getBuyerAddress() { return buyerAddress; }
        public void setBuyerAddress(String buyerAddress) { this.buyerAddress = buyerAddress; }
    }

    public static class BuyNftResponse {
        private boolean success;
        private String transactionHash;
        private String message;

        public static BuyNftResponseBuilder builder() {
            return new BuyNftResponseBuilder();
        }

        public static class BuyNftResponseBuilder {
            private boolean success;
            private String transactionHash;
            private String message;

            public BuyNftResponseBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public BuyNftResponseBuilder transactionHash(String transactionHash) {
                this.transactionHash = transactionHash;
                return this;
            }

            public BuyNftResponseBuilder message(String message) {
                this.message = message;
                return this;
            }

            public BuyNftResponse build() {
                BuyNftResponse response = new BuyNftResponse();
                response.success = this.success;
                response.transactionHash = this.transactionHash;
                response.message = this.message;
                return response;
            }
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getTransactionHash() { return transactionHash; }
        public void setTransactionHash(String transactionHash) { this.transactionHash = transactionHash; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
} 