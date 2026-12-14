<?php
require_once '../config.php';

// Only GET allowed
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Get query parameters
$category = isset($_GET['category']) ? trim($_GET['category']) : null;
$search = isset($_GET['search']) ? trim($_GET['search']) : null;
$categoryId = isset($_GET['category_id']) && $_GET['category_id'] !== ''
    ? filter_var($_GET['category_id'], FILTER_VALIDATE_INT)
    : null;
$page = max(1, isset($_GET['page']) ? (int)$_GET['page'] : 1);
$limit = min(100, max(1, isset($_GET['limit']) ? (int)$_GET['limit'] : 20));
$offset = ($page - 1) * $limit;

if (isset($_GET['category_id']) && $_GET['category_id'] !== '' && ($categoryId === false || $categoryId <= 0)) {
    sendResponse(false, 'Invalid category ID', null, 400);
}

// Connect to database
$conn = getConnection();

// Build query
$query = "SELECT p.*, c.name as category_name FROM products p LEFT JOIN categories c ON p.category_id = c.id WHERE 1=1";
$countQuery = "SELECT COUNT(*) as total FROM products p WHERE 1=1";
$params = [];
$types = "";

// Prefer the category ID so Android uses the same assignment as the admin website.
if ($categoryId !== null) {
    $query .= " AND p.category_id = ?";
    $countQuery .= " AND p.category_id = ?";
    $params[] = $categoryId;
    $types .= "i";
} elseif ($category && $category !== 'All') {
    if ($category === 'Luxury') {
        $query .= " AND (p.brand = 'Balenciaga' OR p.price > 500000)";
        $countQuery .= " AND (p.brand = 'Balenciaga' OR p.price > 500000)";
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
}

$totalPages = (int) ceil($totalItems / $limit);
$stmt->close();
$conn->close();

http_response_code(200);
echo json_encode([
    'success' => true,
    'message' => 'Products retrieved successfully',
    'data' => $products,
    'pagination' => [
        'current_page' => $page,
        'total_pages' => $totalPages,
        'total_items' => $totalItems,
        'per_page' => $limit
    ]
]);
exit();
?>
