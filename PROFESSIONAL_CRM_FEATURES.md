# Professional CRM Features Implementation Guide

## ✅ Completed

### 1. Permission System
- Created `frontend/src/utils/permissions.js` with role-based permission checks
- Functions: `hasRole()`, `canPerformOperation()`, `canConvertLead()`, `canAssign()`

### 2. Redux Slices Enhanced
- **leadSlice.js**: Added `createLead`, `updateLead`, `deleteLead`, `convertLead` actions
- **dealSlice.js**: Added `fetchDealById`, `updateDeal`, `deleteDeal` actions

### 3. API Services Updated
- **leadApi.js**: Added `create`, `update`, `delete`, `convertToDeal` methods
- **dealApi.js**: Added `getById`, `update`, `delete` methods

## 🔄 Next Steps - Update Pages

### LeadsPage Updates Needed:
1. ✅ Import permission utilities
2. ✅ Get user roles from Redux
3. ✅ Show/hide buttons based on permissions:
   - "Add Lead" button: `canPerformOperation(roles, 'leads', 'create')`
   - Edit button: `canPerformOperation(roles, 'leads', 'update')`
   - Delete button: `canPerformOperation(roles, 'leads', 'delete')` (Admin only)
4. ✅ Implement create lead with API call
5. ✅ Implement update lead with modal
6. ✅ Implement delete lead with confirmation
7. ✅ Add assignment functionality

### DealsPage Updates Needed:
1. ✅ Import permission utilities
2. ✅ Get user roles from Redux
3. ✅ Show/hide buttons based on permissions
4. ✅ Implement full CRUD operations
5. ✅ Add assignment functionality

### TicketsPage Updates Needed:
1. ✅ Import permission utilities
2. ✅ Get user roles from Redux
3. ✅ Show/hide buttons based on permissions (Support can't delete)
4. ✅ Implement full CRUD operations
5. ✅ Add assignment functionality

### LeadDetails Updates Needed:
1. ✅ Import permission utilities
2. ✅ Get user roles from Redux
3. ✅ Show/hide buttons based on permissions
4. ✅ Enhanced convert-to-deal form with deal details
5. ✅ Assignment dropdown
6. ✅ Implement update and delete

## Role-Based Permissions Summary

| Module | Operation | Admin | Sales | Support |
|--------|-----------|-------|-------|---------|
| Leads | Create | ✅ | ✅ | ❌ |
| Leads | Read | ✅ | ✅ | ❌ |
| Leads | Update | ✅ | ✅ | ❌ |
| Leads | Delete | ✅ | ❌ | ❌ |
| Leads | Convert | ✅ | ✅ | ❌ |
| Deals | Create | ✅ | ✅ | ❌ |
| Deals | Read | ✅ | ✅ | ❌ |
| Deals | Update | ✅ | ✅ | ❌ |
| Deals | Delete | ✅ | ❌ | ❌ |
| Contacts | Create | ✅ | ✅ | ❌ |
| Contacts | Read | ✅ | ✅ | ✅ |
| Contacts | Update | ✅ | ✅ | ❌ |
| Contacts | Delete | ✅ | ❌ | ❌ |
| Tasks | All | ✅ | ✅ | ✅ |
| Tickets | Create | ✅ | ❌ | ✅ |
| Tickets | Read | ✅ | ❌ | ✅ |
| Tickets | Update | ✅ | ❌ | ✅ |
| Tickets | Delete | ✅ | ❌ | ❌ |

## Implementation Pattern

For each page, follow this pattern:

```javascript
import { useSelector } from 'react-redux';
import { canPerformOperation, canConvertLead, canAssign } from '../../utils/permissions';

const MyPage = () => {
  const { user } = useSelector((state) => state.auth);
  const userRoles = user?.roles || [];
  
  const canCreate = canPerformOperation(userRoles, 'leads', 'create');
  const canUpdate = canPerformOperation(userRoles, 'leads', 'update');
  const canDelete = canPerformOperation(userRoles, 'leads', 'delete');
  const canConvert = canConvertLead(userRoles);
  
  return (
    <>
      {canCreate && <Button onClick={handleCreate}>Add Lead</Button>}
      {canUpdate && <Button onClick={handleEdit}>Edit</Button>}
      {canDelete && <Button onClick={handleDelete}>Delete</Button>}
      {canConvert && <Button onClick={handleConvert}>Convert</Button>}
    </>
  );
};
```

## Professional Features to Add

1. **Assignment Functionality**
   - Dropdown to select user from team
   - Show assigned user in table
   - Filter by assigned user

2. **Convert Lead to Deal**
   - Modal with deal form
   - Pre-fill from lead data
   - Create deal and mark lead as converted

3. **Bulk Operations**
   - Select multiple items
   - Bulk assign
   - Bulk delete (Admin only)
   - Bulk export

4. **Advanced Filters**
   - Date range
   - Custom fields
   - Saved filters

5. **Activity Timeline**
   - Show all changes
   - Comments/notes
   - File attachments

All these features should respect role-based permissions!

