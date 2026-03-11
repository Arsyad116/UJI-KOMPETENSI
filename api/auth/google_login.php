<?php
/**
 * Google Login API
 * Handles login/registration via Google Sign-In
 */
require_once '../config.php';

// Only POST allowed
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get POST data
$idToken = isset($_POST['id_token']) ? trim($_POST['id_token']) : '';
$email = isset($_POST['email']) ? trim($_POST['email']) : '';
$name = isset($_POST['name']) ? trim($_POST['name']) : '';
$photoUrl = isset($_POST['photo_url']) ? trim($_POST['photo_url']) : null;

// Validate required fields
if (empty($idToken) || empty($email)) {
    sendResponse(false, 'ID token and email are required', null, 400);
}

// In production, you should verify the ID token with Google's API
// For now, we trust the token from the Android app
// To verify: https://oauth2.googleapis.com/tokeninfo?id_token=XYZ123

// If name is empty, use email prefix
if (empty($name)) {
    $name = explode('@', $email)[0];
}

// Connect to database
$conn = getConnection();

// Check if user exists
$stmt = $conn->prepare("SELECT id, name, email, phone, address, avatar_url, created_at FROM users WHERE email = ?");
$stmt->bind_param("s", $email);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows > 0) {
    // User exists - login
    $user = $result->fetch_assoc();
    
    // Update avatar if provided and different
    if ($photoUrl && $photoUrl !== $user['avatar_url']) {
        $updateStmt = $conn->prepare("UPDATE users SET avatar_url = ? WHERE id = ?");
        $updateStmt->bind_param("si", $photoUrl, $user['id']);
        $updateStmt->execute();
        $updateStmt->close();
        $user['avatar_url'] = $photoUrl;
    }
    
    // Generate token
    $token = generateToken($user['id']);
    
    sendResponse(true, 'Login successful', [
        'token' => $token,
        'user' => $user
    ]);
} else {
    // User doesn't exist - register new user
    // Generate a random password (user won't need it for Google login)
    $randomPassword = bin2hex(random_bytes(16));
    $hashedPassword = password_hash($randomPassword, PASSWORD_DEFAULT);
    
    $stmt = $conn->prepare("INSERT INTO users (name, email, password, avatar_url, created_at) VALUES (?, ?, ?, ?, NOW())");
    $stmt->bind_param("ssss", $name, $email, $hashedPassword, $photoUrl);
    
    if ($stmt->execute()) {
        $userId = $conn->insert_id;
        
        // Get the newly created user
        $userStmt = $conn->prepare("SELECT id, name, email, phone, address, avatar_url, created_at FROM users WHERE id = ?");
        $userStmt->bind_param("i", $userId);
        $userStmt->execute();
        $userResult = $userStmt->get_result();
        $user = $userResult->fetch_assoc();
        $userStmt->close();
        
        // Generate token
        $token = generateToken($userId);
        
        sendResponse(true, 'Account created and logged in', [
            'token' => $token,
            'user' => $user
        ]);
    } else {
        sendResponse(false, 'Failed to create account', null, 500);
    }
}

$stmt->close();
$conn->close();
?>
