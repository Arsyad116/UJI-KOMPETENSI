<?php
require_once '../config.php';

// Only POST allowed
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get POST data
$name = isset($_POST['name']) ? trim($_POST['name']) : '';
$email = isset($_POST['email']) ? trim($_POST['email']) : '';
$password = isset($_POST['password']) ? $_POST['password'] : '';
$captchaToken = isset($_POST['captcha_token']) ? trim($_POST['captcha_token']) : '';

// Validate input
if (empty($name)) {
    sendResponse(false, 'Username is required', null, 400);
}

if (!preg_match('/\A(?=[A-Za-z0-9._-]*[_.-])[A-Z][A-Za-z0-9._-]*\z/', $name)) {
    sendResponse(
        false,
        'Username must start with an uppercase A-Z letter, contain at least one of _, . or -, and use only ASCII letters, numbers, _, . or - without spaces.',
        null,
        400
    );
}

if (empty($email)) {
    sendResponse(false, 'Email is required', null, 400);
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    sendResponse(false, 'Invalid email format', null, 400);
}

if (empty($password)) {
    sendResponse(false, 'Password is required', null, 400);
}

if (
    strlen($password) < 6 ||
    !preg_match('/\A[A-Z]/', $password) ||
    !preg_match('/[0-9]{2,}\z/', $password) ||
    !preg_match('/[!._-]/', $password) ||
    !preg_match('/\A[A-Za-z0-9!._-]+\z/', $password)
) {
    sendResponse(
        false,
        'Password must be at least 6 characters, start with an uppercase A-Z letter, end with at least 2 digits, contain at least one of !, ., - or _, and use no other characters.',
        null,
        400
    );
}

// Connect to database
$conn = getConnection();

// Check if email already exists
$stmt = $conn->prepare("SELECT id FROM users WHERE email = ?");
$stmt->bind_param("s", $email);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows > 0) {
    sendResponse(false, 'Email already registered', null, 409);
}
$stmt->close();

$captcha = verifyRecaptchaEnterpriseToken($captchaToken, 'signup');
if (!$captcha['valid']) {
    sendResponse(false, $captcha['message'], null, $captcha['http_code']);
}

// Hash password
$hashedPassword = password_hash($password, PASSWORD_DEFAULT);

// Insert new user
$stmt = $conn->prepare("INSERT INTO users (name, email, password) VALUES (?, ?, ?)");
$stmt->bind_param("sss", $name, $email, $hashedPassword);

if (!$stmt->execute()) {
    sendResponse(false, 'Registration failed: ' . $stmt->error, null, 500);
}

$userId = $stmt->insert_id;
$stmt->close();

// Get user data
$stmt = $conn->prepare("SELECT id, name, email, phone, address, avatar_url, created_at FROM users WHERE id = ?");
$stmt->bind_param("i", $userId);
$stmt->execute();
$result = $stmt->get_result();
$user = $result->fetch_assoc();
$stmt->close();

// Generate token
$token = generateToken($userId);

// Send response
sendResponse(true, 'Registration successful', [
    'token' => $token,
    'user' => $user
], 201);

$conn->close();
?>
