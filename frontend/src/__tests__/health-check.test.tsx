import { describe, it, expect, vi, beforeEach, afterEach } from '@jest/globals'
import { healthCheckApi } from '../api/health-check'

// Mock the api client
vi.mock('../utils/api', () => ({
  default: {
    get: vi.fn()
  }
}))

const mockApi = await import('../utils/api')

describe('Health Check System', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('should detect available modules', async () => {
    // Mock successful response
    (mockApi.default.get as jest.Mock).mockResolvedValue({ status: 200, data: [] })

    const result = await healthCheckApi.checkModule('user')
    
    expect(result).toEqual({
      moduleName: 'user',
      status: 'AVAILABLE',
      response: 200
    })
    expect(mockApi.default.get).toHaveBeenCalledWith('/api/user')
  })

  it('should detect unavailable modules', async () => {
    // Mock failed response
    (mockApi.default.get as jest.Mock).mockRejectedValue(new Error('Network error'))

    const result = await healthCheckApi.checkModule('missing-module')
    
    expect(result).toEqual({
      moduleName: 'missing-module',
      status: 'UNAVAILABLE',
      error: new Error('Network error')
    })
  })

  it('should check all required modules', async () => {
    // Mock responses for all modules
    (mockApi.default.get as jest.Mock).mockImplementation((url) => {
      if (url === '/api/auth') {
        return Promise.resolve({ status: 200, data: [] })
      }
      return Promise.reject(new Error('Not found'))
    })

    const results = await healthCheckApi.checkAllModules()
    
    // Should check all required modules
    expect(results).toHaveLength(11) // 11 modules in the list
    
    // Auth should be available
    const authModule = results.find(r => r.moduleName === 'auth')
    expect(authModule).toEqual({
      moduleName: 'auth',
      status: 'AVAILABLE',
      response: 200
    })
    
    // Other modules should be unavailable
    const userModule = results.find(r => r.moduleName === 'user')
    expect(userModule?.status).toBe('UNAVAILABLE')
  })

  it('should generate fix suggestions for missing modules', () => {
    const suggestions = healthCheckApi.generateFixSuggestion('test-module')
    
    // Should contain controller stub
    expect(suggestions.controllerStub).toContain('@RestController')
    expect(suggestions.controllerStub).toContain('/api/test-module')
    
    // Should contain SQL migration
    expect(suggestions.sqlMigration).toContain('CREATE TABLE test-module')
    
    // Should contain DTO example
    expect(suggestions.dtoExample).toContain('public class TestModuleDto')
  })
})