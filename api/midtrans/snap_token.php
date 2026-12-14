<?php
/**
 * Midtrans Snap Token API
 * Creates a Snap token for checkout
 */

// Include config first to setup error handling and PDO
require_once '../config.php';
require_once 'config.php';

// Additional CORS headers for this endpoint
header('Access-Control-Allow-Methods: POST');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    exit(0);
}

// Check request method
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['success' => false, 'message' => 'Method not allowed']);
    exit;
}

// Get user ID from JWT token using the existing function
$userId = getUserFromToken();

// Get user details using PDO from config.php
$stmt = $pdo->prepare("SELECT id, name, email, phone FROM users WHERE id = ?");
$stmt->execute([$userId]);
$user = $stmt->fetch(PDO::FETCH_ASSOC);

if (!$user) {
    http_response_code(401);
    echo json_encode(['success' => false, 'message' => 'User not found']);
    exit;
}

// Get request body
$data = json_decode(file_get_contents('php://input'), true);

// Validate required fields (phone is optional)
$requiredFields = ['shipping_name', 'shipping_address'];
foreach ($requiredFields as $field) {
    if (empty($data[$field])) {
        http_response_code(400);
        echo json_encode(['success' => false, 'message' => "Field '$field' is required"]);
        exit;
    }
}

// Set default phone if empty
if (empty($data['shipping_phone'])) {
    $data['shipping_phone'] = $user['phone'] ?? '000000000000';
}

// Get cart items
$cartStmt = $pdo->prepare("
    SELECT c.*, p.name, p.price, p.image_url, p.bulk_discount_percent
    FROM cart c 
    JOIN products p ON c.product_id = p.id 
    WHERE c.user_id = ?
");
$cartStmt->execute([$user['id']]);
$cartItems = $cartStmt->fetchAll(PDO::FETCH_ASSOC);

if (empty($cartItems)) {
    http_response_code(400);
    echo json_encode(['success' => false, 'message' => 'Cart is empty']);
    exit;
}

// Calculate totals
$subtotal = 0;
$itemDetails = [];

foreach ($cartItems as $item) {
    $unit = strtolower($item['unit'] ?? 'pcs');
    $cartQuantity = max(1, (int)$item['quantity']);
    $totalPieces = $cartQuantity * ($unit === 'dozen' ? 12 : 1);
    $discountPercent = $totalPieces >= 12 ? (float)($item['bulk_discount_percent'] ?? 10) : 0;
    $itemBeforeDiscount = (float)$item['price'] * $totalPieces;
    $itemTotal = $itemBeforeDiscount - ($itemBeforeDiscount * $discountPercent / 100);
    $roundedItemTotal = (int) round($itemTotal);
    $subtotal += $roundedItemTotal;
    
    $itemDetails[] = [
        'id' => (string) $item['product_id'],
        'price' => $roundedItemTotal,
        'quantity' => 1,
        'name' => substr($item['name'], 0, 50) // Midtrans max 50 chars
    ];
}

$shipping = isset($data['shipping_cost']) ? max(0, (int) $data['shipping_cost']) : 0;
$tax = 0;
$total = $subtotal + $shipping + $tax;

if ($shipping > 0) {
    $itemDetails[] = [
        'id' => 'shipping',
        'price' => $shipping,
        'quantity' => 1,
        'name' => 'Shipping'
    ];
}

$itemDetailsTotal = 0;
foreach ($itemDetails as $itemDetail) {
    $itemDetailsTotal += (int) $itemDetail['price'] * (int) $itemDetail['quantity'];
}

if ($itemDetailsTotal !== $total) {
    http_response_code(500);
    echo json_encode(['success' => false, 'message' => 'Payment amount does not match item details']);
    exit;
}

// Generate unique order ID
$orderId = 'SK-' . date('Ymd') . '-' . strtoupper(substr(uniqid(), -6));

// Customer details for Midtrans
$customerDetails = [
    'first_name' => $data['shipping_name'],
    'email' => $user['email'],
    'phone' => $data['shipping_phone'],
    'shipping_address' => [
        'first_name' => $data['shipping_name'],
        'phone' => $data['shipping_phone'],
        'address' => $data['shipping_address'],
        'city' => $data['shipping_city'] ?? '',
        'postal_code' => $data['shipping_postal_code'] ?? ''
    ]
];

// Create Midtrans transaction
$midtransResult = createMidtransTransaction($orderId, $total, $customerDetails, $itemDetails);

if (!$midtransResult['success']) {
    http_response_code(500);
    echo json_encode(['success' => false, 'message' => $midtransResult['message']]);
    exit;
}

// Save pending order to database
try {
    $pdo->beginTransaction();
    
    // Create order with pending payment status
    $orderStmt = $pdo->prepare("
        INSERT INTO orders (user_id, order_number, subtotal, shipping, tax, total, 
                          shipping_name, shipping_address, shipping_phone, shipping_city, 
                          shipping_postal_code, status, payment_status, snap_token, created_at) 
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'processing', 'pending', ?, NOW())
    ");
    
    $orderStmt->execute([
        $user['id'],
        $orderId,
        $subtotal,
        $shipping,
        $tax,
        $total,
        $data['shipping_name'],
        $data['shipping_address'],
        $data['shipping_phone'],
        $data['shipping_city'] ?? '',
        $data['shipping_postal_code'] ?? '',
        $midtransResult['token']
    ]);
    
    $dbOrderId = $pdo->lastInsertId();
    
    // Create order items (using correct column names for this table)
    $orderItemStmt = $pdo->prepare("
        INSERT INTO order_items (order_id, product_id, product_name, product_image, quantity, price, unit)
        VALUES (?, ?, ?, ?, ?, ?, ?)
    ");
    
    foreach ($cartItems as $item) {
        $unit = strtolower($item['unit'] ?? 'pcs');
        $cartQuantity = max(1, (int)$item['quantity']);
        $totalPieces = $cartQuantity * ($unit === 'dozen' ? 12 : 1);
        $discountPercent = $totalPieces >= 12 ? (float)($item['bulk_discount_percent'] ?? 10) : 0;
        $itemBeforeDiscount = (float)$item['price'] * $totalPieces;
        $itemTotal = $itemBeforeDiscount - ($itemBeforeDiscount * $discountPercent / 100);
        $itemUnitPrice = $itemTotal / $cartQuantity;
        $orderItemStmt->execute([
            $dbOrderId,
            $item['product_id'],
            $item['name'],
            $item['image_url'] ?? '',
            $cartQuantity,
            round($itemUnitPrice, 2),
            $unit
        ]);
    }
    
    $pdo->commit();
    
    echo json_encode([
        'success' => true,
        'data' => [
            'order_id' => $dbOrderId,
            'order_number' => $orderId,
            'snap_token' => $midtransResult['token'],
            'redirect_url' => $midtransResult['redirect_url'],
            'total' => $total,
            'client_key' => MIDTRANS_CLIENT_KEY
        ]
    ]);
    
} catch (Exception $e) {
    $pdo->rollBack();
    http_response_code(500);
    echo json_encode(['success' => false, 'message' => 'Failed to create order: ' . $e->getMessage()]);
}
?>
