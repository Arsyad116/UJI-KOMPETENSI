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

// Get favorites with product details
$stmt = $conn->prepare("
    SELECT p.* FROM favorites f 
    JOIN products p ON f.product_id = p.id 
    WHERE f.user_id = ?
    ORDER BY f.created_at DESC
");
$stmt->bind_param("i", $userId);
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

sendResponse(true, 'Favorites retrieved successfully', $products);

$stmt->close();
$conn->close();
?>
