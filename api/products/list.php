<?php
require_once '../config.php';

// Only GET allowed
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get query parameters
$category = isset($_GET['category']) ? trim($_GET['category']) : null;
$search = isset($_GET['search']) ? trim($_GET['search']) : null;
$page = isset($_GET['page']) ? (int)$_GET['page'] : 1;
$limit = isset($_GET['limit']) ? (int)$_GET['limit'] : 20;
$offset = ($page - 1) * $limit;

// Connect to database
$conn = getConnection();

// Build query
$query = "SELECT p.*, c.name as category_name FROM products p LEFT JOIN categories c ON p.category_id = c.id WHERE 1=1";
$countQuery = "SELECT COUNT(*) as total FROM products p WHERE 1=1";
$params = [];
$types = "";

// Filter by category
if ($category && $category !== 'All') {
    if ($category === 'Luxury') {
        $query .= " AND (p.brand = 'Balenciaga' OR p.price > 500)";
        $countQuery .= " AND (p.brand = 'Balenciaga' OR p.price > 500)";
    } else {
        $query .= " AND (c.name = ? OR p.brand LIKE ?)";
        $countQuery .= " AND (c.name = ? OR p.brand LIKE ?)";
        $params[] = $category;
        $params[] = "%$category%";
        $types .= "ss";
    }
}

// Filter by search
if ($search) {
    $searchParam = "%$search%";
    $query .= " AND (p.name LIKE ? OR p.brand LIKE ? OR p.description LIKE ?)";
    $countQuery .= " AND (p.name LIKE ? OR p.brand LIKE ? OR p.description LIKE ?)";
    $params[] = $searchParam;
    $params[] = $searchParam;
    $params[] = $searchParam;
    $types .= "sss";
}

// Get total count
$countStmt = $conn->prepare($countQuery);
if (!empty($params)) {
    $countStmt->bind_param($types, ...$params);
}
$countStmt->execute();
$totalResult = $countStmt->get_result()->fetch_assoc();
$totalItems = $totalResult['total'];
$countStmt->close();

// Add order and pagination
$query .= " ORDER BY p.created_at DESC LIMIT ? OFFSET ?";
$params[] = $limit;
$params[] = $offset;
$types .= "ii";

// Execute query
$stmt = $conn->prepare($query);
if (!empty($params)) {
    $stmt->bind_param($types, ...$params);
}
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

$totalPages = ceil($totalItems / $limit);

sendResponse(true, 'Products retrieved successfully', $products, 200);

// Add pagination info
$response = [
    'success' => true,
    'message' => 'Products retrieved successfully',
    'data' => $products,
    'pagination' => [
        'current_page' => $page,
        'total_pages' => $totalPages,
        'total_items' => $totalItems,
        'per_page' => $limit
    ]
];

header("Content-Type: application/json");
echo json_encode($response);

$stmt->close();
$conn->close();
exit();
?>
