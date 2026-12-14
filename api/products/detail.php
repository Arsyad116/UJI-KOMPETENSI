<?php
require_once '../config.php';

// Only GET allowed
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get product ID
$productId = isset($_GET['id']) ? (int)$_GET['id'] : 0;

if ($productId <= 0) {
    sendResponse(false, 'Product ID is required', null, 400);
}

// Connect to database
$conn = getConnection();

// Get product
$stmt = $conn->prepare("SELECT p.*, c.name as category_name FROM products p LEFT JOIN categories c ON p.category_id = c.id WHERE p.id = ?");
$stmt->bind_param("i", $productId);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    sendResponse(false, 'Product not found', null, 404);
}

$row = $result->fetch_assoc();

$product = [
    'id' => (int)$row['id'],
    'name' => $row['name'],
    'brand' => $row['brand'],
    'price' => (float)$row['price'],
    'image_url' => $row['image_url'],
    'size' => $row['size'],
    'condition' => $row['condition'],
    'description' => $row['description'],
    'category_name' => $row['category_name'],
    'is_verified' => (bool)$row['is_verified'],
    'year' => $row['year'],
    'has_original_box' => (bool)$row['has_original_box'],
    'category_id' => $row['category_id'] ? (int)$row['category_id'] : null,
    'stock' => (int)$row['stock'],
    'supports_wholesale' => (bool)$row['supports_wholesale'],
    'bulk_discount_percent' => (int)$row['bulk_discount_percent'],
    'created_at' => $row['created_at']
];

sendResponse(true, 'Product retrieved successfully', $product);

$stmt->close();
$conn->close();
?>
