// SPDX-License-Identifier: MIT
pragma solidity ^0.8.19;

import "@openzeppelin/contracts/token/ERC721/ERC721.sol";
import "@openzeppelin/contracts/token/ERC721/extensions/ERC721URIStorage.sol";
import "@openzeppelin/contracts/access/Ownable.sol";
import "@openzeppelin/contracts/security/ReentrancyGuard.sol";
import "@openzeppelin/contracts/utils/Counters.sol";

/**
 * @title AiArtMarketplace
 * @dev ERC-721 NFT contract for AI-generated art with marketplace functionality
 */
contract AiArtMarketplace is ERC721, ERC721URIStorage, Ownable, ReentrancyGuard {
    using Counters for Counters.Counter;
    
    Counters.Counter private _tokenIds;
    
    // Marketplace fee (2.5%)
    uint256 public constant MARKETPLACE_FEE = 250; // 2.5% = 250 basis points
    uint256 public constant FEE_DENOMINATOR = 10000;
    
    // Artist royalty (10%)
    uint256 public constant ARTIST_ROYALTY = 1000; // 10% = 1000 basis points
    
    // NFT struct
    struct NFT {
        uint256 tokenId;
        address creator;
        uint256 price;
        bool isForSale;
        string tokenURI;
        uint256 createdAt;
    }
    
    // Mapping from token ID to NFT data
    mapping(uint256 => NFT) public nfts;
    
    // Mapping from creator to their NFTs
    mapping(address => uint256[]) public creatorNFTs;
    
    // Events
    event NFTMinted(uint256 indexed tokenId, address indexed creator, string tokenURI);
    event NFTListed(uint256 indexed tokenId, uint256 price);
    event NFTSold(uint256 indexed tokenId, address indexed seller, address indexed buyer, uint256 price);
    event NFTPriceUpdated(uint256 indexed tokenId, uint256 newPrice);
    event NFTDelisted(uint256 indexed tokenId);
    
    constructor() ERC721("AI Art NFT", "AIART") {
        _tokenIds.increment(); // Start from token ID 1
    }
    
    /**
     * @dev Mint a new NFT
     * @param to Address to mint the NFT to
     * @param tokenURI IPFS URI of the NFT metadata
     * @return tokenId The ID of the newly minted NFT
     */
    function mintTo(address to, string memory tokenURI) 
        public 
        returns (uint256 tokenId) 
    {
        require(to != address(0), "Invalid recipient address");
        require(bytes(tokenURI).length > 0, "Token URI cannot be empty");
        
        tokenId = _tokenIds.current();
        _tokenIds.increment();
        
        _safeMint(to, tokenId);
        _setTokenURI(tokenId, tokenURI);
        
        // Store NFT data
        nfts[tokenId] = NFT({
            tokenId: tokenId,
            creator: to,
            price: 0,
            isForSale: false,
            tokenURI: tokenURI,
            createdAt: block.timestamp
        });
        
        // Add to creator's NFT list
        creatorNFTs[to].push(tokenId);
        
        emit NFTMinted(tokenId, to, tokenURI);
        
        return tokenId;
    }
    
    /**
     * @dev List an NFT for sale
     * @param tokenId The ID of the NFT to list
     * @param price The price in wei
     */
    function listNFT(uint256 tokenId, uint256 price) public {
        require(_exists(tokenId), "NFT does not exist");
        require(ownerOf(tokenId) == msg.sender, "Not the owner of this NFT");
        require(price > 0, "Price must be greater than 0");
        
        nfts[tokenId].price = price;
        nfts[tokenId].isForSale = true;
        
        emit NFTListed(tokenId, price);
    }
    
    /**
     * @dev Buy an NFT
     * @param tokenId The ID of the NFT to buy
     */
    function buyNFT(uint256 tokenId) public payable nonReentrant {
        require(_exists(tokenId), "NFT does not exist");
        require(nfts[tokenId].isForSale, "NFT is not for sale");
        require(msg.value == nfts[tokenId].price, "Incorrect payment amount");
        require(ownerOf(tokenId) != msg.sender, "Cannot buy your own NFT");
        
        address seller = ownerOf(tokenId);
        address creator = nfts[tokenId].creator;
        uint256 price = nfts[tokenId].price;
        
        // Calculate fees
        uint256 marketplaceFee = (price * MARKETPLACE_FEE) / FEE_DENOMINATOR;
        uint256 artistRoyalty = (price * ARTIST_ROYALTY) / FEE_DENOMINATOR;
        uint256 sellerAmount = price - marketplaceFee - artistRoyalty;
        
        // Transfer NFT
        _transfer(seller, msg.sender, tokenId);
        
        // Update NFT data
        nfts[tokenId].isForSale = false;
        nfts[tokenId].price = 0;
        
        // Transfer payments
        payable(seller).transfer(sellerAmount);
        payable(owner()).transfer(marketplaceFee);
        
        // Pay artist royalty if creator is different from seller
        if (creator != seller) {
            payable(creator).transfer(artistRoyalty);
        } else {
            // If creator is selling, add royalty to their payment
            payable(seller).transfer(artistRoyalty);
        }
        
        emit NFTSold(tokenId, seller, msg.sender, price);
    }
    
    /**
     * @dev Update NFT price
     * @param tokenId The ID of the NFT
     * @param newPrice The new price in wei
     */
    function updateNFTPrice(uint256 tokenId, uint256 newPrice) public {
        require(_exists(tokenId), "NFT does not exist");
        require(ownerOf(tokenId) == msg.sender, "Not the owner of this NFT");
        require(nfts[tokenId].isForSale, "NFT is not listed for sale");
        require(newPrice > 0, "Price must be greater than 0");
        
        nfts[tokenId].price = newPrice;
        
        emit NFTPriceUpdated(tokenId, newPrice);
    }
    
    /**
     * @dev Delist an NFT from sale
     * @param tokenId The ID of the NFT to delist
     */
    function delistNFT(uint256 tokenId) public {
        require(_exists(tokenId), "NFT does not exist");
        require(ownerOf(tokenId) == msg.sender, "Not the owner of this NFT");
        require(nfts[tokenId].isForSale, "NFT is not listed for sale");
        
        nfts[tokenId].isForSale = false;
        nfts[tokenId].price = 0;
        
        emit NFTDelisted(tokenId);
    }
    
    /**
     * @dev Get NFT data
     * @param tokenId The ID of the NFT
     * @return NFT data struct
     */
    function getNFT(uint256 tokenId) public view returns (NFT memory) {
        require(_exists(tokenId), "NFT does not exist");
        return nfts[tokenId];
    }
    
    /**
     * @dev Get all NFTs by creator
     * @param creator The creator's address
     * @return Array of token IDs
     */
    function getNFTsByCreator(address creator) public view returns (uint256[] memory) {
        return creatorNFTs[creator];
    }
    
    /**
     * @dev Get total number of NFTs
     * @return Total count
     */
    function getTotalNFTs() public view returns (uint256) {
        return _tokenIds.current() - 1;
    }
    
    /**
     * @dev Set base URI for token URIs
     * @param baseURI The base URI
     */
    function setBaseURI(string memory baseURI) public onlyOwner {
        // This would require implementing _baseURI() in ERC721
    }
    
    // Override required functions
    function _burn(uint256 tokenId) internal override(ERC721, ERC721URIStorage) {
        super._burn(tokenId);
    }
    
    function tokenURI(uint256 tokenId) public view override(ERC721, ERC721URIStorage) returns (string memory) {
        return super.tokenURI(tokenId);
    }
    
    function supportsInterface(bytes4 interfaceId) public view override(ERC721, ERC721URIStorage) returns (bool) {
        return super.supportsInterface(interfaceId);
    }
    
    /**
     * @dev Withdraw marketplace fees
     */
    function withdrawFees() public onlyOwner {
        payable(owner()).transfer(address(this).balance);
    }
} 