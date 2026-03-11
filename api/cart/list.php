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

// Get cart items with product details
$stmt = $conn->prepare("
    SELECT c.id, c.product_id, c.quantity, 
           p.name as product_name, p.image_url as product_image, 
           p.price as product_price, p.size, p.condition
    FROM cart c 
    JOIN products p ON c.product_id = p.id 
    WHERE c.user_id = ?
    ORDER BY c.created_at DESC
");
$stmt->bind_param("i", $userId);
$stmt->execute();
$result = $stmt->get_result();

$items = [];
$subtotal = 0;

while ($row = $result->fetch_assoc()) {
    $itemTotal = (float)$row['product_price'] * (int)$row['quantity'];
    $subtotal += $itemTotal;
    
    $items[] = [
        'id' => (int)$row['id'],
        'product_id' => (int)$row['product_id'],
        'product_name' => $row['product_name'],
        'product_image' => $row['product_image'],
        'product_price' => (float)$row['product_price'],
        'size' => $row['size'],
        'condition' => $row['condition'],
        'quantity' => (int)$row['quantity']
    ];
}

$shipping = $subtotal > 0 ? 15.00 : 0;
$tax = $subtotal * 0.08; // 8% tax
$total = $subtotal + $shipping + $tax;

sendResponse(true, 'Cart retrieved successfully', [
    'items' => $items,
    'subtotal' => round($subtotal, 2),
    'shipping' => round($shipping, 2),
    'tax' => round($tax, 2),
    'total' => round($total, 2)
]);

$stmt->close();
$conn->close();
?>
