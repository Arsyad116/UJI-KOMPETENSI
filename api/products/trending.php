<?php
require_once '../config.php';

// Only GET allowed
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Connect to database
$conn = getConnection();

// Get trending products
$stmt = $conn->prepare("SELECT * FROM products WHERE is_trending = TRUE ORDER BY created_at DESC LIMIT 10");
$stmt->execute();
$result = $stmt->get_result();

$products = [];
while ($row = $result->fetch_assoc()) {
    $products[] = [
        'id' => (int)$row['id'],
        'name' => $row['name'],
        'brand' => $row['brand'],
        'price' => (float)$row['price'],
        'image_url' => $row['image_url'],
        'size' => $row['size'],
        'condition' => $row['condition'],
        'description' => $row['description'],
        'is_verified' => (bool)$row['is_verified'],
        'year' => $row['year'],
        'has_original_box' => (bool)$row['has_original_box'],
        'category_id' => $row['category_id'] ? (int)$row['category_id'] : null,
        'stock' => (int)$row['stock'],
        'created_at' => $row['created_at']
    ];
}

sendResponse(true, 'Trending products retrieved successfully', $products);

$stmt->close();
$conn->close();
?>
