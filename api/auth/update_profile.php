<?php
require_once '../config.php';

// Only POST allowed
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get user from token
$userId = getUserFromToken();

// Get POST data
$name = isset($_POST['name']) ? trim($_POST['name']) : '';
$phone = isset($_POST['phone']) ? trim($_POST['phone']) : '';
$address = isset($_POST['address']) ? trim($_POST['address']) : '';

// Validate input
if (empty($name)) {
    sendResponse(false, 'Name is required', null, 400);
}

// Connect to database
$conn = getConnection();

// Update user
$stmt = $conn->prepare("UPDATE users SET name = ?, phone = ?, address = ? WHERE id = ?");
$stmt->bind_param("sssi", $name, $phone, $address, $userId);

if (!$stmt->execute()) {
    sendResponse(false, 'Update failed: ' . $stmt->error, null, 500);
}

sendResponse(true, 'Profile updated successfully');

$stmt->close();
$conn->close();
?>
