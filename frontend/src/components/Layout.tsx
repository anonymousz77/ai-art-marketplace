import React from 'react';
import { Layout as AntLayout, Menu, Button, Space } from 'antd';
import { useNavigate, useLocation } from 'react-router-dom';
import { useWeb3React } from '@web3-react/core';
import { WalletOutlined, UserOutlined } from '@ant-design/icons';

const { Header, Content, Footer } = AntLayout;

interface LayoutProps {
  children: React.ReactNode;
}

const Layout: React.FC<LayoutProps> = ({ children }) => {
  const navigate = useNavigate();
  const location = useLocation();
  const { account, activate, deactivate } = useWeb3React();

  const menuItems = [
    {
      key: '/',
      label: 'Home',
      onClick: () => navigate('/')
    },
    {
      key: '/generate',
      label: 'Generate',
      onClick: () => navigate('/generate')
    },
    {
      key: '/gallery',
      label: 'Gallery',
      onClick: () => navigate('/gallery')
    },
    {
      key: '/profile',
      label: 'Profile',
      onClick: () => navigate('/profile')
    }
  ];

  return (
    <AntLayout className="app-layout">
      <Header className="app-header">
        <div className="header-content">
          <div className="logo" onClick={() => navigate('/')}>
            AI Art NFT
          </div>
          <Menu
            mode="horizontal"
            selectedKeys={[location.pathname]}
            items={menuItems}
            className="nav-menu"
          />
          <Space>
            {account ? (
              <Button 
                icon={<UserOutlined />}
                onClick={() => navigate('/profile')}
              >
                {account.slice(0, 6)}...{account.slice(-4)}
              </Button>
            ) : (
              <Button 
                type="primary" 
                icon={<WalletOutlined />}
                onClick={() => {/* Wallet connection logic */}}
              >
                Connect Wallet
              </Button>
            )}
          </Space>
        </div>
      </Header>
      
      <Content className="app-content">
        {children}
      </Content>
      
      <Footer className="app-footer">
        <div className="footer-content">
          <p>&copy; 2024 AI Art NFT Marketplace. All rights reserved.</p>
        </div>
      </Footer>
    </AntLayout>
  );
};

export default Layout; 