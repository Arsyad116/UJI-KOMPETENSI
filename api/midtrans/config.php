<?php
// Midtrans Configuration
// Get your keys from https://dashboard.midtrans.com

// Set to true for production, false for sandbox
define('MIDTRANS_IS_PRODUCTION', false);

// Sandbox API Keys
define('MIDTRANS_SERVER_KEY', 'Mid-server-ugjE-lDqJVUUS_GHbqP9HdDg');
define('MIDTRANS_CLIENT_KEY', 'Mid-client-74keD-xJPkASY1mn');

// Midtrans API URLs
define('MIDTRANS_SNAP_URL', MIDTRANS_IS_PRODUCTION 
    ? 'https://app.midtrans.com/snap/v1/transactions'
    : 'https://app.sandbox.midtrans.com/snap/v1/transactions'
);

define('MIDTRANS_API_URL', MIDTRANS_IS_PRODUCTION 
    ? 'https://api.midtrans.com/v2'
    : 'https://api.sandbox.midtrans.com/v2'
);

/**
 * Create Midtrans Snap transaction
 */
function createMidtransTransaction($orderId, $grossAmount, $customerDetails, $itemDetails) {
    $itemDetailsTotal = 0;
    foreach ($itemDetails as $itemDetail) {
        $itemDetailsTotal += (int) $itemDetail['price'] * (int) $itemDetail['quantity'];
    }

    if ((int) $grossAmount !== $itemDetailsTotal) {
        return [
            'success' => false,
            'message' => 'Payment amount does not match the sum of item details'
        ];
    }

    // Check if Midtrans keys are configured
    if (strpos(MIDTRANS_SERVER_KEY, 'YOUR_SERVER_KEY_HERE') !== false) {
        // Development mode - return mock token for testing
        return [
            'success' => true,
            'token' => 'MOCK_TOKEN_' . $orderId,
            'redirect_url' => 'https://app.sandbox.midtrans.com/snap/v2/vtweb/mock_' . $orderId,
            'is_mock' => true
        ];
    }
    
    $params = [
        'transaction_details' => [
            'order_id' => $orderId,
            'gross_amount' => (int) $grossAmount
        ],
        'customer_details' => $customerDetails,
        'item_details' => $itemDetails,
        'callbacks' => [
            'finish' => 'snoopkick://payment/finish'
        ]
    ];
    
    $authString = base64_encode(MIDTRANS_SERVER_KEY . ':');
    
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
    
    if ($error) {
        return ['success' => false, 'message' => 'Curl error: ' . $error];
    }
    
    $result = json_decode($response, true);
    
    if ($httpCode == 201 && isset($result['token'])) {
        return [
            'success' => true,
            'token' => $result['token'],
            'redirect_url' => $result['redirect_url']
        ];
    }
    
    return [
        'success' => false, 
        'message' => $result['error_messages'][0] ?? 'Failed to create transaction'
    ];
}

/**
 * Check transaction status
 */
function checkTransactionStatus($orderId) {
    $authString = base64_encode(MIDTRANS_SERVER_KEY . ':');
    
    $ch = curl_init();
    curl_setopt($ch, CURLOPT_URL, MIDTRANS_API_URL . '/' . $orderId . '/status');
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_HTTPHEADER, [
        'Accept: application/json',
        'Authorization: Basic ' . $authString
    ]);
    
    $response = curl_exec($ch);
    curl_close($ch);
    
    return json_decode($response, true);
}
?>
