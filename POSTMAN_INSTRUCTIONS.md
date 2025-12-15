# Offket CRM API - Postman Collection Instructions

This document provides instructions on how to use the Postman collection for the Offket CRM API.

## Prerequisites

1. Install [Postman](https://www.postman.com/downloads/)
2. Make sure the Offket CRM backend is running on `http://localhost:8080`

## Importing the Collection

1. Open Postman
2. Click on the "Import" button in the top left corner
3. Select the `Offket CRM API.postman_collection.json` file
4. The collection will be imported with all API endpoints organized by category

## Using the Collection

### Environment Variables

The collection uses the following environment variables:

- `{{base_url}}` - The base URL of the API (default: http://localhost:8080)
- `{{access_token}}` - The JWT access token for authentication
- `{{refresh_token}}` - The refresh token for token renewal

### Authentication Flow

1. **Register a new user** (Optional):
   - Navigate to Auth → Register
   - Modify the request body with your desired credentials
   - Send the request

2. **Login**:
   - Navigate to Auth → Login
   - Modify the request body with your credentials
   - Send the request
   - Copy the `token` from the response body and set it as the value for `{{access_token}}`
   - Copy the `refreshToken` from the response body and set it as the value for `{{refresh_token}}`

3. **Using Authenticated Endpoints**:
   - All endpoints except Auth → Register and Auth → Login require authentication
   - The collection is configured to automatically use the `{{access_token}}` for all requests

### Refreshing Tokens

When your access token expires:

1. Navigate to Auth → Refresh Token
2. Send the request (it will automatically use your refresh token)
3. Update the `{{access_token}}` variable with the new token from the response

## API Categories

The collection is organized into the following categories:

### Auth
- Register
- Login
- Refresh Token
- Logout

### Users
- Create User
- Get User By ID
- Get User By Email
- Get All Users
- Search Users
- Update User
- Update User Password
- Delete User
- Activate User
- Deactivate User

### Leads
- Create Lead
- Get Lead By ID
- Get All Leads
- Update Lead
- Delete Lead
- Assign Lead to User
- Update Lead Status
- Convert Lead to Deal
- Get AI Lead Score
- Recalculate All Lead Scores

### Deals
- Create Deal
- Get Deal By ID
- Get All Deals
- Update Deal
- Delete Deal
- Assign Deal to User
- Update Deal Stage
- Update Deal Pipeline Stage
- Get Deal Probability
- Recalculate All Deal Probabilities

### Tickets
- Create Ticket
- Get Ticket By ID
- Get All Tickets
- Update Ticket
- Delete Ticket
- Assign Ticket to User
- Update Ticket Status
- Update Ticket Priority

### Tasks
- Create Task
- Get Task By ID
- Get All Tasks
- Update Task
- Delete Task
- Assign Task to User
- Update Task Status

### Reports
- Get Sales Report
- Export Sales Report to PDF
- Export Sales Report to Excel
- Get Lead Report
- Export Lead Report to PDF
- Export Lead Report to Excel
- Get Deal Report
- Export Deal Report to PDF
- Export Deal Report to Excel
- Get Ticket Report
- Export Ticket Report to PDF
- Export Ticket Report to Excel
- Get Dashboard Report
- Export Dashboard Report to PDF
- Export Dashboard Report to Excel
- Get Sales Report by Date Range

## Sample Data

The collection includes sample data in the request bodies. You may need to adjust the IDs and other values based on your specific data.

## Notes

1. Some endpoints require specific roles (ADMIN, SALE, SUPPORT)
2. Date formats should follow ISO 8601 standard (YYYY-MM-DD)
3. Make sure to update IDs in URLs and request bodies to match your data
4. File export endpoints will return binary data - Postman will prompt you to save the file

## Troubleshooting

1. **401 Unauthorized**: Make sure your access token is set correctly and hasn't expired
2. **403 Forbidden**: Check that your user has the required roles for the endpoint
3. **404 Not Found**: Verify that the IDs in your requests exist in the database
4. **500 Internal Server Error**: Check the backend logs for more details

For any issues, please check the backend server logs for detailed error information.