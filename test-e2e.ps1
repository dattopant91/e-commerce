# Full E2E Integration Test via API Gateway
Write-Host "Starting E2E Full-Stack E-commerce Test..." -ForegroundColor Cyan

# 1. Register a new user in MySQL
Write-Host "`n1. Testing Auth User Registration in MySQL..." -ForegroundColor Yellow
$regBody = @{
    username = "e2euser"
    password = "e2epassword"
    email = "e2e@example.com"
} | ConvertTo-Json
try {
    $regResponse = Invoke-RestMethod -Uri "http://localhost:8060/api/auth/register" -Method Post -ContentType "application/json" -Body $regBody
    Write-Host "Success! Hashed password: $($regResponse.password)" -ForegroundColor Green
} catch {
    Write-Host "Registration failed: $_" -ForegroundColor Red
}

# 2. Log in to verify security authentication
Write-Host "`n2. Testing Auth Login and JWT Token Generation..." -ForegroundColor Yellow
$loginBody = @{
    username = "e2euser"
    password = "e2epassword"
} | ConvertTo-Json
try {
    $loginResponse = Invoke-RestMethod -Uri "http://localhost:8060/api/auth/login" -Method Post -ContentType "application/json" -Body $loginBody
    $token = $loginResponse.token
    Write-Host "Success! Token: $token" -ForegroundColor Green
} catch {
    Write-Host "Login failed: $_" -ForegroundColor Red
}

# 3. Process payment via simulated Payment service
Write-Host "`n3. Testing Payment Service Callback Processing..." -ForegroundColor Yellow
$paymentBody = @{
    orderId = 9876
    amount = 419.99
} | ConvertTo-Json
try {
    $paymentResponse = Invoke-RestMethod -Uri "http://localhost:8060/api/payments/process" -Method Post -ContentType "application/json" -Body $paymentBody
    Write-Host "Success! Transaction ID: $($paymentResponse.transactionId), Status: $($paymentResponse.status)" -ForegroundColor Green
} catch {
    Write-Host "Payment failed: $_" -ForegroundColor Red
}

# 4. Save order record in Order Service MySQL database
Write-Host "`n4. Saving Order Record in Order database..." -ForegroundColor Yellow
$orderBody = @{
    username = "e2euser"
    totalAmount = 419.99
    status = "PAID"
} | ConvertTo-Json
try {
    $orderResponse = Invoke-RestMethod -Uri "http://localhost:8060/api/orders" -Method Post -ContentType "application/json" -Body $orderBody
    Write-Host "Success! Order ID: $($orderResponse.id), Order Date: $($orderResponse.orderDate)" -ForegroundColor Green
} catch {
    Write-Host "Order placement failed: $_" -ForegroundColor Red
}

# 5. Get user orders to verify relational database reads
Write-Host "`n5. Fetching User Orders from MySQL..." -ForegroundColor Yellow
try {
    $orders = Invoke-RestMethod -Uri "http://localhost:8060/api/orders/user/e2euser" -Method Get
    Write-Host "Success! Total orders fetched: $($orders.Count)" -ForegroundColor Green
    $orders | Format-Table -Property id, username, totalAmount, status, orderDate
} catch {
    Write-Host "Fetch orders failed: $_" -ForegroundColor Red
}
