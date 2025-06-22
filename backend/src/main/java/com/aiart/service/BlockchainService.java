package com.aiart.service;

import com.aiart.contracts.AiArtMarketplace;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.StaticGasProvider;

import java.math.BigInteger;
import java.util.concurrent.CompletableFuture;


/**
 * Blockchain Service for Ethereum smart contract interactions
 * 
 * @author AI Art NFT Marketplace
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BlockchainService {

    @Value("${app.blockchain.rpc-url}")
    private String rpcUrl;

    @Value("${app.blockchain.contract-address}")
    private String contractAddress;

    @Value("${app.blockchain.private-key}")
    private String privateKey;

    private Web3j web3j;
    private Credentials credentials;
    private ContractGasProvider gasProvider;
    private AiArtMarketplace contract;

    @PostConstruct
    public void initialize() {
        try {
            web3j = Web3j.build(new HttpService(rpcUrl));
            credentials = Credentials.create(privateKey);
            gasProvider = new StaticGasProvider(web3j.ethGasPrice().send().getGasPrice(), BigInteger.valueOf(3_000_000));
            contract = AiArtMarketplace.load(contractAddress, web3j, credentials, gasProvider);
            log.info("Blockchain service initialized successfully. Contract loaded at address: {}", contractAddress);
        } catch (Exception e) {
            log.error("Failed to initialize blockchain service", e);
            throw new RuntimeException("Blockchain initialization failed", e);
        }
    }

    /**
     * Mint NFT on the blockchain
     * 
     * @param toAddress Recipient address
     * @param tokenURI IPFS URI of the NFT metadata
     * @return Transaction hash
     */
    public CompletableFuture<String> mintNFT(String toAddress, String tokenURI) {
        log.info("Minting NFT to address: {} with tokenURI: {}", toAddress, tokenURI);
        try {
            return contract.mintTo(toAddress, tokenURI).sendAsync()
                    .thenApply(TransactionReceipt::getTransactionHash)
                    .whenComplete((hash, ex) -> {
                        if (ex != null) {
                            log.error("Error minting NFT", ex);
                        } else {
                            log.info("NFT Minted successfully. Transaction hash: {}", hash);
                        }
                    });
        } catch (Exception e) {
            log.error("Error calling mintNFT", e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Get NFT data from blockchain
     * 
     * @param tokenId The token ID
     * @return NFT data
     */
    public CompletableFuture<NftData> getNFTData(BigInteger tokenId) {
        log.info("Fetching NFT data for token ID: {}", tokenId);
        try {
            return contract.getNFT(tokenId).sendAsync()
                    .thenCombine(contract.ownerOf(tokenId).sendAsync(), (nft, owner) -> new NftData(
                            nft.tokenId,
                            owner,
                            nft.creator,
                            nft.tokenURI,
                            nft.isForSale,
                            nft.price
                    )).whenComplete((data, ex) -> {
                        if (ex != null) {
                            log.error("Error fetching NFT data", ex);
                        } else {
                            log.info("Fetched NFT data: {}", data);
                        }
                    });
        } catch (Exception e) {
            log.error("Error calling getNFTData", e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * List NFT for sale
     * 
     * @param tokenId The token ID
     * @param price The price in wei
     * @return Transaction hash
     */
    public CompletableFuture<String> listNFT(BigInteger tokenId, BigInteger price) {
        log.info("Listing NFT {} for sale at price: {} wei", tokenId, price);
        try {
            return contract.listNFT(tokenId, price).sendAsync()
                    .thenApply(TransactionReceipt::getTransactionHash)
                    .whenComplete((hash, ex) -> {
                        if (ex != null) {
                            log.error("Error listing NFT", ex);
                        } else {
                            log.info("NFT listed successfully. Transaction hash: {}", hash);
                        }
                    });
        } catch (Exception e) {
            log.error("Error calling listNFT", e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Buy NFT
     * 
     * @param tokenId The token ID
     * @param price The price in wei
     * @return Transaction hash
     */
    public CompletableFuture<String> buyNFT(BigInteger tokenId, BigInteger price) {
        log.info("Buying NFT {} for price: {} wei", tokenId, price);
        try {
            return contract.buyNFT(tokenId, price).sendAsync()
                    .thenApply(TransactionReceipt::getTransactionHash)
                    .whenComplete((hash, ex) -> {
                        if (ex != null) {
                            log.error("Error buying NFT", ex);
                        } else {
                            log.info("NFT bought successfully. Transaction hash: {}", hash);
                        }
                    });
        } catch (Exception e) {
            log.error("Error calling buyNFT", e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Get transaction receipt
     * 
     * @param transactionHash The transaction hash
     * @return Transaction receipt
     */
    public CompletableFuture<TransactionReceipt> getTransactionReceipt(String transactionHash) {
        return web3j.ethGetTransactionReceipt(transactionHash)
                .sendAsync()
                .thenApply(response -> {
                    if (response.hasError()) {
                        log.error("Error getting transaction receipt: {}", response.getError().getMessage());
                        throw new RuntimeException("Error getting transaction receipt: " + response.getError().getMessage());
                    }
                    return response.getTransactionReceipt().orElse(null);
                });
    }

    /**
     * Get account balance
     * 
     * @param address The wallet address
     * @return Balance in wei
     */
    public CompletableFuture<BigInteger> getBalance(String address) {
        return web3j.ethGetBalance(address, org.web3j.protocol.core.DefaultBlockParameterName.LATEST)
                .sendAsync()
                .thenApply(ethGetBalance -> ethGetBalance.getBalance());
    }

    /**
     * Test blockchain connection
     * 
     * @return Connection status
     */
    public CompletableFuture<Boolean> testConnection() {
        return web3j.netVersion().sendAsync().thenApply(netVersion -> {
            boolean isConnected = netVersion != null && netVersion.getNetVersion() != null && !netVersion.getNetVersion().isEmpty();
            if (isConnected) {
                log.info("Successfully connected to Ethereum client. Net version: {}", netVersion.getNetVersion());
            } else {
                log.warn("Failed to connect to Ethereum client.");
            }
            return isConnected;
        });
    }

    /**
     * NFT Data DTO
     */
    @Data
    @RequiredArgsConstructor
    public static class NftData {
        private final BigInteger tokenId;
        private final String ownerAddress;
        private final String creatorAddress;
        private final String tokenURI;
        private final Boolean isForSale;
        private final BigInteger price;
    }
} 