<?php
/**
 * Check payment status API
 */

// Include config first to setup error handling and PDO
require_once '../config.php';
require_once 'config.php';

// Additional CORS headers for this endpoint
header('Access-Control-Allow-Methods: GET');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    exit(0);
}

// Check request method
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);
    echo json_encode(['success' => false, 'message' => 'Method not allowed']);
    exit;
}

// Get user ID from JWT token using the existing function
$userId = getUserFromToken();

// Get order number from query
$orderNumber = $_GET['order_number'] ?? '';

if (empty($orderNumber)) {
    http_response_code(400);
    echo json_encode(['success' => false, 'message' => 'Order number is required']);
    exit;
}

// Get order from database
$orderStmt = $pdo->prepare("
    SELECT id, order_number, status, payment_status, payment_method, total 
    FROM orders 
    WHERE order_number = ? AND user_id = ?
");
$orderStmt->execute([$orderNumber, $userId]);
$order = $orderStmt->fetch(PDO::FETCH_ASSOC);

if (!$order) {
    http_response_code(404);
    echo json_encode(['success' => false, 'message' => 'Order not found']);
    exit;
}

// Optionally check with Midtrans for real-time status
if ($order['payment_status'] === 'pending') {
    $midtransStatus = checkTransactionStatus($orderNumber);
    
    if ($midtransStatus && isset($midtransStatus['transaction_status'])) {
        $transactionStatus = $midtransStatus['transaction_status'];
        
        if ($transactionStatus === 'settlement' || $transactionStatus === 'capture') {
            // Update local status
            $updateStmt = $pdo->prepare("
                UPDATE orders SET payment_status = 'paid', status = 'processing' WHERE order_number = ?
            ");
            $updateStmt->execute([$orderNumber]);
            
            $order['payment_status'] = 'paid';
            $order['status'] = 'processing';
        }
    }
}

echo json_encode([
    'success' => true,
    'data' => [
        'order_id' => $order['id'],
        'order_number' => $order['order_number'],
        'status' => $order['status'],
        'payment_status' => $order['payment_status'],
        'payment_method' => $order['payment_method'],
        'total' => $order['total']
    ]
]);
?>
