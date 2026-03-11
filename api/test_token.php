<?php
require 'config.php';

// Get a user
$stmt = $pdo->query('SELECT id, name, email FROM users LIMIT 1');
$user = $stmt->fetch(PDO::FETCH_ASSOC);
echo 'User: ' . json_encode($user) . PHP_EOL;

// Create valid token
$header = base64_encode(json_encode(['typ'=>'JWT','alg'=>'HS256']));
$exp = time() + 86400;
$payload = base64_encode(json_encode(['user_id'=>$user['id'],'email'=>$user['email'],'exp'=>$exp]));
$signature = base64_encode(hash_hmac('sha256', $header.'.'.$payload, JWT_SECRET, true));
$token = $header.'.'.$payload.'.'.$signature;
echo 'Token: ' . $token . PHP_EOL;

// Check cart
$cartStmt = $pdo->prepare('SELECT COUNT(*) as cnt FROM cart WHERE user_id = ?');
$cartStmt->execute([$user['id']]);
$cart = $cartStmt->fetch(PDO::FETCH_ASSOC);
echo 'Cart items: ' . $cart['cnt'] . PHP_EOL;
