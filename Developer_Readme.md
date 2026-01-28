# Developer README - Testing Guide

## Quick Start

### Step 1: Start Server Module (Port 8112)
```bash
.\gradlew.bat server:bootRun
```
**Wait for:** `Started ServerApplication` message in console

### Step 2: Start API Module (Port 8111)
```bash
.\gradlew.bat api:bootRun
```
**Wait for:** `Started ApiApplication` message in console

---
## API Endpoints

1. **Get all employees:**
   ```
   GET http://localhost:8111/api/v1/employee
   ```
   Note the employee IDs from response

2. **Get employee by ID:**
   ```
   GET http://localhost:8111/api/v1/employee/{id}
   ```

3. **Search employees:**
   ```
   GET http://localhost:8111/api/v1/employee/search/{name-fragment}
   ```

4. **Get highest salary:**
   ```
   GET http://localhost:8111/api/v1/employee/highestSalary
   ```

5. **Get top 10 earners:**
   ```
   GET http://localhost:8111/api/v1/employee/topTenHighestEarningEmployeeNames
   ```

6. **Create employee:**
   ```
   POST http://localhost:8111/api/v1/employee
   Body: {"name": "Lal Chand", "salary": 50000, "age": 25, "title": "Developer"}
   ```

7. **Delete employee:**
   ```
   DELETE http://localhost:8111/api/v1/employee/{id}
   ```

---

## Features Implemented

✅ **Retry Mechanism:** Automatic retry on rate limiting (429) with exponential backoff  
✅ **Caching:** 60-second cache for employee list (reduces server calls)  
✅ **Error Handling:** Proper HTTP status codes (404, 500)  
✅ **Logging:** Comprehensive logging at all levels  
✅ **Validation:** Input validation for create employee  
✅ **Clean Architecture:** Layered design (Controller → Service → Client)
