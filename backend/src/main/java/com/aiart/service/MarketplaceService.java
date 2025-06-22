package com.aiart.service;

import com.aiart.model.Nft;
import com.aiart.repository.NftRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

/**
 * Marketplace Service for NFT operations and data management
 * 
 * @author AI Art NFT Marketplace
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MarketplaceService {

    private final NftRepository nftRepository;

    /**
     * Save NFT to database
     * 
     * @param nft The NFT to save
     * @return Saved NFT
     */
    public Nft saveNFT(Nft nft) {
        try {
            log.info("Saving NFT with token ID: {}", nft.getTokenId());
            return nftRepository.save(nft);
        } catch (Exception e) {
            log.error("Error saving NFT", e);
            throw new RuntimeException("Failed to save NFT", e);
        }
    }

    /**
     * Get NFT by ID
     * 
     * @param id The NFT ID
     * @return NFT if found
     */
    public Nft getNFTById(String id) {
        try {
            log.info("Fetching NFT by ID: {}", id);
            Optional<Nft> nft = nftRepository.findById(id);
            return nft.orElse(null);
        } catch (Exception e) {
            log.error("Error fetching NFT by ID", e);
            throw new RuntimeException("Failed to fetch NFT", e);
        }
    }

    /**
     * Get NFT by token ID
     * 
     * @param tokenId The blockchain token ID
     * @return NFT if found
     */
    public Nft getNFTByTokenId(BigInteger tokenId) {
        try {
            log.info("Fetching NFT by token ID: {}", tokenId);
            return nftRepository.findByTokenId(tokenId);
        } catch (Exception e) {
            log.error("Error fetching NFT by token ID", e);
            throw new RuntimeException("Failed to fetch NFT", e);
        }
    }

    /**
     * Get all NFTs with pagination and filters
     * 
     * @param page Page number
     * @param size Page size
     * @param category Category filter
     * @param creator Creator address filter
     * @return List of NFTs
     */
    public List<Nft> getAllNFTs(int page, int size, String category, String creator) {
        try {
            log.info("Fetching NFTs - page: {}, size: {}, category: {}, creator: {}", 
                    page, size, category, creator);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Nft> nftPage;
            
            if (category != null && creator != null) {
                nftPage = nftRepository.findByCategoryAndCreatorAddress(category, creator, pageable);
            } else if (category != null) {
                nftPage = nftRepository.findByCategory(category, pageable);
            } else if (creator != null) {
                nftPage = nftRepository.findByCreatorAddress(creator, pageable);
            } else {
                nftPage = nftRepository.findAll(pageable);
            }
            
            return nftPage.getContent();
        } catch (Exception e) {
            log.error("Error fetching NFTs", e);
            throw new RuntimeException("Failed to fetch NFTs", e);
        }
    }

    /**
     * Get NFTs for sale
     * 
     * @param page Page number
     * @param size Page size
     * @return List of NFTs for sale
     */
    public List<Nft> getNFTsForSale(int page, int size) {
        try {
            log.info("Fetching NFTs for sale - page: {}, size: {}", page, size);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Nft> nftPage = nftRepository.findByIsForSaleTrue(pageable);
            
            return nftPage.getContent();
        } catch (Exception e) {
            log.error("Error fetching NFTs for sale", e);
            throw new RuntimeException("Failed to fetch NFTs for sale", e);
        }
    }

    /**
     * Get NFTs by creator
     * 
     * @param creatorAddress The creator's address
     * @param page Page number
     * @param size Page size
     * @return List of NFTs by creator
     */
    public List<Nft> getNFTsByCreator(String creatorAddress, int page, int size) {
        try {
            log.info("Fetching NFTs by creator: {} - page: {}, size: {}", creatorAddress, page, size);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Nft> nftPage = nftRepository.findByCreatorAddress(creatorAddress, pageable);
            
            return nftPage.getContent();
        } catch (Exception e) {
            log.error("Error fetching NFTs by creator", e);
            throw new RuntimeException("Failed to fetch NFTs by creator", e);
        }
    }

    /**
     * Get NFTs by owner
     * 
     * @param ownerAddress The owner's address
     * @param page Page number
     * @param size Page size
     * @return List of NFTs owned by address
     */
    public List<Nft> getNFTsByOwner(String ownerAddress, int page, int size) {
        try {
            log.info("Fetching NFTs by owner: {} - page: {}, size: {}", ownerAddress, page, size);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Nft> nftPage = nftRepository.findByOwnerAddress(ownerAddress, pageable);
            
            return nftPage.getContent();
        } catch (Exception e) {
            log.error("Error fetching NFTs by owner", e);
            throw new RuntimeException("Failed to fetch NFTs by owner", e);
        }
    }

    /**
     * Get total number of NFTs
     * 
     * @param category Category filter
     * @param creator Creator filter
     * @return Total count
     */
    public long getTotalNFTs(String category, String creator) {
        try {
            if (category != null && creator != null) {
                return nftRepository.countByCategoryAndCreatorAddress(category, creator);
            } else if (category != null) {
                return nftRepository.countByCategory(category);
            } else if (creator != null) {
                return nftRepository.countByCreatorAddress(creator);
            } else {
                return nftRepository.count();
            }
        } catch (Exception e) {
            log.error("Error counting NFTs", e);
            throw new RuntimeException("Failed to count NFTs", e);
        }
    }

    /**
     * Get total NFTs for sale
     * 
     * @return Total count of NFTs for sale
     */
    public long getTotalNFTsForSale() {
        try {
            return nftRepository.countByIsForSaleTrue();
        } catch (Exception e) {
            log.error("Error counting NFTs for sale", e);
            throw new RuntimeException("Failed to count NFTs for sale", e);
        }
    }

    /**
     * Update NFT price
     * 
     * @param id The NFT ID
     * @param price The new price
     * @param isForSale Whether the NFT is for sale
     * @return Updated NFT
     */
    public Nft updateNFTPrice(String id, BigInteger price, Boolean isForSale) {
        try {
            log.info("Updating NFT {} price to {} and forSale to {}", id, price, isForSale);
            
            Nft nft = getNFTById(id);
            if (nft == null) {
                throw new RuntimeException("NFT not found");
            }
            
            nft.setPrice(price);
            nft.setIsForSale(isForSale);
            
            return saveNFT(nft);
        } catch (Exception e) {
            log.error("Error updating NFT price", e);
            throw new RuntimeException("Failed to update NFT price", e);
        }
    }

    /**
     * Transfer NFT ownership
     * 
     * @param id The NFT ID
     * @param newOwner The new owner address
     * @return Updated NFT
     */
    public Nft transferNFT(String id, String newOwner) {
        try {
            log.info("Transferring NFT {} to {}", id, newOwner);
            
            Nft nft = getNFTById(id);
            if (nft == null) {
                throw new RuntimeException("NFT not found");
            }
            
            nft.setOwnerAddress(newOwner);
            nft.setIsForSale(false);
            nft.setPrice(BigInteger.ZERO);
            
            return saveNFT(nft);
        } catch (Exception e) {
            log.error("Error transferring NFT", e);
            throw new RuntimeException("Failed to transfer NFT", e);
        }
    }

    /**
     * Delete NFT
     * 
     * @param id The NFT ID
     */
    public void deleteNFT(String id) {
        try {
            log.info("Deleting NFT: {}", id);
            nftRepository.deleteById(id);
        } catch (Exception e) {
            log.error("Error deleting NFT", e);
            throw new RuntimeException("Failed to delete NFT", e);
        }
    }

    /**
     * Search NFTs by name or description
     * 
     * @param query Search query
     * @param page Page number
     * @param size Page size
     * @return List of matching NFTs
     */
    public List<Nft> searchNFTs(String query, int page, int size) {
        try {
            log.info("Searching NFTs with query: {} - page: {}, size: {}", query, page, size);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Nft> nftPage = nftRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    query, query, pageable);
            
            return nftPage.getContent();
        } catch (Exception e) {
            log.error("Error searching NFTs", e);
            throw new RuntimeException("Failed to search NFTs", e);
        }
    }

    /**
     * Get trending NFTs (most viewed/liked)
     * 
     * @param page Page number
     * @param size Page size
     * @return List of trending NFTs
     */
    public List<Nft> getTrendingNFTs(int page, int size) {
        try {
            log.info("Fetching trending NFTs - page: {}, size: {}", page, size);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Nft> nftPage = nftRepository.findByOrderByViewsDescLikesDesc(pageable);
            
            return nftPage.getContent();
        } catch (Exception e) {
            log.error("Error fetching trending NFTs", e);
            throw new RuntimeException("Failed to fetch trending NFTs", e);
        }
    }

    /**
     * Increment NFT views
     * 
     * @param id The NFT ID
     */
    public void incrementViews(String id) {
        try {
            log.info("Incrementing views for NFT: {}", id);
            
            Nft nft = getNFTById(id);
            if (nft != null) {
                nft.setViews(nft.getViews() != null ? nft.getViews() + 1 : 1L);
                saveNFT(nft);
            }
        } catch (Exception e) {
            log.error("Error incrementing NFT views", e);
        }
    }

    /**
     * Like/unlike NFT
     * 
     * @param id The NFT ID
     * @param userAddress The user's address
     * @param like Whether to like or unlike
     */
    public void toggleLike(String id, String userAddress, boolean like) {
        try {
            log.info("Toggling like for NFT: {} by user: {} to: {}", id, userAddress, like);
            
            Nft nft = getNFTById(id);
            if (nft != null) {
                if (like) {
                    nft.setLikes(nft.getLikes() != null ? nft.getLikes() + 1 : 1L);
                    if (nft.getLikedBy() != null) {
                        nft.getLikedBy().add(userAddress);
                    } else {
                        nft.setLikedBy(java.util.List.of(userAddress));
                    }
                } else {
                    nft.setLikes(nft.getLikes() != null ? Math.max(0, nft.getLikes() - 1) : 0L);
                    if (nft.getLikedBy() != null) {
                        nft.getLikedBy().remove(userAddress);
                    }
                }
                saveNFT(nft);
            }
        } catch (Exception e) {
            log.error("Error toggling NFT like", e);
        }
    }
} 