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

// Remove from favorites
$stmt = $conn->prepare("DELETE FROM favorites WHERE user_id = ? AND product_id = ?");
$stmt->bind_param("ii", $userId, $productId);
$stmt->execute();

if ($stmt->affected_rows === 0) {
    sendResponse(false, 'Product not found in favorites', null, 404);
}

sendResponse(true, 'Removed from favorites successfully');

$stmt->close();
$conn->close();
?>
