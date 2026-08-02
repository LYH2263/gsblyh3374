import React, { useState } from 'react';
import { Layout, Menu, Button, Dropdown, Avatar, Drawer } from 'antd';
import { Link, useNavigate, Outlet, useLocation } from 'react-router-dom';
import { UserOutlined, LogoutOutlined, HomeOutlined, DashboardOutlined, BookOutlined, MenuOutlined } from '@ant-design/icons';
import type { MenuProps } from 'antd';

const { Header, Content, Footer } = Layout;

const MainLayout: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const userStr = localStorage.getItem('user');
  const user = userStr ? JSON.parse(userStr) : null;

  const handleLogout = () => {
    localStorage.removeItem('user');
    navigate('/login');
  };

  const menuItems: MenuProps['items'] = [
    { key: '/', label: <Link to="/">首页</Link>, icon: <HomeOutlined /> },
    ...(user ? [{ key: '/favorites', label: <Link to="/favorites">我的收藏</Link>, icon: <BookOutlined /> }] : []),
    ...(user && user.role === 'ADMIN' ? [{ key: '/admin', label: <Link to="/admin">管理员后台</Link>, icon: <DashboardOutlined /> }] : []),
  ];

  const userMenuItems: MenuProps['items'] = [
    {
      key: 'profile',
      icon: <UserOutlined />,
      label: <Link to="/profile">个人中心</Link>,
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ];

  return (
    <Layout className="min-h-screen bg-transparent">
      <Header className="flex items-center justify-between h-16 px-4 md:px-8 bg-white/70 backdrop-blur-xl border-b border-white/20 sticky top-0 z-50 shadow-[0_4px_30px_rgba(0,0,0,0.03)]">
        <div 
            className="flex items-center gap-3 cursor-pointer group" 
            onClick={() => navigate('/')}
        >
            <div className="w-10 h-10 bg-gradient-to-tr from-blue-500 to-purple-500 rounded-xl flex items-center justify-center text-xl shadow-lg shadow-blue-500/20 transition-transform group-hover:scale-105 group-active:scale-95">
              🎓
            </div>
            <span className="text-xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-gray-800 to-gray-600 tracking-tight hidden md:block">
              高校信息发布平台
            </span>
            <span className="text-xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-gray-800 to-gray-600 tracking-tight md:hidden">
              高校信息
            </span>
        </div>

        {/* Desktop Menu */}
        <div className="hidden md:flex flex-1 items-center justify-end mr-8">
            <Menu 
                theme="light" 
                mode="horizontal" 
                selectedKeys={[location.pathname]} 
                items={menuItems} 
                className="bg-transparent border-b-0 text-base font-medium w-full justify-end" 
                style={{ lineHeight: '64px' }}
            />
        </div>

        {/* User Actions (Desktop & Mobile) */}
        <div className="hidden md:block">
          {user ? (
            <Dropdown menu={{ items: userMenuItems }} placement="bottomRight" arrow={{ pointAtCenter: true }} overlayClassName="pt-2">
              <div className="cursor-pointer flex items-center gap-3 hover:bg-gray-100/50 px-2 py-1.5 pl-3 rounded-full transition-all border border-transparent hover:border-gray-200">
                <span className="text-gray-700 font-medium text-sm">{user.username}</span>
                <Avatar className="bg-gradient-to-tr from-blue-400 to-blue-600" icon={<UserOutlined />} src={user.avatar} size="default" />
              </div>
            </Dropdown>
          ) : (
            <div className="space-x-3">
              <Button type="text" onClick={() => navigate('/login')}>登录</Button>
              <Button type="primary" onClick={() => navigate('/register')}>注册</Button>
            </div>
          )}
        </div>

        {/* Mobile Menu Button */}
        <div className="md:hidden flex items-center gap-4">
            {user && (
                <div onClick={() => navigate('/profile')} className="cursor-pointer">
                    <Avatar className="bg-gradient-to-tr from-blue-400 to-blue-600" icon={<UserOutlined />} src={user.avatar} size="default" />
                </div>
            )}
            <Button 
                type="text" 
                icon={<MenuOutlined style={{ fontSize: '20px' }} />} 
                onClick={() => setMobileMenuOpen(true)}
            />
        </div>

        {/* Mobile Drawer */}
        <Drawer
            title="菜单"
            placement="right"
            onClose={() => setMobileMenuOpen(false)}
            open={mobileMenuOpen}
            width={250}
        >
            <Menu 
                mode="vertical" 
                selectedKeys={[location.pathname]} 
                items={menuItems} 
                onClick={() => setMobileMenuOpen(false)}
                className="border-none text-base"
            />
            <div className="mt-8 border-t pt-4">
                {user ? (
                    <div className="flex flex-col gap-2">
                        <Button type="text" icon={<UserOutlined />} onClick={() => { navigate('/profile'); setMobileMenuOpen(false); }} className="text-left justify-start px-4">
                            个人中心
                        </Button>
                        <Button type="text" danger icon={<LogoutOutlined />} onClick={() => { handleLogout(); setMobileMenuOpen(false); }} className="text-left justify-start px-4">
                            退出登录
                        </Button>
                    </div>
                ) : (
                    <div className="flex flex-col gap-3 px-4">
                        <Button type="primary" block onClick={() => { navigate('/login'); setMobileMenuOpen(false); }}>登录</Button>
                        <Button block onClick={() => { navigate('/register'); setMobileMenuOpen(false); }}>注册</Button>
                    </div>
                )}
            </div>
        </Drawer>

      </Header>
      <Content className="px-4 py-6 md:px-8 md:py-10 max-w-7xl mx-auto w-full">
        <div 
            className="p-6 md:p-10 rounded-3xl min-h-[80vh] transition-all duration-500"
            style={{ background: 'rgba(255, 255, 255, 0.4)', backdropFilter: 'blur(20px)', boxShadow: '0 8px 32px 0 rgba(31, 38, 135, 0.05)' }}
        >
          <Outlet />
        </div>
      </Content>
      <Footer className="text-center text-gray-400 text-sm py-8 bg-transparent">
        <p className="mb-2">高校信息发布平台 ©2024</p>
        <p className="text-xs opacity-60">Created with ❤️ by Trae AI</p>
      </Footer>
    </Layout>
  );
};

export default MainLayout;
