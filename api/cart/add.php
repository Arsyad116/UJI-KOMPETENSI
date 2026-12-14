<?php
require_once '../config.php';

// Only POST allowed
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get user from token
$userId = getUserFromToken();

// Get POST data
$productId = isset($_POST['product_id']) ? (int)$_POST['product_id'] : 0;
$quantity = isset($_POST['quantity']) ? (int)$_POST['quantity'] : 1;
$unit = isset($_POST['unit']) ? strtolower(trim($_POST['unit'])) : 'pcs';

if ($productId <= 0) {
    sendResponse(false, 'Product ID is required', null, 400);
}

if ($quantity <= 0) {
    $quantity = 1;
}
if (!in_array($unit, ['pcs', 'dozen'], true)) {
    sendResponse(false, 'Invalid purchase unit', null, 400);
}

// Connect to database
$conn = getConnection();

// Check if product exists
$stmt = $conn->prepare("SELECT id, stock FROM products WHERE id = ?");
$stmt->bind_param("i", $productId);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    sendResponse(false, 'Product not found', null, 404);
}

$product = $result->fetch_assoc();
$stmt->close();

// Check if item already in cart
$stmt = $conn->prepare("SELECT id, quantity FROM cart WHERE user_id = ? AND product_id = ? AND unit = ?");
$stmt->bind_param("iis", $userId, $productId, $unit);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows > 0) {
    // Update quantity
    $cartItem = $result->fetch_assoc();
    $newQuantity = $cartItem['quantity'] + $quantity;
    
    $stmt->close();
    $stmt = $conn->prepare("UPDATE cart SET quantity = ? WHERE id = ?");
    $stmt->bind_param("ii", $newQuantity, $cartItem['id']);
    $stmt->execute();
    
    sendResponse(true, 'Cart updated successfully');
} else {
    // Add new item
    $stmt->close();
    $stmt = $conn->prepare("INSERT INTO cart (user_id, product_id, quantity, unit) VALUES (?, ?, ?, ?)");
    $stmt->bind_param("iiis", $userId, $productId, $quantity, $unit);
    
    if (!$stmt->execute()) {
        sendResponse(false, 'Failed to add to cart', null, 500);
    }
    
    sendResponse(true, 'Added to cart successfully');
}

$stmt->close();
$conn->close();
?>
