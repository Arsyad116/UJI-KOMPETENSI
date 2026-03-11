<?php
require_once '../config.php';

// Only GET allowed
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get user from token
$userId = getUserFromToken();

// Connect to database
$conn = getConnection();

// Get user data
$stmt = $conn->prepare("SELECT id, name, email, phone, address, avatar_url, created_at FROM users WHERE id = ?");
$stmt->bind_param("i", $userId);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    sendResponse(false, 'User not found', null, 404);
}

$user = $result->fetch_assoc();

sendResponse(true, 'Profile retrieved successfully', $user);

$stmt->close();
$conn->close();
?>
