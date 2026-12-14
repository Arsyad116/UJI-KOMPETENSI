<?php
/**
 * Google Login API
 * Handles login/registration via Google Sign-In
 */
require_once '../config.php';

// Create log file for debugging
$logFile = __DIR__ . '/../../storage/logs/google_login.log';
$logDir = dirname($logFile);

if (!is_dir($logDir)) {
    mkdir($logDir, 0777, true);
}

if (!file_exists($logFile)) {
    file_put_contents($logFile, '');
}

function logDebug($message) {
    global $logFile;
    $timestamp = date('Y-m-d H:i:s');
    file_put_contents($logFile, "[$timestamp] $message\n", FILE_APPEND);
}

logDebug("Google login request received - Method: {$_SERVER['REQUEST_METHOD']}");

// Only POST allowed
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    logDebug("Invalid method: {$_SERVER['REQUEST_METHOD']}");
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get POST data
$idToken = isset($_POST['id_token']) ? trim($_POST['id_token']) : '';
$email = isset($_POST['email']) ? trim($_POST['email']) : '';
$name = isset($_POST['name']) ? trim($_POST['name']) : '';
$photoUrl = isset($_POST['photo_url']) ? trim($_POST['photo_url']) : null;

logDebug("POST data - Email: $email, Name: $name, Token present: " . (!empty($idToken) ? 'yes' : 'no'));

// Validate required fields
if (empty($idToken) || empty($email)) {
    logDebug("Validation failed - ID token: " . (!empty($idToken) ? 'present' : 'missing') . ", Email: " . (!empty($email) ? 'present' : 'missing'));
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

// Check if connection failed
if (!$conn) {
    logDebug("Database connection failed");
    sendResponse(false, 'Database connection error', null, 500);
}

logDebug("Database connected successfully");

// Check if user exists
$stmt = $conn->prepare("SELECT id, name, email, phone, address, avatar_url, created_at FROM users WHERE email = ?");
if (!$stmt) {
    logDebug("Prepare statement failed: " . $conn->error);
    sendResponse(false, 'Database error', null, 500);
}

$stmt->bind_param("s", $email);
$stmt->execute();
$result = $stmt->get_result();

logDebug("User query executed - Rows found: " . $result->num_rows);

if ($result->num_rows > 0) {
    // User exists - login
    logDebug("User found, proceeding with login");
    $user = $result->fetch_assoc();
    
    // Update avatar if provided and different
    if ($photoUrl && $photoUrl !== $user['avatar_url']) {
        $updateStmt = $conn->prepare("UPDATE users SET avatar_url = ? WHERE id = ?");
        if (!$updateStmt) {
            logDebug("Avatar update prepare failed: " . $conn->error);
        } else {
            $updateStmt->bind_param("si", $photoUrl, $user['id']);
            if ($updateStmt->execute()) {
                logDebug("Avatar updated for user: " . $user['id']);
            } else {
                logDebug("Avatar update execute failed: " . $updateStmt->error);
            }
            $updateStmt->close();
        }
        $user['avatar_url'] = $photoUrl;
    }
    
    // Generate token
    $token = generateToken($user['id']);
    
    if (!$token) {
        logDebug("Token generation failed for user: " . $user['id']);
        sendResponse(false, 'Token generation failed', null, 500);
    }
    
    logDebug("Login successful for user: " . $user['id']);
    sendResponse(true, 'Login successful', [
        'token' => $token,
        'user' => $user
    ]);
} else {
    // User doesn't exist - register new user
    logDebug("User not found, creating new account");
    
    // Generate a random password (user won't need it for Google login)
    $randomPassword = bin2hex(random_bytes(16));
    $hashedPassword = password_hash($randomPassword, PASSWORD_DEFAULT);
    
    $stmt = $conn->prepare("INSERT INTO users (name, email, password, avatar_url, created_at) VALUES (?, ?, ?, ?, NOW())");
    if (!$stmt) {
        logDebug("Insert prepare failed: " . $conn->error);
        sendResponse(false, 'Database error', null, 500);
    }
    
    $stmt->bind_param("ssss", $name, $email, $hashedPassword, $photoUrl);
    
    if ($stmt->execute()) {
        $userId = $conn->insert_id;
        logDebug("New user created with ID: $userId");
        
        // Get the newly created user
        $userStmt = $conn->prepare("SELECT id, name, email, phone, address, avatar_url, created_at FROM users WHERE id = ?");
        if (!$userStmt) {
            logDebug("User fetch prepare failed: " . $conn->error);
            sendResponse(false, 'Database error', null, 500);
        }
        
        $userStmt->bind_param("i", $userId);
        $userStmt->execute();
        $userResult = $userStmt->get_result();
        $user = $userResult->fetch_assoc();
        $userStmt->close();
        
        // Generate token
        $token = generateToken($userId);
        
        if (!$token) {
            logDebug("Token generation failed for new user: $userId");
            sendResponse(false, 'Token generation failed', null, 500);
        }
        
        logDebug("New account created and logged in - User ID: $userId");
        sendResponse(true, 'Account created and logged in', [
            'token' => $token,
            'user' => $user
        ]);
    } else {
        logDebug("Failed to create account: " . $stmt->error);
        sendResponse(false, 'Failed to create account', null, 500);
    }
}

$stmt->close();
$conn->close();
?>
