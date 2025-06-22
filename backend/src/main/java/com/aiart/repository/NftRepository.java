package com.aiart.repository;

import com.aiart.model.Nft;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.util.List;

/**
 * MongoDB Repository for NFT operations
 * 
 * @author AI Art NFT Marketplace
 * @version 1.0.0
 */
@Repository
public interface NftRepository extends MongoRepository<Nft, String> {

    /**
     * Find NFT by token ID
     */
    Nft findByTokenId(BigInteger tokenId);

    /**
     * Find NFTs by creator address
     */
    Page<Nft> findByCreatorAddress(String creatorAddress, Pageable pageable);

    /**
     * Find NFTs by owner address
     */
    Page<Nft> findByOwnerAddress(String ownerAddress, Pageable pageable);

    /**
     * Find NFTs by category
     */
    Page<Nft> findByCategory(String category, Pageable pageable);

    /**
     * Find NFTs by creator address and category
     */
    Page<Nft> findByCategoryAndCreatorAddress(String category, String creatorAddress, Pageable pageable);

    /**
     * Find NFTs that are for sale
     */
    Page<Nft> findByIsForSaleTrue(Pageable pageable);

    /**
     * Find NFTs by price range
     */
    @Query("{'price': {$gte: ?0, $lte: ?1}}")
    Page<Nft> findByPriceBetween(BigInteger minPrice, BigInteger maxPrice, Pageable pageable);

    /**
     * Find NFTs by AI model
     */
    Page<Nft> findByAiModel(String aiModel, Pageable pageable);

    /**
     * Find NFTs by style
     */
    Page<Nft> findByStyle(String style, Pageable pageable);

    /**
     * Find NFTs by prompt containing text
     */
    @Query("{'prompt': {$regex: ?0, $options: 'i'}}")
    Page<Nft> findByPromptContainingIgnoreCase(String prompt, Pageable pageable);

