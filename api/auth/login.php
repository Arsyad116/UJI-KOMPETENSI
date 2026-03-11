<?php
require_once '../config.php';

// Only POST allowed
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get POST data
$email = isset($_POST['email']) ? trim($_POST['email']) : '';
$password = isset($_POST['password']) ? $_POST['password'] : '';

// Validate input
if (empty($email) || empty($password)) {
    sendResponse(false, 'Email and password are required', null, 400);
}

// Connect to database
$conn = getConnection();

// Find user by email
$stmt = $conn->prepare("SELECT id, name, email, password, phone, address, avatar_url, created_at FROM users WHERE email = ?");
$stmt->bind_param("s", $email);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    sendResponse(false, 'Invalid email or password', null, 401);
}

$user = $result->fetch_assoc();

// Verify password
if (!password_verify($password, $user['password'])) {
    sendResponse(false, 'Invalid email or password', null, 401);
}

// Generate token
$token = generateToken($user['id']);

// Remove password from user data
unset($user['password']);

// Send response
sendResponse(true, 'Login successful', [
    'token' => $token,
    'user' => $user
]);

$stmt->close();
$conn->close();
?>
