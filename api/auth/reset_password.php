<?php
require_once __DIR__ . '/../config.php';

// Only POST allowed
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(false, 'Method not allowed', null, 405);
}

$email = isset($_POST['email']) ? trim($_POST['email']) : '';
$newPassword = isset($_POST['new_password']) ? $_POST['new_password'] : '';

if (empty($email) || empty($newPassword)) {
    sendResponse(false, 'Missing parameters', null, 400);
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    sendResponse(false, 'Invalid email format', null, 400);
}

if (strlen($newPassword) < 8) {
    sendResponse(false, 'Password must be at least 8 characters', null, 400);
}

$conn = getConnection();

// Check if user exists
$stmt = $conn->prepare("SELECT id FROM users WHERE email = ?");
$stmt->bind_param("s", $email);
$stmt->execute();
$result = $stmt->get_result();
if ($result->num_rows === 0) {
    sendResponse(false, 'Email not found', null, 404);
}
$stmt->close();

// Update password
$hashed = password_hash($newPassword, PASSWORD_DEFAULT);
$stmt = $conn->prepare("UPDATE users SET password = ? WHERE email = ?");
$stmt->bind_param("ss", $hashed, $email);
if (!$stmt->execute()) {
    sendResponse(false, 'Failed to update password', null, 500);
}
$stmt->close();
$conn->close();

sendResponse(true, 'Password updated successfully', null, 200);

?>
