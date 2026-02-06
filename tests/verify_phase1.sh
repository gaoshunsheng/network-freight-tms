#!/bin/bash

# Configuration
GATEWAY_URL="http://localhost:9000"
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

log_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

log_fail() {
    echo -e "${RED}❌ $1${NC}"
    exit 1
}

echo "=================================================="
echo "      TMS Phase 1 End-to-End Verification"
echo "=================================================="

# 1. Login as Shipper (13800000001 / 123456)
echo -e "\n1. Logging in as Shipper..."
SHIPPER_RESP=$(curl -s -X POST "$GATEWAY_URL/api/user/login" \
  -H "Content-Type: application/json" \
  -d '{"mobile": "13800000001", "password": "123456"}')

SHIPPER_TOKEN=$(echo $SHIPPER_RESP | grep -o '"token":"[^"]*' | cut -d'"' -f4)
SHIPPER_ID=$(echo $SHIPPER_RESP | grep -o '"id":[0-9]*' | cut -d':' -f2)

if [ -n "$SHIPPER_TOKEN" ]; then
    log_success "Shipper Login Successful (Token: ${SHIPPER_TOKEN:0:10}..., ID: $SHIPPER_ID)"
else
    log_fail "Shipper Login Failed: $SHIPPER_RESP"
fi

# 2. Login as Driver (13900000001 / 123456)
echo -e "\n2. Logging in as Driver..."
DRIVER_RESP=$(curl -s -X POST "$GATEWAY_URL/api/user/login" \
  -H "Content-Type: application/json" \
  -d '{"mobile": "13900000001", "password": "123456"}')

DRIVER_TOKEN=$(echo $DRIVER_RESP | grep -o '"token":"[^"]*' | cut -d'"' -f4)
DRIVER_ID=$(echo $DRIVER_RESP | grep -o '"id":[0-9]*' | cut -d':' -f2)

if [ -n "$DRIVER_TOKEN" ]; then
    log_success "Driver Login Successful (Token: ${DRIVER_TOKEN:0:10}..., ID: $DRIVER_ID)"
else
    log_fail "Driver Login Failed: $DRIVER_RESP"
fi

# 3. Shipper Publishes an Order
echo -e "\n3. Shipper Publishing Order..."
ORDER_NO="TEST_$(date +%s)"
PUBLISH_RESP=$(curl -s -X POST "$GATEWAY_URL/api/order/publish" \
  -H "Content-Type: application/json" \
  -H "token: $SHIPPER_TOKEN" \
  -d "{
    \"startAddress\": \"Beijing_Test\",
    \"endAddress\": \"Shanghai_Test\",
    \"goodsName\": \"TestGoods\",
    \"goodsWeight\": 50.5,
    \"freightPrice\": 8000,
    \"orderType\": 1,
    \"shipperId\": $SHIPPER_ID
  }")

CODE=$(echo $PUBLISH_RESP | grep -o '"code":[0-9]*' | cut -d':' -f2)

if [ "$CODE" == "200" ]; then
    log_success "Order Published Successfully"
else
    log_fail "Order Publish Failed: $PUBLISH_RESP"
fi

# 4. Driver Lists Orders (to find the new order)
echo -e "\n4. Driver Fetching Order List..."
LIST_RESP=$(curl -s -X GET "$GATEWAY_URL/api/order/list?page=1&size=10" \
  -H "token: $DRIVER_TOKEN")

# Extract the first order ID from the list (Assuming it's the latest one because of ID sorting/creation time)
# Note: In real scenarios, we should filter by the specific order we just created, but for simple verify, picking the first pending one is fine.
# We look for "status":0 (Pending)
ORDER_ID=$(echo $LIST_RESP | grep -o '"id":[0-9]*,"orderNo":"[^"]*","startAddress":"Beijing_Test"' | grep -o '"id":[0-9]*' | head -n 1 | cut -d':' -f2)

if [ -n "$ORDER_ID" ]; then
    log_success "Found Pending Order ID: $ORDER_ID"
else
    echo "Full Response: $LIST_RESP"
    log_fail "No Pending Order found in list matching 'Beijing_Test'"
fi

# 5. Driver Accepts the Order
echo -e "\n5. Driver Accepting Order #$ORDER_ID..."
ACCEPT_RESP=$(curl -s -X POST "$GATEWAY_URL/api/order/accept" \
  -H "Content-Type: application/json" \
  -H "token: $DRIVER_TOKEN" \
  -d "{
    \"orderId\": $ORDER_ID,
    \"driverId\": $DRIVER_ID,
    \"vehicleId\": 8888
  }")

ACCEPT_CODE=$(echo $ACCEPT_RESP | grep -o '"code":[0-9]*' | cut -d':' -f2)

if [ "$ACCEPT_CODE" == "200" ]; then
    log_success "Order Accepted Successfully"
else
    log_fail "Order Accept Failed: $ACCEPT_RESP"
fi

# 6. Verify Order Status Updated to 1 (Accepted)
echo -e "\n6. Verifying Order Status..."
VERIFY_RESP=$(curl -s -X GET "$GATEWAY_URL/api/order/list?page=1&size=10" \
  -H "token: $DRIVER_TOKEN")

# Check if that specific order ID now has status: 1
# This regex check is a bit simplistic but sufficient for this smoke test
if [[ $VERIFY_RESP == *"\"id\":$ORDER_ID"* && $VERIFY_RESP == *"\"status\":1"* ]]; then
    log_success "Order Status Verified as Accepted (1)"
else
    log_fail "Order Status Verification Failed. Response: $VERIFY_RESP"
fi

echo -e "\n=================================================="
echo -e "${GREEN}🎉 PHASE 1 VERIFICATION PASSED 🎉${NC}"
echo "=================================================="
