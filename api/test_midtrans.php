<?php
require 'midtrans/config.php';

// Test direct call to Midtrans
$orderId = 'TEST-' . time();

$params = [
    'transaction_details' => [
        'order_id' => $orderId,
        'gross_amount' => 10000
    ],
    'customer_details' => [
        'first_name' => 'Test',
        'email' => 'test@test.com',
        'phone' => '08123456789'
    ]
];

echo "Testing Midtrans API...\n";
echo "Server Key: " . MIDTRANS_SERVER_KEY . "\n";
echo "URL: " . MIDTRANS_SNAP_URL . "\n";
echo "Order ID: " . $orderId . "\n\n";

// Test with correct key
$testKey = MIDTRANS_SERVER_KEY;
$authString = base64_encode($testKey . ':');
echo "Testing Key: " . $testKey . "\n";
echo "Auth Header: Basic " . $authString . "\n\n";

$ch = curl_init();
curl_setopt($ch, CURLOPT_URL, MIDTRANS_SNAP_URL);
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_POST, true);
curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($params));
curl_setopt($ch, CURLOPT_HTTPHEADER, [
    'Content-Type: application/json',
    'Accept: application/json',
    'Authorization: Basic ' . $authString
]);

$response = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
$error = curl_error($ch);
curl_close($ch);

echo "HTTP Code: " . $httpCode . "\n";
echo "Curl Error: " . ($error ?: 'none') . "\n";
echo "Response: " . $response . "\n";
