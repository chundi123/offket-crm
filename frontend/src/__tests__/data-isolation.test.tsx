import { describe, it, expect } from '@jest/globals'

// Mock data following the data isolation rules
const mockUsers = [
  { id: '1', name: 'Admin User', role: 'ADMIN', orgId: 'org1' },
  { id: '2', name: 'Sales User 1', role: 'SALE', orgId: 'org1' },
  { id: '3', name: 'Sales User 2', role: 'SALE', orgId: 'org1' },
  { id: '4', name: 'Support User', role: 'SUPPORT', orgId: 'org1' },
]

const mockEntities = [
  // Sales User 1's data
  { id: '1', title: 'Lead 1', orgId: 'org1', ownerId: '2', createdBy: '2', teamId: null, sharedWith: [], visibility: 'PRIVATE' },
  { id: '2', title: 'Deal 1', orgId: 'org1', ownerId: '2', createdBy: '2', teamId: null, sharedWith: [], visibility: 'PRIVATE' },
  
  // Sales User 2's data
  { id: '3', title: 'Lead 2', orgId: 'org1', ownerId: '3', createdBy: '3', teamId: null, sharedWith: [], visibility: 'PRIVATE' },
  
  // Shared data
  { id: '4', title: 'Shared Lead', orgId: 'org1', ownerId: '2', createdBy: '2', teamId: null, sharedWith: ['3'], visibility: 'SHARED' },
  
  // Admin created data
  { id: '5', title: 'Admin Task', orgId: 'org1', ownerId: '1', createdBy: '1', teamId: null, sharedWith: [], visibility: 'PRIVATE' },
]

// Function to check if a user can access an entity based on data isolation rules
const canAccessEntity = (user: any, entity: any) => {
  // Check organization
  if (user.orgId !== entity.orgId) {
    return false
  }
  
  // Admin can access everything in their organization
  if (user.role === 'ADMIN') {
    return true
  }
  
  // Owner or creator can access
  if (user.id === entity.ownerId || user.id === entity.createdBy) {
    return true
  }
  
  // Shared with user
  if (entity.sharedWith.includes(user.id)) {
    return true
  }
  
  // Team member access
  if (entity.teamId && user.teamIds && user.teamIds.includes(entity.teamId)) {
    return true
  }
  
  return false
}

describe('Data Isolation Rules', () => {
  it('should allow users to access their own data', () => {
    const salesUser1 = mockUsers[1] // id: '2'
    const lead1 = mockEntities[0] // ownerId: '2'
    
    expect(canAccessEntity(salesUser1, lead1)).toBe(true)
  })
  
  it('should prevent users from accessing other users private data', () => {
    const salesUser1 = mockUsers[1] // id: '2'
    const lead2 = mockEntities[2] // ownerId: '3'
    
    expect(canAccessEntity(salesUser1, lead2)).toBe(false)
  })
  
  it('should allow access to shared data', () => {
    const salesUser2 = mockUsers[2] // id: '3'
    const sharedLead = mockEntities[3] // sharedWith: ['3']
    
    expect(canAccessEntity(salesUser2, sharedLead)).toBe(true)
  })
  
  it('should allow admin to access all data in their organization', () => {
    const adminUser = mockUsers[0] // role: 'ADMIN'
    
    // Test access to all entities
    mockEntities.forEach(entity => {
      expect(canAccessEntity(adminUser, entity)).toBe(true)
    })
  })
  
  it('should prevent access to data from different organizations', () => {
    const user = { ...mockUsers[1], orgId: 'org2' }
    const entity = mockEntities[0] // orgId: 'org1'
    
    expect(canAccessEntity(user, entity)).toBe(false)
  })
})