    /**
     * Find NFTs by name or description containing text
     */
    @Query("{'$or': [{'name': {$regex: ?0, $options: 'i'}}, {'description': {$regex: ?0, $options: 'i'}}]}")
    Page<Nft> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description, Pageable pageable);

    /**
     * Find NFTs ordered by views and likes (trending)
     */
    @Query("{}")
    Page<Nft> findByOrderByViewsDescLikesDesc(Pageable pageable);

    /**
     * Find NFTs ordered by creation date (latest)
     */
    @Query("{}")
    Page<Nft> findByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Find NFTs ordered by price (highest first)
     */
    @Query("{}")
    Page<Nft> findByOrderByPriceDesc(Pageable pageable);

    /**
     * Find NFTs ordered by price (lowest first)
     */
    @Query("{}")
    Page<Nft> findByOrderByPriceAsc(Pageable pageable);

    /**
     * Find NFTs by multiple categories
     */
    @Query("{'category': {$in: ?0}}")
    Page<Nft> findByCategoryIn(List<String> categories, Pageable pageable);

    /**
     * Find NFTs by multiple styles
     */
    @Query("{'style': {$in: ?0}}")
    Page<Nft> findByStyleIn(List<String> styles, Pageable pageable);

    /**
     * Find NFTs by multiple AI models
     */
    @Query("{'aiModel': {$in: ?0}}")
    Page<Nft> findByAiModelIn(List<String> aiModels, Pageable pageable);

    /**
     * Find NFTs created in date range
     */
    @Query("{'createdAt': {$gte: ?0, $lte: ?1}}")
    Page<Nft> findByCreatedAtBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate, Pageable pageable);

    /**
     * Find NFTs sold in date range
     */
    @Query("{'soldAt': {$gte: ?0, $lte: ?1}}")
    Page<Nft> findBySoldAtBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate, Pageable pageable);

    /**
     * Find NFTs by transaction hash
     */
    Nft findByTransactionHash(String transactionHash);

    /**
     * Find NFTs by contract address
     */
    List<Nft> findByContractAddress(String contractAddress);

    /**
     * Find NFTs by token URI
     */
    Nft findByTokenURI(String tokenURI);

    /**
     * Count NFTs by creator address
     */
    long countByCreatorAddress(String creatorAddress);

    /**
     * Count NFTs by owner address
     */
    long countByOwnerAddress(String ownerAddress);

    /**
     * Count NFTs by category
     */
    long countByCategory(String category);

    /**
     * Count NFTs by creator address and category
     */
    long countByCategoryAndCreatorAddress(String category, String creatorAddress);

    /**
     * Count NFTs that are for sale
     */
    long countByIsForSaleTrue();

    /**
     * Count NFTs by AI model
     */
    long countByAiModel(String aiModel);

    /**
     * Count NFTs by style
     */
    long countByStyle(String style);

    /**
     * Count NFTs created in date range
     */
    @Query(value = "{'createdAt': {$gte: ?0, $lte: ?1}}", count = true)
    long countByCreatedAtBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);

    /**
     * Count NFTs sold in date range
     */
    @Query(value = "{'soldAt': {$gte: ?0, $lte: ?1}}", count = true)
    long countBySoldAtBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);

    /**
     * Find NFTs with minimum views
     */
    @Query("{'views': {$gte: ?0}}")
    Page<Nft> findByViewsGreaterThanEqual(Long minViews, Pageable pageable);

    /**
     * Find NFTs with minimum likes
     */
    @Query("{'likes': {$gte: ?0}}")
    Page<Nft> findByLikesGreaterThanEqual(Long minLikes, Pageable pageable);

    /**
     * Find NFTs liked by specific user
     */
    @Query("{'likedBy': ?0}")
    Page<Nft> findByLikedByContaining(String userAddress, Pageable pageable);

    /**
     * Find NFTs viewed by specific user
     */
    @Query("{'viewedBy': ?0}")
    Page<Nft> findByViewedByContaining(String userAddress, Pageable pageable);

    /**
     * Find NFTs with specific attributes
     */
    @Query("{'attributes': {$in: ?0}}")
    Page<Nft> findByAttributesContaining(List<String> attributes, Pageable pageable);

    /**
     * Find NFTs by external URL
     */
    Nft findByExternalUrl(String externalUrl);

    /**
     * Find NFTs by background color
     */
    List<Nft> findByBackgroundColor(String backgroundColor);

    /**
     * Find NFTs with animation URL
     */
    @Query("{'animationUrl': {$exists: true, $ne: null}}")
    Page<Nft> findByAnimationUrlExists(Pageable pageable);

    /**
     * Find NFTs with 3D model URLs
     */
    @Query("{$or: [{'image_glb_url': {$exists: true, $ne: null}}, {'image_gltf_url': {$exists: true, $ne: null}}]}")
    Page<Nft> findBy3DModelUrlsExists(Pageable pageable);

    /**
     * Find NFTs by price greater than
     */
    @Query("{'price': {$gt: ?0}}")
    Page<Nft> findByPriceGreaterThan(BigInteger price, Pageable pageable);

    /**
     * Find NFTs by price less than
     */
    @Query("{'price': {$lt: ?0}}")
    Page<Nft> findByPriceLessThan(BigInteger price, Pageable pageable);

    /**
     * Find NFTs by sale price greater than
     */
    @Query("{'salePrice': {$gt: ?0}}")
    Page<Nft> findBySalePriceGreaterThan(BigInteger salePrice, Pageable pageable);

    /**
     * Find NFTs by sale price less than
     */
    @Query("{'salePrice': {$lt: ?0}}")
    Page<Nft> findBySalePriceLessThan(BigInteger salePrice, Pageable pageable);

    /**
     * Find NFTs with YouTube URL
     */
    @Query("{'youtube_url': {$exists: true, $ne: null}}")
    Page<Nft> findByYoutubeUrlExists(Pageable pageable);

    /**
     * Find NFTs with image data
     */
    @Query("{'image_data': {$exists: true, $ne: null}}")
    Page<Nft> findByImageDataExists(Pageable pageable);

    /**
     * Find NFTs by currency
     */
    Page<Nft> findByCurrency(String currency, Pageable pageable);

    /**
     * Find NFTs listed in date range
     */
    @Query("{'listedAt': {$gte: ?0, $lte: ?1}}")
    Page<Nft> findByListedAtBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate, Pageable pageable);

    /**
     * Find NFTs by buyer address
     */
    Page<Nft> findByBuyerAddress(String buyerAddress, Pageable pageable);

    /**
     * Find NFTs with followers count
     */
    @Query("{'followers': {$gte: ?0}}")
    Page<Nft> findByFollowersGreaterThanEqual(Long minFollowers, Pageable pageable);

    /**
     * Find NFTs with following count
     */
    @Query("{'following': {$gte: ?0}}")
    Page<Nft> findByFollowingGreaterThanEqual(Long minFollowing, Pageable pageable);
} 