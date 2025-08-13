# TaskGuard API Testing Guide

Comprehensive testing guide for the TaskGuard Management API covering unit tests, integration tests, API testing, and performance testing.

## 📋 Table of Contents

- [Quick Start](#-quick-start)
- [Automated Testing](#-automated-testing)
- [Manual API Testing](#-manual-api-testing)
- [Database Testing](#-database-testing)
- [Security Testing](#-security-testing)
- [Performance Testing](#-performance-testing)
- [Testing Tools](#-testing-tools)
- [CI/CD Testing](#-cicd-testing)
- [Troubleshooting](#-troubleshooting)

## 🚀 Quick Start

### Prerequisites

- Application running on `http://localhost:8080`
- Java 17+ and Maven installed
- curl or similar HTTP client
- Python 3 (for JSON formatting in scripts)

### Run All Tests

```bash
# 1. Start the application
mvn spring-boot:run

# 2. In another terminal, run the comprehensive test suite
./test-api.sh

# 3. Run unit tests
mvn test

# 4. Run integration tests
mvn verify
```

## 🤖 Automated Testing

### Unit Tests

Run all unit tests:

```bash
mvn test
```

Run specific test class:

```bash
mvn test -Dtest=TaskGuardApplicationTests
```

Run tests with coverage:

```bash
mvn test jacoco:report
# Coverage report: target/site/jacoco/index.html
```

### Integration Tests

```bash
# Run all integration tests
mvn verify

# Run with specific profile
mvn verify -Pintegration-tests

# Skip unit tests, run only integration tests
mvn verify -DskipUnitTests=true
```

### Test Results

- **Console Output**: Real-time test results
- **Surefire Reports**: `target/surefire-reports/`
- **Coverage Reports**: `target/site/jacoco/` (if configured)

## 🔧 Manual API Testing

### Health Check Tests

```bash
# Basic health check
curl http://localhost:8080/api/test/health

# Application info
curl http://localhost:8080/api/test/info

# Expected responses
{
  "status": "UP",
  "message": "TaskGuard API is running",
  "timestamp": 1755067347421
}
```

### Authentication Flow Testing

#### 1. User Registration

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }' | python3 -m json.tool
```

**Expected Response:**
```json
{
  "id": 1,
  "username": "testuser",
  "email": "test@example.com",
  "firstName": "Test",
  "lastName": "User",
  "isActive": true,
  "roles": [
    {
      "id": 1,
      "name": "USER",
      "description": "Default user role"
    }
  ]
}
```

#### 2. User Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }' | python3 -m json.tool
```

**Expected Response:**
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "tokenType": "Bearer",
  "userId": 1,
  "username": "testuser",
  "email": "test@example.com",
  "firstName": "Test",
  "lastName": "User",
  "roles": ["USER"]
}
```

#### 3. Save Token for Further Testing

```bash
# Extract and save token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }' | python3 -c "import sys, json; print(json.load(sys.stdin)['token'])")

echo "Token: $TOKEN"
```

### Project Management Testing

#### Create Project

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Test Project",
    "description": "A comprehensive test project",
    "startDate": "2025-08-13T00:00:00",
    "endDate": "2025-12-31T23:59:59"
  }' | python3 -m json.tool
```

#### Get All Projects

```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/projects | python3 -m json.tool
```

#### Update Project

```bash
curl -X PUT http://localhost:8080/api/projects/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Updated Test Project",
    "description": "Updated project description"
  }' | python3 -m json.tool
```

#### Delete Project

```bash
curl -X DELETE http://localhost:8080/api/projects/1 \
  -H "Authorization: Bearer $TOKEN"
```

### Task Management Testing

#### Create Task

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "title": "Test Task",
    "description": "A comprehensive test task",
    "priority": "HIGH",
    "status": "TODO",
    "dueDate": "2025-08-20T17:00:00",
    "estimatedHours": 8,
    "project": {"id": 1}
  }' | python3 -m json.tool
```

#### Get All Tasks

```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/tasks | python3 -m json.tool
```

#### Update Task Status

```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "status": "IN_PROGRESS",
    "actualHours": 2
  }' | python3 -m json.tool
```

#### Get Tasks by Project

```bash
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/tasks?projectId=1" | python3 -m json.tool
```

## 🗄️ Database Testing

### H2 Console Testing

1. **Access H2 Console**: `http://localhost:8080/api/h2-console`
2. **Connection Settings**:
   - JDBC URL: `jdbc:h2:mem:testdb`
   - User Name: `sa`
   - Password: _(leave empty)_

### Database Queries for Testing

```sql
-- Check all users
SELECT * FROM users;

-- Check user roles
SELECT u.username, r.name as role_name 
FROM users u 
JOIN user_roles ur ON u.id = ur.user_id 
JOIN roles r ON ur.role_id = r.id;

-- Check projects and their owners
SELECT p.name as project_name, u.username as owner 
FROM projects p 
JOIN users u ON p.owner_id = u.id;

-- Check tasks and their assignments
SELECT t.title, t.status, t.priority, 
       p.name as project_name,
       creator.username as created_by,
       assignee.username as assigned_to
FROM tasks t 
JOIN projects p ON t.project_id = p.id
JOIN users creator ON t.created_by = creator.id
LEFT JOIN users assignee ON t.assigned_to = assignee.id;

-- Check project members
SELECT p.name as project_name, u.username as member
FROM projects p
JOIN project_members pm ON p.id = pm.project_id
JOIN users u ON pm.user_id = u.id;
```

### Data Validation Tests

```bash
# Test data integrity
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/projects/1 | \
  python3 -c "
import sys, json
data = json.load(sys.stdin)
assert 'tasks' in data, 'Project should include tasks'
assert 'owner' in data, 'Project should include owner'
assert 'members' in data, 'Project should include members'
print('✅ Project data structure is valid')
"
```

## 🔒 Security Testing

### Authentication Tests

#### Test Access Without Token

```bash
# Should return 403 Forbidden
curl -w "%{http_code}" http://localhost:8080/api/projects
# Expected: 403

curl -w "%{http_code}" http://localhost:8080/api/tasks
# Expected: 403
```

#### Test With Invalid Token

```bash
# Should return 403 Forbidden
curl -H "Authorization: Bearer invalid_token" \
  -w "%{http_code}" http://localhost:8080/api/projects
# Expected: 403
```

#### Test With Expired Token

```bash
# Use an expired token (you'll need to wait for expiration or modify JWT settings)
curl -H "Authorization: Bearer $EXPIRED_TOKEN" \
  -w "%{http_code}" http://localhost:8080/api/projects
# Expected: 403
```

### Authorization Tests

#### Test User Access to Own Resources

```bash
# User should access their own projects
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/projects
# Expected: 200 with user's projects
```

#### Test Cross-User Access

```bash
# Create second user and test access
# (This requires creating another user and trying to access first user's resources)
```

### Input Validation Tests

#### Test Invalid Registration Data

```bash
# Missing required fields
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "",
    "email": "invalid-email",
    "password": "123"
  }' -w "%{http_code}"
# Expected: 400
```

#### Test SQL Injection Attempts

```bash
# Test SQL injection in username
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin; DROP TABLE users; --",
    "password": "password"
  }' -w "%{http_code}"
# Expected: 403 (should not cause database issues)
```

## ⚡ Performance Testing

### Load Testing with curl

#### Concurrent Health Checks

```bash
#!/bin/bash
# concurrent_health_test.sh

echo "Running concurrent health checks..."
start_time=$(date +%s)

for i in {1..50}; do
  curl -s http://localhost:8080/api/test/health > /dev/null &
done

wait
end_time=$(date +%s)
duration=$((end_time - start_time))

echo "✅ 50 concurrent requests completed in ${duration} seconds"
```

#### Authentication Load Test

```bash
#!/bin/bash
# auth_load_test.sh

echo "Running authentication load test..."

for i in {1..10}; do
  curl -s -X POST http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d '{
      "username": "testuser",
      "password": "password123"
    }' > /dev/null &
done

wait
echo "✅ 10 concurrent login requests completed"
```

### Apache Bench Testing (if available)

```bash
# Install Apache Bench
# macOS: brew install httpd
# Ubuntu: sudo apt-get install apache2-utils

# Test health endpoint
ab -n 1000 -c 10 http://localhost:8080/api/test/health

# Test with authentication (requires setting up auth file)
ab -n 100 -c 5 -H "Authorization: Bearer $TOKEN" \
   http://localhost:8080/api/projects
```

### Memory and Performance Monitoring

```bash
# Monitor JVM memory usage
jps -l | grep TaskGuardApplication
jstat -gc <PID> 5s

# Monitor API response times
time curl http://localhost:8080/api/test/health
```

## 🛠️ Testing Tools

### Postman Collection

Create a Postman collection with:

1. **Environment Variables**:
   - `baseUrl`: `http://localhost:8080/api`
   - `token`: `{{login_token}}`

2. **Pre-request Scripts** for login:
   ```javascript
   pm.sendRequest({
     url: pm.environment.get("baseUrl") + "/auth/login",
     method: 'POST',
     header: {
       'Content-Type': 'application/json',
     },
     body: {
       mode: 'raw',
       raw: JSON.stringify({
         username: "testuser",
         password: "password123"
       })
     }
   }, function (err, res) {
     if (res.json().token) {
       pm.environment.set("token", res.json().token);
     }
   });
   ```

### Insomnia Configuration

Import API specification from: `http://localhost:8080/api/api-docs`

### Custom Test Scripts

#### API Response Validator

```python
# test_validator.py
import requests
import json
import sys

def validate_api_response(url, expected_status=200, auth_token=None):
    headers = {'Content-Type': 'application/json'}
    if auth_token:
        headers['Authorization'] = f'Bearer {auth_token}'
    
    try:
        response = requests.get(url, headers=headers)
        
        if response.status_code != expected_status:
            print(f"❌ {url} - Expected {expected_status}, got {response.status_code}")
            return False
        
        if response.headers.get('content-type', '').startswith('application/json'):
            json.loads(response.text)  # Validate JSON
        
        print(f"✅ {url} - OK")
        return True
        
    except Exception as e:
        print(f"❌ {url} - Error: {e}")
        return False

# Usage
if __name__ == "__main__":
    base_url = "http://localhost:8080/api"
    
    # Test public endpoints
    validate_api_response(f"{base_url}/test/health")
    validate_api_response(f"{base_url}/test/info")
    
    # Test protected endpoints (should fail without token)
    validate_api_response(f"{base_url}/projects", 403)
```

## 🔄 CI/CD Testing

### GitHub Actions Workflow

```yaml
# .github/workflows/test.yml
name: Test Suite

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    
    - name: Cache Maven packages
      uses: actions/cache@v3
      with:
        path: ~/.m2
        key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
    
    - name: Run unit tests
      run: mvn test
    
    - name: Run integration tests
      run: mvn verify
    
    - name: Start application for API tests
      run: |
        mvn spring-boot:run &
        sleep 30
    
    - name: Run API tests
      run: ./test-api.sh
    
    - name: Upload test reports
      uses: actions/upload-artifact@v3
      if: always()
      with:
        name: test-reports
        path: target/surefire-reports/
```

### Maven Profiles for Testing

```xml
<!-- Add to pom.xml -->
<profiles>
  <profile>
    <id>integration-tests</id>
    <build>
      <plugins>
        <plugin>
          <groupId>org.springframework.boot</groupId>
          <artifactId>spring-boot-maven-plugin</artifactId>
          <executions>
            <execution>
              <id>start-app</id>
              <phase>pre-integration-test</phase>
              <goals>
                <goal>start</goal>
              </goals>
            </execution>
            <execution>
              <id>stop-app</id>
              <phase>post-integration-test</phase>
              <goals>
                <goal>stop</goal>
              </goals>
            </execution>
          </executions>
        </plugin>
      </plugins>
    </build>
  </profile>
</profiles>
```

## 🐛 Troubleshooting

### Common Issues

#### Application Won't Start

```bash
# Check if port 8080 is in use
lsof -i :8080

# Kill process using port
kill -9 <PID>

# Check Java version
java -version
# Should be 17+
```

#### Database Connection Issues

```bash
# H2 Console not accessible
# Check application.yml for h2.console.enabled: true

# MySQL connection failed
# Verify MySQL is running and credentials are correct
mysql -u root -p -e "SHOW DATABASES;"
```

#### Authentication Issues

```bash
# JWT token expired
# Check JWT expiration time in application.yml
# Default is 24 hours (86400000 ms)

# Invalid token format
# Ensure token is included as: "Bearer <token>"
```

#### Test Failures

```bash
# Clean and rebuild
mvn clean install

# Run specific test with debug
mvn test -Dtest=TaskGuardApplicationTests -X

# Check test database state
# H2 database is recreated for each test
```

### Debug Mode

```bash
# Run application in debug mode
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"

# Enable SQL logging
# Add to application.yml:
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

### Performance Issues

```bash
# Monitor memory usage
jstat -gc <PID> 1s

# Check for memory leaks
jmap -histo <PID>

# Profile application
# Use tools like JProfiler, VisualVM, or async-profiler
```

## 📊 Test Coverage

### Generate Coverage Report

```bash
# Add jacoco plugin to pom.xml first
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

### Coverage Targets

- **Unit Tests**: >80% line coverage
- **Integration Tests**: >70% feature coverage
- **API Tests**: 100% endpoint coverage
- **Security Tests**: All authentication paths

## 📈 Monitoring and Alerting

### Health Check Monitoring

```bash
#!/bin/bash
# health_monitor.sh

while true; do
  response=$(curl -s -w "%{http_code}" http://localhost:8080/api/test/health -o /dev/null)
  
  if [ "$response" != "200" ]; then
    echo "🚨 ALERT: API health check failed with status $response"
    # Send notification (email, Slack, etc.)
  else
    echo "✅ API is healthy"
  fi
  
  sleep 60
done
```

### Log Monitoring

```bash
# Monitor application logs
tail -f logs/spring.log | grep -E "(ERROR|WARN)"

# Monitor specific endpoints
tail -f logs/spring.log | grep -E "(/api/projects|/api/tasks)"
```

---

## 🎯 Best Practices

1. **Test Early and Often**: Run tests with every code change
2. **Automate Everything**: Use CI/CD for consistent testing
3. **Test in Production-like Environment**: Use similar configurations
4. **Monitor Performance**: Track response times and resource usage
5. **Security First**: Always test authentication and authorization
6. **Document Issues**: Keep track of test failures and resolutions
7. **Version Test Data**: Use consistent test datasets
8. **Clean Up**: Reset test data between test runs

---

**Happy Testing! 🧪**

For more information, see the main [README.md](README.md) or visit the [API Documentation](http://localhost:8080/api/swagger-ui.html).
