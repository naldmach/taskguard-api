#!/bin/bash

# TaskGuard API Testing Script
# This script provides comprehensive testing for the TaskGuard API

set -e

echo "🧪 TaskGuard API Testing Suite"
echo "=============================="

BASE_URL="http://localhost:8080/api"
TEMP_FILE=$(mktemp)

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print test results
print_result() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✅ $2${NC}"
    else
        echo -e "${RED}❌ $2${NC}"
    fi
}

# Function to make API calls and check response
test_endpoint() {
    local method=$1
    local endpoint=$2
    local data=$3
    local expected_status=$4
    local auth_header=$5
    local description=$6
    
    echo -e "\n${YELLOW}Testing: $description${NC}"
    
    if [ -n "$auth_header" ]; then
        response=$(curl -s -w "%{http_code}" -X "$method" "$BASE_URL$endpoint" \
            -H "Content-Type: application/json" \
            -H "Authorization: Bearer $auth_header" \
            -d "$data" -o "$TEMP_FILE")
    else
        response=$(curl -s -w "%{http_code}" -X "$method" "$BASE_URL$endpoint" \
            -H "Content-Type: application/json" \
            -d "$data" -o "$TEMP_FILE")
    fi
    
    status_code="${response: -3}"
    
    if [ "$status_code" = "$expected_status" ]; then
        print_result 0 "$description"
        if [ "$status_code" = "200" ] || [ "$status_code" = "201" ]; then
            echo "Response:"
            cat "$TEMP_FILE" | python3 -m json.tool 2>/dev/null || cat "$TEMP_FILE"
        fi
    else
        print_result 1 "$description (Expected: $expected_status, Got: $status_code)"
        echo "Response:"
        cat "$TEMP_FILE"
    fi
}

echo -e "\n🔍 1. Health Check Tests"
test_endpoint "GET" "/test/health" "" "200" "" "Health endpoint"
test_endpoint "GET" "/test/info" "" "200" "" "Info endpoint"

echo -e "\n🔐 2. Authentication Tests"
test_endpoint "POST" "/auth/register" '{
    "username": "testuser2",
    "email": "test2@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User2"
}' "200" "" "User registration"

# Login and capture token
echo -e "\n${YELLOW}Testing: User login${NC}"
login_response=$(curl -s -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d '{
        "username": "testuser2",
        "password": "password123"
    }')

if echo "$login_response" | python3 -c "import sys, json; json.load(sys.stdin)" 2>/dev/null; then
    TOKEN=$(echo "$login_response" | python3 -c "import sys, json; print(json.load(sys.stdin)['token'])")
    print_result 0 "User login"
    echo "Token obtained: ${TOKEN:0:50}..."
else
    print_result 1 "User login"
    echo "Login response: $login_response"
    exit 1
fi

echo -e "\n📝 3. Project CRUD Tests"
test_endpoint "POST" "/projects" '{
    "name": "Test Project API",
    "description": "A project created via API testing",
    "startDate": "2025-08-13T00:00:00",
    "endDate": "2025-12-31T23:59:59"
}' "200" "$TOKEN" "Create project"

test_endpoint "GET" "/projects" "" "200" "$TOKEN" "Get all projects"

echo -e "\n📋 4. Task CRUD Tests"
test_endpoint "POST" "/tasks" '{
    "title": "API Test Task",
    "description": "A task created via API testing",
    "priority": "HIGH",
    "dueDate": "2025-08-20T17:00:00",
    "estimatedHours": 5,
    "project": {"id": 1}
}' "200" "$TOKEN" "Create task"

test_endpoint "GET" "/tasks" "" "200" "$TOKEN" "Get all tasks"

echo -e "\n🔒 5. Security Tests"
test_endpoint "GET" "/projects" "" "403" "" "Access projects without token (should fail)"
test_endpoint "GET" "/tasks" "" "403" "" "Access tasks without token (should fail)"

echo -e "\n📊 6. API Documentation Test"
echo -e "\n${YELLOW}Testing: Swagger UI availability${NC}"
swagger_response=$(curl -s -w "%{http_code}" "$BASE_URL/swagger-ui.html" -o /dev/null)
if [ "$swagger_response" = "200" ]; then
    print_result 0 "Swagger UI available at $BASE_URL/swagger-ui.html"
else
    print_result 1 "Swagger UI not accessible"
fi

echo -e "\n🗄️ 7. Database Console Test"
echo -e "\n${YELLOW}Testing: H2 Console availability${NC}"
h2_response=$(curl -s -w "%{http_code}" "$BASE_URL/h2-console" -o /dev/null)
if [ "$h2_response" = "200" ]; then
    print_result 0 "H2 Console available at $BASE_URL/h2-console"
    echo "  JDBC URL: jdbc:h2:mem:testdb"
    echo "  Username: sa"
    echo "  Password: (empty)"
else
    print_result 1 "H2 Console not accessible"
fi

# Cleanup
rm -f "$TEMP_FILE"

echo -e "\n🎉 Testing Complete!"
echo "=============================="
echo "For more detailed testing:"
echo "• Visit Swagger UI: $BASE_URL/swagger-ui.html"
echo "• Access H2 Console: $BASE_URL/h2-console"
echo "• Run unit tests: mvn test"
echo "• Run integration tests: mvn verify"
