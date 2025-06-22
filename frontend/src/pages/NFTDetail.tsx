import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Card, Typography, Button, Space, Row, Col, Tag, Spin, message } from 'antd';
import { WalletOutlined } from '@ant-design/icons';
import useContract from '../hooks/useContract';
import { useWeb3React } from '@web3-react/core';
import { ethers } from 'ethers';

const { Title, Paragraph, Text } = Typography;

interface NftMetadata {
  name: string;
  description: string;
  image: string;
}

interface Nft {
  id: string;
  price: string;
  creator: string;
  owner: string;
  isForSale: boolean;
  metadata: NftMetadata;
}

const NFTDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const [nft, setNft] = useState<Nft | null>(null);
  const [loading, setLoading] = useState(true);
  const contract = useContract();
  const { account } = useWeb3React();
  const navigate = useNavigate();

  useEffect(() => {
    const fetchNft = async () => {
      if (!contract || !id) return;

      try {
        const nftData = await contract.getNFT(id);
        const owner = await contract.ownerOf(id);
        const tokenURI = await contract.tokenURI(id);
        
        const metadataResponse = await fetch(tokenURI.replace('ipfs://', 'https://ipfs.io/ipfs/'));
        const metadata: NftMetadata = await metadataResponse.json();

        setNft({
          id,
          price: ethers.utils.formatEther(nftData.price),
          creator: nftData.creator,
          owner,
          isForSale: nftData.isForSale,
          metadata,
        });
      } catch (error) {
        message.error('Failed to fetch NFT details');
      } finally {
        setLoading(false);
      }
    };

    fetchNft();
  }, [contract, id]);

  const handleBuy = async () => {
    if (!contract || !nft) return;

    setLoading(true);
    try {
      const tx = await contract.buyNFT(nft.id, {
        value: ethers.utils.parseEther(nft.price),
      });
      await tx.wait();
      message.success('NFT purchased successfully!');
      navigate('/profile');
    } catch (error) {
      message.error('Failed to purchase NFT');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="nft-detail-page" style={{ textAlign: 'center', marginTop: '50px' }}>
        <Spin size="large" />
        <Paragraph>Loading NFT details...</Paragraph>
      </div>
    );
  }

  if (!nft) {
    return (
      <div className="nft-detail-page" style={{ textAlign: 'center', marginTop: '50px' }}>
        <Title level={3}>NFT not found</Title>
      </div>
    );
  }

  return (
    <div className="nft-detail-page">
      <div className="container">
        <Row gutter={[32, 32]}>
          <Col xs={24} lg={12}>
            <Card className="nft-image-card">
              <img alt={nft.metadata.name} src={nft.metadata.image.replace('ipfs://', 'https://ipfs.io/ipfs/')} style={{ width: '100%' }} />
            </Card>
          </Col>
          
          <Col xs={24} lg={12}>
            <Card className="nft-info-card">
              <Space direction="vertical" size="large" style={{ width: '100%' }}>
                <div>
                  <Title level={2}>{nft.metadata.name}</Title>
                  <Paragraph>{nft.metadata.description}</Paragraph>
                </div>
                
                <div className="nft-price">
                  <Title level={3} style={{ color: '#6366f1' }}>
                    {nft.price} ETH
                  </Title>
                </div>
                
                <div className="nft-actions">
                  {nft.isForSale && nft.owner.toLowerCase() !== account?.toLowerCase() && (
                    <Button type="primary" size="large" icon={<WalletOutlined />} onClick={handleBuy} loading={loading}>
                      Buy Now
                    </Button>
                  )}
                </div>
                
                <div className="nft-details">
                  <Row gutter={[16, 16]}>
                    <Col span={12}>
                      <Text strong>Creator:</Text>
                      <br />
                      <Text copyable>{nft.creator}</Text>
                    </Col>
                    <Col span={12}>
                      <Text strong>Owner:</Text>
                      <br />
                      <Text copyable>{nft.owner}</Text>
                    </Col>
                    <Col span={12}>
                      <Text strong>Token ID:</Text>
                      <br />
                      <Text>{nft.id}</Text>
                    </Col>
                    <Col span={12}>
                      <Text strong>Status:</Text>
                      <br />
                      {nft.isForSale ? <Tag color="green">For Sale</Tag> : <Tag color="red">Not for Sale</Tag>}
                    </Col>
                  </Row>
                </div>
              </Space>
            </Card>
          </Col>
        </Row>
      </div>
    </div>
  );
};

export default NFTDetail; 