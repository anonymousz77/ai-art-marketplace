const { expect } = require("chai");
const { ethers } = require("hardhat");

describe("AiArtMarketplace", function () {
  let aiArtMarketplace;
  let owner;
  let artist;
  let buyer;
  let addr1;
  let addr2;

  beforeEach(async function () {
    // Get signers
    [owner, artist, buyer, addr1, addr2] = await ethers.getSigners();

    // Deploy contract
    const AiArtMarketplace = await ethers.getContractFactory("AiArtMarketplace");
    aiArtMarketplace = await AiArtMarketplace.deploy();
    await aiArtMarketplace.deployed();
  });

  describe("Deployment", function () {
    it("Should set the right owner", async function () {
      expect(await aiArtMarketplace.owner()).to.equal(owner.address);
    });

    it("Should have correct name and symbol", async function () {
      expect(await aiArtMarketplace.name()).to.equal("AI Art NFT");
      expect(await aiArtMarketplace.symbol()).to.equal("AIART");
    });

    it("Should start with 0 total NFTs", async function () {
      expect(await aiArtMarketplace.getTotalNFTs()).to.equal(0);
    });
  });

  describe("Minting", function () {
    const tokenURI = "ipfs://QmTest123";

    it("Should mint NFT successfully", async function () {
      await expect(aiArtMarketplace.mintTo(artist.address, tokenURI))
        .to.emit(aiArtMarketplace, "NFTMinted")
        .withArgs(1, artist.address, tokenURI);

      expect(await aiArtMarketplace.ownerOf(1)).to.equal(artist.address);
      expect(await aiArtMarketplace.tokenURI(1)).to.equal(tokenURI);
      expect(await aiArtMarketplace.getTotalNFTs()).to.equal(1);
    });

    it("Should store NFT data correctly", async function () {
      await aiArtMarketplace.mintTo(artist.address, tokenURI);
      
      const nft = await aiArtMarketplace.getNFT(1);
      expect(nft.tokenId).to.equal(1);
      expect(nft.creator).to.equal(artist.address);
      expect(nft.price).to.equal(0);
      expect(nft.isForSale).to.equal(false);
      expect(nft.tokenURI).to.equal(tokenURI);
      expect(nft.createdAt).to.be.gt(0);
    });

    it("Should add NFT to creator's list", async function () {
      await aiArtMarketplace.mintTo(artist.address, tokenURI);
      
      const creatorNFTs = await aiArtMarketplace.getNFTsByCreator(artist.address);
      expect(creatorNFTs.length).to.equal(1);
      expect(creatorNFTs[0]).to.equal(1);
    });

    it("Should fail to mint with empty tokenURI", async function () {
      await expect(
        aiArtMarketplace.mintTo(artist.address, "")
      ).to.be.revertedWith("Token URI cannot be empty");
    });

    it("Should fail to mint to zero address", async function () {
      await expect(
        aiArtMarketplace.mintTo(ethers.constants.AddressZero, tokenURI)
      ).to.be.revertedWith("Invalid recipient address");
    });
  });

  describe("Listing and Sales", function () {
    const tokenURI = "ipfs://QmTest123";
    const price = ethers.utils.parseEther("1.0");

    beforeEach(async function () {
      await aiArtMarketplace.mintTo(artist.address, tokenURI);
    });

    it("Should list NFT for sale", async function () {
      await expect(aiArtMarketplace.connect(artist).listNFT(1, price))
        .to.emit(aiArtMarketplace, "NFTListed")
        .withArgs(1, price);

      const nft = await aiArtMarketplace.getNFT(1);
      expect(nft.price).to.equal(price);
      expect(nft.isForSale).to.equal(true);
    });

    it("Should fail to list non-existent NFT", async function () {
      await expect(
        aiArtMarketplace.connect(artist).listNFT(999, price)
      ).to.be.revertedWith("NFT does not exist");
    });

    it("Should fail to list NFT by non-owner", async function () {
      await expect(
        aiArtMarketplace.connect(buyer).listNFT(1, price)
      ).to.be.revertedWith("Not the owner of this NFT");
    });

    it("Should fail to list with zero price", async function () {
      await expect(
        aiArtMarketplace.connect(artist).listNFT(1, 0)
      ).to.be.revertedWith("Price must be greater than 0");
    });

    it("Should buy NFT successfully", async function () {
      await aiArtMarketplace.connect(artist).listNFT(1, price);

      const initialBuyerBalance = await buyer.getBalance();
      const initialArtistBalance = await artist.getBalance();
      const initialOwnerBalance = await owner.getBalance();

      await expect(aiArtMarketplace.connect(buyer).buyNFT(1, { value: price }))
        .to.emit(aiArtMarketplace, "NFTSold")
        .withArgs(1, artist.address, buyer.address, price);

      expect(await aiArtMarketplace.ownerOf(1)).to.equal(buyer.address);

      // Check balances after sale
      const finalBuyerBalance = await buyer.getBalance();
      const finalArtistBalance = await artist.getBalance();
      const finalOwnerBalance = await owner.getBalance();

      // Buyer should have paid the full price
      expect(initialBuyerBalance.sub(finalBuyerBalance)).to.equal(price);

      // Artist should receive price minus fees
      const marketplaceFee = price.mul(250).div(10000); // 2.5%
      const artistRoyalty = price.mul(1000).div(10000); // 10%
      const artistReceives = price.sub(marketplaceFee).sub(artistRoyalty);
      expect(finalArtistBalance.sub(initialArtistBalance)).to.equal(artistReceives);

      // Owner should receive marketplace fee
      expect(finalOwnerBalance.sub(initialOwnerBalance)).to.equal(marketplaceFee);
    });

    it("Should fail to buy NFT with wrong price", async function () {
      await aiArtMarketplace.connect(artist).listNFT(1, price);

      await expect(
        aiArtMarketplace.connect(buyer).buyNFT(1, { value: price.div(2) })
      ).to.be.revertedWith("Incorrect payment amount");
    });

    it("Should fail to buy own NFT", async function () {
      await aiArtMarketplace.connect(artist).listNFT(1, price);

      await expect(
        aiArtMarketplace.connect(artist).buyNFT(1, { value: price })
      ).to.be.revertedWith("Cannot buy your own NFT");
    });

    it("Should fail to buy NFT not for sale", async function () {
      await expect(
        aiArtMarketplace.connect(buyer).buyNFT(1, { value: price })
      ).to.be.revertedWith("NFT is not for sale");
    });
  });

  describe("Price Updates", function () {
    const tokenURI = "ipfs://QmTest123";
    const initialPrice = ethers.utils.parseEther("1.0");
    const newPrice = ethers.utils.parseEther("2.0");

    beforeEach(async function () {
      await aiArtMarketplace.mintTo(artist.address, tokenURI);
      await aiArtMarketplace.connect(artist).listNFT(1, initialPrice);
    });

    it("Should update NFT price", async function () {
      await expect(aiArtMarketplace.connect(artist).updateNFTPrice(1, newPrice))
        .to.emit(aiArtMarketplace, "NFTPriceUpdated")
        .withArgs(1, newPrice);

      const nft = await aiArtMarketplace.getNFT(1);
      expect(nft.price).to.equal(newPrice);
    });

    it("Should fail to update price by non-owner", async function () {
      await expect(
        aiArtMarketplace.connect(buyer).updateNFTPrice(1, newPrice)
      ).to.be.revertedWith("Not the owner of this NFT");
    });

    it("Should fail to update price of non-listed NFT", async function () {
      await aiArtMarketplace.connect(artist).delistNFT(1);
      
      await expect(
        aiArtMarketplace.connect(artist).updateNFTPrice(1, newPrice)
      ).to.be.revertedWith("NFT is not listed for sale");
    });
  });

  describe("Delisting", function () {
    const tokenURI = "ipfs://QmTest123";
    const price = ethers.utils.parseEther("1.0");

    beforeEach(async function () {
      await aiArtMarketplace.mintTo(artist.address, tokenURI);
      await aiArtMarketplace.connect(artist).listNFT(1, price);
    });

    it("Should delist NFT", async function () {
      await expect(aiArtMarketplace.connect(artist).delistNFT(1))
        .to.emit(aiArtMarketplace, "NFTDelisted")
        .withArgs(1);

      const nft = await aiArtMarketplace.getNFT(1);
      expect(nft.isForSale).to.equal(false);
      expect(nft.price).to.equal(0);
    });

    it("Should fail to delist by non-owner", async function () {
      await expect(
        aiArtMarketplace.connect(buyer).delistNFT(1)
      ).to.be.revertedWith("Not the owner of this NFT");
    });
  });

  describe("Fee Withdrawal", function () {
    it("Should allow owner to withdraw fees", async function () {
      const initialBalance = await owner.getBalance();
      
      await aiArtMarketplace.withdrawFees();
      
      const finalBalance = await owner.getBalance();
      expect(finalBalance).to.equal(initialBalance);
    });

    it("Should fail for non-owner to withdraw fees", async function () {
      await expect(
        aiArtMarketplace.connect(artist).withdrawFees()
      ).to.be.revertedWith("Ownable: caller is not the owner");
    });
  });

  describe("Multiple NFTs", function () {
    it("Should handle multiple NFTs correctly", async function () {
      await aiArtMarketplace.mintTo(artist.address, "ipfs://QmTest1");
      await aiArtMarketplace.mintTo(artist.address, "ipfs://QmTest2");
      await aiArtMarketplace.mintTo(buyer.address, "ipfs://QmTest3");

      expect(await aiArtMarketplace.getTotalNFTs()).to.equal(3);

      const artistNFTs = await aiArtMarketplace.getNFTsByCreator(artist.address);
      expect(artistNFTs.length).to.equal(2);
      expect(artistNFTs[0]).to.equal(1);
      expect(artistNFTs[1]).to.equal(2);

      const buyerNFTs = await aiArtMarketplace.getNFTsByCreator(buyer.address);
      expect(buyerNFTs.length).to.equal(1);
      expect(buyerNFTs[0]).to.equal(3);
    });
  });
}); 