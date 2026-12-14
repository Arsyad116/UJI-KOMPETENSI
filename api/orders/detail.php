<?php
require_once '../config.php';

// Only GET allowed
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get user from token
$userId = getUserFromToken();

// Get order ID
$orderId = isset($_GET['id']) ? $_GET['id'] : '';

if (empty($orderId)) {
    sendResponse(false, 'Order ID is required', null, 400);
}

// Connect to database
$conn = getConnection();

// Get order
$stmt = $conn->prepare("SELECT * FROM orders WHERE id = ? AND user_id = ?");
$stmt->bind_param("ii", $orderId, $userId);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    sendResponse(false, 'Order not found', null, 404);
}

$row = $result->fetch_assoc();
$stmt->close();

// Get order items
$stmt = $conn->prepare("
    SELECT product_id, product_name, product_image, price, quantity, unit
    FROM order_items 
    WHERE order_id = ?
");
$stmt->bind_param("i", $row['id']);
$stmt->execute();
$itemResult = $stmt->get_result();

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

$order = [
    'id' => (string)$row['id'],
    'order_number' => $row['order_number'],
    'status' => $row['status'],
    'subtotal' => (float)$row['subtotal'],
    'shipping' => (float)$row['shipping'],
    'tax' => (float)$row['tax'],
    'total' => (float)$row['total'],
    'items' => $items,
    'shipping_name' => $row['shipping_name'],
    'shipping_address' => $row['shipping_address'],
    'shipping_city' => $row['shipping_city'],
    'shipping_zip' => $row['shipping_zip'],
    'payment_method' => $row['payment_method'],
    'created_at' => $row['created_at']
];

sendResponse(true, 'Order retrieved successfully', $order);

$stmt->close();
$conn->close();
?>
