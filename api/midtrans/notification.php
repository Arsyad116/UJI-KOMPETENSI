<?php
/**
 * Midtrans Payment Notification Handler (Webhook)
 * This endpoint will receive payment status updates from Midtrans
 */

header('Content-Type: application/json');

require_once '../config.php';
require_once 'config.php';

// Get notification from Midtrans
$notificationBody = file_get_contents('php://input');
$notification = json_decode($notificationBody, true);

if (!$notification) {
    http_response_code(400);
    echo json_encode(['success' => false, 'message' => 'Invalid notification']);
    exit;
}

// Verify notification authenticity
$orderId = $notification['order_id'] ?? '';
$transactionStatus = $notification['transaction_status'] ?? '';
$fraudStatus = $notification['fraud_status'] ?? '';
$signatureKey = $notification['signature_key'] ?? '';

// Verify signature
$grossAmount = $notification['gross_amount'] ?? '';
$serverKey = MIDTRANS_SERVER_KEY;
$generatedSignature = hash('sha512', $orderId . $notification['status_code'] . $grossAmount . $serverKey);

if ($signatureKey !== $generatedSignature) {
    http_response_code(403);
    echo json_encode(['success' => false, 'message' => 'Invalid signature']);
    exit;
}

// Determine payment status
$paymentStatus = 'pending';
$orderStatus = 'pending';

if ($transactionStatus == 'capture') {
    if ($fraudStatus == 'challenge') {
        $paymentStatus = 'challenge';
    } else if ($fraudStatus == 'accept') {
        $paymentStatus = 'paid';
        $orderStatus = 'processing';
    }
} else if ($transactionStatus == 'settlement') {
    $paymentStatus = 'paid';
    $orderStatus = 'processing';
} else if ($transactionStatus == 'pending') {
    $paymentStatus = 'pending';
    $orderStatus = 'pending';
} else if ($transactionStatus == 'deny' || $transactionStatus == 'expire' || $transactionStatus == 'cancel') {
    $paymentStatus = $transactionStatus;
    $orderStatus = 'cancelled';
}

// Update order status
try {
    $stmt = $pdo->prepare("
        UPDATE orders 
        SET payment_status = ?, 
            status = ?,
            payment_method = ?,
            transaction_id = ?,
            updated_at = NOW()
        WHERE order_number = ?
    ");
    
    $stmt->execute([
        $paymentStatus,
        $orderStatus,
        $notification['payment_type'] ?? '',
        $notification['transaction_id'] ?? '',
        $orderId
    ]);
    
    // If payment successful, clear user's cart
    if ($paymentStatus === 'paid') {
        // Get user_id from order
        $orderStmt = $pdo->prepare("SELECT user_id FROM orders WHERE order_number = ?");
        $orderStmt->execute([$orderId]);
        $order = $orderStmt->fetch(PDO::FETCH_ASSOC);
        
        if ($order) {
            $clearCartStmt = $pdo->prepare("DELETE FROM cart WHERE user_id = ?");
            $clearCartStmt->execute([$order['user_id']]);
        }
    }
    
    // Log notification
    $logStmt = $pdo->prepare("
        INSERT INTO payment_logs (order_number, notification_body, created_at) 
        VALUES (?, ?, NOW())
    ");
    $logStmt->execute([$orderId, $notificationBody]);
    
    echo json_encode(['success' => true, 'message' => 'Notification processed']);
    
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(['success' => false, 'message' => 'Database error: ' . $e->getMessage()]);
}
?>
