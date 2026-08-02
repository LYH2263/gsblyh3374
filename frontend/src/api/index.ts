import client from './client';

export const login = (data: any) => client.post('/auth/login', data);
export const register = (data: any) => client.post('/auth/register', data);

export const getNews = (keyword?: string, page: number = 1, size: number = 12) => client.get('/news', { params: { keyword, page, size } });
export const getNewsById = (id: number) => client.get(`/news/${id}`);
export const publishNews = (data: any) => client.post('/news', data);
export const deleteNews = (id: number) => client.delete(`/news/${id}`);

export const getComments = (newsId: number) => client.get(`/comments/news/${newsId}`);
export const getCommentsByUserId = (userId: number) => client.get(`/comments/user/${userId}`);
export const addComment = (data: any) => client.post('/comments', data);
export const deleteComment = (id: number) => client.delete(`/comments/${id}`);

export const addFavorite = (userId: number, newsId: number) => client.post('/favorites', { userId, newsId });
export const removeFavorite = (userId: number, newsId: number) => client.delete('/favorites', { params: { userId, newsId } });
export const checkFavorite = (userId: number, newsId: number) => client.get('/favorites/check', { params: { userId, newsId } });
export const getFavorites = (userId: number) => client.get(`/favorites/user/${userId}`);

export const getUser = (id: number) => client.get(`/users/${id}`);
export const updateUser = (data: any) => client.put('/users', data);
export const getAllUsers = () => client.get('/users');
export const deleteUser = (id: number) => client.delete(`/users/${id}`);
