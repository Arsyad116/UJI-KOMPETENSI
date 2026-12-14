<?php
require_once '../config.php';

// Only POST allowed
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get user from token
$userId = getUserFromToken();

// Get POST data
$shippingName = isset($_POST['shipping_name']) ? trim($_POST['shipping_name']) : '';
$shippingAddress = isset($_POST['shipping_address']) ? trim($_POST['shipping_address']) : '';
$shippingCity = isset($_POST['shipping_city']) ? trim($_POST['shipping_city']) : '';
$shippingZip = isset($_POST['shipping_zip']) ? trim($_POST['shipping_zip']) : '';
$paymentMethod = isset($_POST['payment_method']) ? trim($_POST['payment_method']) : 'card';

// Validate input
if (empty($shippingName)) {
    sendResponse(false, 'Shipping name is required', null, 400);
}

if (empty($shippingAddress)) {
    sendResponse(false, 'Shipping address is required', null, 400);
}

// Connect to database
$conn = getConnection();

// Get cart items
$stmt = $conn->prepare("
    SELECT c.product_id, c.quantity, c.unit, p.name, p.image_url, p.price, p.bulk_discount_percent
    FROM cart c 
    JOIN products p ON c.product_id = p.id 
    WHERE c.user_id = ?
");
$stmt->bind_param("i", $userId);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    sendResponse(false, 'Cart is empty', null, 400);
}

$cartItems = [];
$subtotal = 0;

while ($row = $result->fetch_assoc()) {
    $cartItems[] = $row;
    $unit = strtolower($row['unit'] ?? 'pcs');
    $totalPieces = (int)$row['quantity'] * ($unit === 'dozen' ? 12 : 1);
    $discountPercent = $totalPieces >= 12 ? (float)($row['bulk_discount_percent'] ?? 10) : 0;
    $itemBeforeDiscount = (float)$row['price'] * $totalPieces;
    $subtotal += $itemBeforeDiscount - ($itemBeforeDiscount * $discountPercent / 100);
}
$stmt->close();

// Calculate totals
$shipping = 15.00;
$tax = $subtotal * 0.08;
$total = $subtotal + $shipping + $tax;

// Generate order number
$orderNumber = '#SK-' . strtoupper(substr(md5(uniqid()), 0, 6));

// Create order
$stmt = $conn->prepare("
    INSERT INTO orders (order_number, user_id, subtotal, shipping, tax, total, shipping_name, shipping_address, shipping_city, shipping_zip, payment_method, status) 
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'processing')
");
$stmt->bind_param("siddddsssss", 
    $orderNumber, $userId, $subtotal, $shipping, $tax, $total, 
    $shippingName, $shippingAddress, $shippingCity, $shippingZip, $paymentMethod
);

if (!$stmt->execute()) {
    sendResponse(false, 'Failed to create order', null, 500);
}

$orderId = $stmt->insert_id;
$stmt->close();

// Add order items
$stmt = $conn->prepare("
    INSERT INTO order_items (order_id, product_id, product_name, product_image, price, quantity, unit)
    VALUES (?, ?, ?, ?, ?, ?, ?)
");

foreach ($cartItems as $item) {
    $unit = strtolower($item['unit'] ?? 'pcs');
    $cartQuantity = max(1, (int)$item['quantity']);
    $totalPieces = $cartQuantity * ($unit === 'dozen' ? 12 : 1);
    $discountPercent = $totalPieces >= 12 ? (float)($item['bulk_discount_percent'] ?? 10) : 0;
    $itemBeforeDiscount = (float)$item['price'] * $totalPieces;
    $itemTotal = $itemBeforeDiscount - ($itemBeforeDiscount * $discountPercent / 100);
    $itemUnitPrice = $itemTotal / $cartQuantity;
    $stmt->bind_param("iissdis",
        $orderId, $item['product_id'], $item['name'], $item['image_url'], 
        $itemUnitPrice, $cartQuantity, $unit
    );
    $stmt->execute();
}
$stmt->close();

// Clear cart
$stmt = $conn->prepare("DELETE FROM cart WHERE user_id = ?");
$stmt->bind_param("i", $userId);
$stmt->execute();
$stmt->close();

sendResponse(true, 'Order created successfully', [
    'order_id' => (string)$orderId,
    'order_number' => $orderNumber
], 201);

$conn->close();
?>
