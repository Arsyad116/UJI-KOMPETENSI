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

if ($productId <= 0) {
    sendResponse(false, 'Product ID is required', null, 400);
}

// Connect to database
$conn = getConnection();

// Check if product exists
$stmt = $conn->prepare("SELECT id FROM products WHERE id = ?");
$stmt->bind_param("i", $productId);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    sendResponse(false, 'Product not found', null, 404);
}
$stmt->close();

// Check if already in favorites
$stmt = $conn->prepare("SELECT id FROM favorites WHERE user_id = ? AND product_id = ?");
$stmt->bind_param("ii", $userId, $productId);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows > 0) {
    sendResponse(false, 'Product already in favorites', null, 409);
}
$stmt->close();

// Add to favorites
$stmt = $conn->prepare("INSERT INTO favorites (user_id, product_id) VALUES (?, ?)");
$stmt->bind_param("ii", $userId, $productId);

if (!$stmt->execute()) {
    sendResponse(false, 'Failed to add to favorites', null, 500);
}

sendResponse(true, 'Added to favorites successfully');

$stmt->close();
$conn->close();
?>
