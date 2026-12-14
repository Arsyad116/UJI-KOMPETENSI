<?php
require_once '../config.php';

// Only GET allowed
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get user from token
$userId = getUserFromToken();

// Connect to database
$conn = getConnection();

// Get orders
$stmt = $conn->prepare("
    SELECT * FROM orders 
    WHERE user_id = ? 
    ORDER BY created_at DESC
");
$stmt->bind_param("i", $userId);
$stmt->execute();
$result = $stmt->get_result();

$orders = [];
while ($row = $result->fetch_assoc()) {
    // Get order items
    $itemStmt = $conn->prepare("
        SELECT product_id, product_name, product_image, price, quantity, unit
        FROM order_items 
        WHERE order_id = ?
    ");
    $itemStmt->bind_param("i", $row['id']);
    $itemStmt->execute();
    $itemResult = $itemStmt->get_result();
    
    $items = [];
    while ($item = $itemResult->fetch_assoc()) {
        $items[] = [
            'product_id' => (int)$item['product_id'],
            'product_name' => $item['product_name'],
            'product_image' => $item['product_image'],
            'price' => (float)$item['price'],
            'quantity' => (int)$item['quantity'],
            'unit' => $item['unit'] ?? 'pcs'
        ];
    }
    $itemStmt->close();
    
    $orders[] = [
        'id' => (string)$row['id'],
        'order_number' => $row['order_number'],
        'status' => $row['status'],
        'total' => (float)$row['total'],
        'items' => $items,
        'shipping_name' => $row['shipping_name'],
        'shipping_address' => $row['shipping_address'],
        'created_at' => $row['created_at']
    ];
}

sendResponse(true, 'Orders retrieved successfully', $orders);

$stmt->close();
$conn->close();
?>
