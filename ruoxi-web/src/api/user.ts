import request from './request'

export const userApi = {
  register: (data: { username: string; password: string; email?: string }) =>
    request.post('/user/register', data),
  login: (data: { username: string; password: string }) =>
    request.post('/user/login', data),
  getProfile: () =>
    request.get('/user/profile'),
  changePassword: (password: string) =>
    request.put('/user/password', { password })
}
