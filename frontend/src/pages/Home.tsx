import React, { useEffect, useState } from 'react';
import { List, Input, Card, Button, Typography, Space, Tag, Skeleton, Pagination } from 'antd';
import { useNavigate } from 'react-router-dom';
import { getNews } from '../api';
import { EyeOutlined, UserOutlined, PlusOutlined, SearchOutlined } from '@ant-design/icons';

const { Title, Paragraph } = Typography;

const Home: React.FC = () => {
  const [news, setNews] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState(1);
  const [total, setTotal] = useState(0);
  const [keyword, setKeyword] = useState('');
  const pageSize = 12;
  
  const navigate = useNavigate();

  const fetchNews = async (searchKeyword: string = '', page: number = 1) => {
    setLoading(true);
    try {
      const res = await getNews(searchKeyword, page, pageSize);
      setNews(res.data.data);
      setTotal(res.data.total);
    } catch (error) {
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchNews(keyword, currentPage);
  }, [currentPage]); // Only trigger when currentPage changes. Keyword changes are handled by search button.

  const onSearch = (value: string) => {
    setKeyword(value);
    setCurrentPage(1); // Reset to page 1
    fetchNews(value, 1);
  };

  const onPageChange = (page: number) => {
    setCurrentPage(page);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  return (
    <div className="space-y-8">
      <div className="flex flex-col md:flex-row justify-between items-center gap-6 mb-10">
        <div>
            <Title level={2} className="m-0 bg-clip-text text-transparent bg-gradient-to-r from-gray-900 to-gray-600 tracking-tight">
                最新动态
            </Title>
            <p className="text-gray-500 mt-2 text-base">探索校园发生的每一件新鲜事</p>
        </div>
        <Space size="middle" className="w-full md:w-auto">
           <Input.Search
            placeholder="搜索感兴趣的新闻..."
            allowClear
            onSearch={onSearch}
            enterButton={<Button type="primary" icon={<SearchOutlined />}>搜索</Button>}
            size="large"
            className="w-full md:w-80 search-input-rounded"
          />
           <Button type="primary" size="large" icon={<PlusOutlined />} onClick={() => navigate('/publish')} className="shadow-blue-500/30">
            发布
           </Button>
        </Space>
      </div>
      
      <List
        grid={{ gutter: 24, xs: 1, sm: 1, md: 2, lg: 2, xl: 3, xxl: 3 }}
        loading={loading}
        dataSource={loading ? Array.from({ length: 6 }).map((_, i) => ({ id: i, loading: true })) : news}
        renderItem={(item: any) => (
          <List.Item>
            {item.loading ? (
                <Card className="h-full">
                    <Skeleton active avatar paragraph={{ rows: 3 }} />
                </Card>
            ) : (
                <Card 
                    hoverable 
                    className="h-full flex flex-col group cursor-pointer"
                    bodyStyle={{ padding: '24px', display: 'flex', flexDirection: 'column', height: '100%' }}
                    onClick={() => navigate(`/news/${item.id}`)}
                >
                    <div className="flex-1">
                        <div className="flex justify-between items-start mb-4">
                            <Tag color="blue" className="rounded-full px-3 py-0.5 border-none bg-blue-50 text-blue-600 font-medium">新闻</Tag>
                            <span className="text-gray-400 text-xs" title={new Date(item.createdAt).toLocaleString()}>
                                {new Date(item.createdAt).toLocaleDateString()}
                            </span>
                        </div>
                        <div className="block mb-3">
                            <h3 className="text-xl font-bold text-gray-800 group-hover:text-blue-600 transition-colors truncate leading-snug" title={item.title}>
                                {item.title}
                            </h3>
                        </div>
                        <Paragraph ellipsis={{ rows: 3, expandable: false }} className="text-gray-500 leading-relaxed mb-6">
                            {item.content}
                        </Paragraph>
                    </div>
                    
                    <div className="flex items-center justify-between pt-4 border-t border-gray-100 mt-auto">
                        <div className="flex items-center gap-2 text-gray-400 text-sm">
                            <UserOutlined />
                            <span>{item.authorName || '未知'}</span>
                        </div>
                        <div className="flex items-center gap-4 text-gray-400 text-sm">
                            <span className="flex items-center gap-1"><EyeOutlined /> {item.viewCount}</span>
                        </div>
                    </div>
                </Card>
            )}
          </List.Item>
        )}
      />
      
      <div className="flex justify-center mt-12 pb-8">
        <Pagination 
            current={currentPage} 
            total={total} 
            pageSize={pageSize} 
            onChange={onPageChange} 
            showSizeChanger={false}
            className="shadow-sm bg-white/50 backdrop-blur-sm px-4 py-2 rounded-full"
        />
      </div>
    </div>
  );
};

export default Home;
