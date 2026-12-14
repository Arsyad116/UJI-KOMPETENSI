<?php
require_once '../config.php';

$input = json_decode(file_get_contents('php://input'), true);
$to = isset($input['to']) ? trim($input['to']) : null;
$code = isset($input['code']) ? trim($input['code']) : null;

if (!$to || !$code) {
    echo json_encode(['success' => false, 'message' => 'Missing parameters']);
    exit;
}

$storeFile = __DIR__ . '/../tmp_otps.json';
if (!file_exists($storeFile)) {
    echo json_encode(['success' => false, 'message' => 'No OTP found']);
    exit;
}

$data = json_decode(file_get_contents($storeFile), true) ?: [];
if (!isset($data[$to])) {
    echo json_encode(['success' => false, 'message' => 'OTP not found']);
    exit;
}

$entry = $data[$to];
if (time() > $entry['expires_at']) {
    unset($data[$to]);
    file_put_contents($storeFile, json_encode($data));
    echo json_encode(['success' => false, 'message' => 'OTP expired']);
    exit;
}

if ($entry['code'] !== $code) {
    $entry['attempts'] = ($entry['attempts'] ?? 0) + 1;
    if ($entry['attempts'] >= 5) {
        unset($data[$to]);
        file_put_contents($storeFile, json_encode($data), LOCK_EX);
    } else {
        $data[$to] = $entry;
        file_put_contents($storeFile, json_encode($data), LOCK_EX);
    }
    sendResponse(false, 'Invalid OTP', null, 400);
}

// OTP valid: remove it and respond success. In real flow: create/login user and return token.
unset($data[$to]);
file_put_contents($storeFile, json_encode($data), LOCK_EX);

if (($entry['flow'] ?? '') === 'login') {
    $conn = getConnection();
    $stmt = $conn->prepare('SELECT id, name, email, phone, address, avatar_url, created_at FROM users WHERE email = ?');
    $stmt->bind_param('s', $to);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    $conn->close();

    if (!$user) {
        sendResponse(false, 'Account not found', null, 404);
    }

    sendResponse(true, 'OTP verified', [
        'token' => generateToken((int) $user['id']),
        'user' => $user
    ]);
}

sendResponse(true, 'OTP verified');
