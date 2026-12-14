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
if (!in_array($unit, ['pcs', 'dozen'], true)) {
    sendResponse(false, 'Invalid purchase unit', null, 400);
}

// Connect to database
$conn = getConnection();

if ($quantity <= 0) {
    // Remove item if quantity is 0 or less
    $stmt = $conn->prepare("DELETE FROM cart WHERE user_id = ? AND product_id = ? AND unit = ?");
    $stmt->bind_param("iis", $userId, $productId, $unit);
    $stmt->execute();
    
    sendResponse(true, 'Item removed from cart');
} else {
    // Update quantity
    $stmt = $conn->prepare("UPDATE cart SET quantity = ? WHERE user_id = ? AND product_id = ? AND unit = ?");
    $stmt->bind_param("iiis", $quantity, $userId, $productId, $unit);
    $stmt->execute();
    
    if ($stmt->affected_rows === 0) {
        sendResponse(false, 'Item not found in cart', null, 404);
    }
    
    sendResponse(true, 'Cart updated successfully');
}

$stmt->close();
$conn->close();
?>
