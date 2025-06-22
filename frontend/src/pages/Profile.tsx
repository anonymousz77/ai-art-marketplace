import React from 'react';
import { Card, Typography, Button, Space, Avatar, Divider } from 'antd';
import { UserOutlined, WalletOutlined, LogoutOutlined } from '@ant-design/icons';

const { Title, Paragraph, Text } = Typography;

const Profile: React.FC = () => {
  // Mock user data - replace with actual user data
  const user = {
    address: '0x1234...5678',
    nftsOwned: 0,
    nftsCreated: 0,
    totalValue: '0 ETH'
  };

  return (
    <div className="profile-page">
      <div className="container">
        <Title level={2}>Profile</Title>
        
        <Card className="profile-card">
          <Space direction="vertical" size="large" style={{ width: '100%' }}>
            <div className="profile-header">
              <Avatar size={64} icon={<UserOutlined />} />
              <div>
                <Title level={3}>Anonymous Artist</Title>
                <Text type="secondary">
                  <WalletOutlined /> {user.address}
                </Text>
              </div>
            </div>
            
            <Divider />
            
            <div className="profile-stats">
              <Space size="large">
                <div className="stat-item">
                  <Title level={4}>{user.nftsOwned}</Title>
                  <Text type="secondary">NFTs Owned</Text>
                </div>
                <div className="stat-item">
                  <Title level={4}>{user.nftsCreated}</Title>
                  <Text type="secondary">NFTs Created</Text>
                </div>
                <div className="stat-item">
                  <Title level={4}>{user.totalValue}</Title>
                  <Text type="secondary">Total Value</Text>
                </div>
              </Space>
            </div>
            
            <Button 
              type="primary" 
              danger 
              icon={<LogoutOutlined />}
            >
              Disconnect Wallet
            </Button>
          </Space>
        </Card>
      </div>
    </div>
  );
};

export default Profile; 