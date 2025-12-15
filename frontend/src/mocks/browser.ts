import { setupWorker, rest } from 'msw'
import { AuthResponse, User } from '../types'

const mockUsers: User[] = [
  {
    id: '1',
    email: 'admin@crm.com',
    name: 'Admin User',
    role: 'ADMIN',
    organizationId: 'org1',
    teamId: null
  },
  {
    id: '2',
    email: 'sales1@crm.com',
    name: 'Sales User 1',
    role: 'SALE',
    organizationId: 'org1',
    teamId: 'team-a'
  },
  {
    id: '3',
    email: 'sales2@crm.com',
    name: 'Sales User 2',
    role: 'SALE',
    organizationId: 'org1',
    teamId: 'team-b'
  },
  {
    id: '4',
    email: 'support1@crm.com',
    name: 'Support User 1',
    role: 'SUPPORT',
    organizationId: 'org1',
    teamId: 'queue-x'
  }
]

export const handlers = [
  rest.post('/api/auth/login', (req, res, ctx) => {
    const { email, password } = req.body as { email: string; password: string }
    
    // Simple mock authentication
    const user = mockUsers.find(u => u.email === email)
    
    if (!user) {
      return res(
        ctx.status(401),
        ctx.json({ message: 'Invalid credentials' })
      )
    }
    
    const response: AuthResponse = {
      token: 'mock-jwt-token',
      user
    }
    
    return res(
      ctx.json(response)
    )
  }),
  
  rest.post('/api/auth/register', (req, res, ctx) => {
    const { name, email, password, role } = req.body as { name: string; email: string; password: string; role: string }
    
    // Check if user already exists
    const existingUser = mockUsers.find(u => u.email === email)
    
    if (existingUser) {
      return res(
        ctx.status(400),
        ctx.json({ message: 'User already exists' })
      )
    }
    
    // Create new user
    const newUser: User = {
      id: String(mockUsers.length + 1),
      name,
      email,
      role: role as 'ADMIN' | 'SALE' | 'SUPPORT' | 'MANAGER' | 'VIEWER',
      organizationId: 'org1',
      teamId: null
    }
    
    mockUsers.push(newUser)
    
    const response: AuthResponse = {
      token: 'mock-jwt-token',
      user: newUser
    }
    
    return res(
      ctx.json(response)
    )
  }),
  
  rest.get('/api/auth/me', (req, res, ctx) => {
    const authHeader = req.headers.get('authorization')
    
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return res(
        ctx.status(401),
        ctx.json({ message: 'Unauthorized' })
      )
    }
    
    // Return the first user as a mock
    return res(
      ctx.json(mockUsers[0])
    )
  }),
  
  rest.post('/api/admin/impersonate', (req, res, ctx) => {
    const userId = req.url.searchParams.get('userId')
    
    const user = mockUsers.find(u => u.id === userId)
    
    if (!user) {
      return res(
        ctx.status(404),
        ctx.json({ message: 'User not found' })
      )
    }
    
    return res(
      ctx.json(user)
    )
  }),
  
  // Handle all other requests
  rest.get('*', (req, res, ctx) => {
    return res(ctx.status(404))
  }),
  rest.post('*', (req, res, ctx) => {
    return res(ctx.status(404))
  }),
  rest.put('*', (req, res, ctx) => {
    return res(ctx.status(404))
  }),
  rest.delete('*', (req, res, ctx) => {
    return res(ctx.status(404))
  }),
]

export const worker = setupWorker(...handlers)