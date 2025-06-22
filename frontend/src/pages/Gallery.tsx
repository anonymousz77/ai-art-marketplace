import React, { useState, useEffect } from 'react';
import { Card, Row, Col, Typography, Empty, Spin, message } from 'antd';
import { Link } from 'react-router-dom';
import useContract from '../hooks/useContract';
import { ethers } from 'ethers';

const { Title, Paragraph } = Typography;

interface NftMetadata {
  name: string;
  description: string;
  image: string;
}

interface Nft {
  id: string;
  price: string;
  metadata: NftMetadata;
}

const Gallery: React.FC = () => {
  const [nfts, setNfts] = useState<Nft[]>([]);
  const [loading, setLoading] = useState(true);
  const contract = useContract();

  useEffect(() => {
    const fetchNfts = async () => {
      if (!contract) return;

      try {
        const totalNfts = await contract.getTotalNFTs();
        const nftPromises: Promise<Nft | null>[] = [];

        for (let i = 1; i <= totalNfts.toNumber(); i++) {
          nftPromises.push(
            (async () => {
              try {
                const nftData = await contract.getNFT(i);
                if (!nftData.isForSale) return null;

                const tokenURI = await contract.tokenURI(i);
                const metadataResponse = await fetch(tokenURI.replace('ipfs://', 'https://ipfs.io/ipfs/'));
                const metadata: NftMetadata = await metadataResponse.json();
                
                return {
                  id: i.toString(),
                  price: ethers.utils.formatEther(nftData.price),
                  metadata,
                };
              } catch (error) {
                console.error(`Failed to fetch NFT ${i}`, error);
                return null;
              }
            })()
          );
        }

        const resolvedNfts = (await Promise.all(nftPromises)).filter(nft => nft !== null) as Nft[];
        setNfts(resolvedNfts);
      } catch (error) {
        message.error('Failed to fetch NFTs');
      } finally {
        setLoading(false);
      }
    };

    fetchNfts();
  }, [contract]);

  if (loading) {
    return (
      <div className="gallery-page" style={{ textAlign: 'center', marginTop: '50px' }}>
        <Spin size="large" />
        <Paragraph>Loading NFTs from the blockchain...</Paragraph>
      </div>
    );
  }

  return (
    <div className="gallery-page">
      <div className="container">
        <Title level={2}>NFT Gallery</Title>
        <Paragraph>
          Explore unique AI-generated art NFTs created by our community
        </Paragraph>
        
        {nfts.length > 0 ? (
          <Row gutter={[24, 24]}>
            {nfts.map((nft) => (
              <Col xs={24} sm={12} md={8} lg={6} key={nft.id}>
                <Link to={`/nfts/${nft.id}`}>
                  <Card
                    hoverable
                    cover={<img alt={nft.metadata.name} src={nft.metadata.image.replace('ipfs://', 'https://ipfs.io/ipfs/')} />}
                  >
                    <Card.Meta
                      title={nft.metadata.name}
                      description={`${nft.price} ETH`}
                    />
                  </Card>
                </Link>
              </Col>
            ))}
          </Row>
        ) : (
          <Empty
            image={Empty.PRESENTED_IMAGE_SIMPLE}
            description="No NFTs available for sale"
          />
        )}
      </div>
    </div>
  );
};

export default Gallery; 