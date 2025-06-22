package com.aiart.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;

/**
 * NFT entity representing digital art tokens
 * 
 * @author AI Art NFT Marketplace
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "nfts")
public class Nft {

    @Id
    private String id;

    // Blockchain data
    private BigInteger tokenId;
    private String contractAddress;
    private String creatorAddress;
    private String ownerAddress;
    private String tokenURI;
    private String transactionHash;
    private BigInteger blockNumber;

    // Metadata
    private String name;
    private String description;
    private String imageUrl;
    private String animationUrl;
    private List<String> attributes;
    private String prompt;
    private String aiModel;
    private String style;
    private String category;

    // Marketplace data
    private BigInteger price;
    private Boolean isForSale;
    private String currency;
    private LocalDateTime listedAt;
    private LocalDateTime soldAt;
    private String buyerAddress;
    private BigInteger salePrice;

    // Social features
    private Long likes;
    private Long views;
    private List<String> likedBy;
    private List<String> viewedBy;

    // Timestamps
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;

    // Additional metadata
    private String externalUrl;
    @Field("background_color")
    private String backgroundColor;
    private String image_data;
    private String youtube_url;
    private String animation_url;
    private String image_original_url;
    private String image_thumbnail_url;
    private String image_png_url;
    private String image_gif_url;
    private String image_mp4_url;
    private String image_webm_url;
    private String image_fbx_url;
    private String image_glb_url;
    private String image_gltf_url;
    private String image_obj_url;
    private String image_stl_url;
    private String image_usdz_url;
    private String image_3ds_url;
    private String image_ply_url;
    private String image_drc_url;
} 