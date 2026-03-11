<?php
require_once '../config.php';

// Only GET allowed
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    sendResponse(false, 'Method not allowed', null, 405);
}

// Connect to database
$conn = getConnection();

// Get categories
$stmt = $conn->prepare("SELECT * FROM categories ORDER BY id ASC");
$stmt->execute();
$result = $stmt->get_result();

$categories = [];
while ($row = $result->fetch_assoc()) {
    $categories[] = [
        'id' => (int)$row['id'],
        'name' => $row['name'],
        'icon_url' => $row['icon_url']
    ];
}

sendResponse(true, 'Categories retrieved successfully', $categories);

$stmt->close();
$conn->close();
?>
