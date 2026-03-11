<?php
// Temporary script to reset password
$password = 'password123';
$hash = password_hash($password, PASSWORD_DEFAULT);

// Connect to database
$conn = new mysqli('localhost', 'root', '', 'snoopkick');

if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

// Update user password
$stmt = $conn->prepare("UPDATE users SET password = ? WHERE email = 'john@example.com'");
$stmt->bind_param("s", $hash);

if ($stmt->execute()) {
    echo "Password updated successfully!\n";
    echo "New hash: " . $hash . "\n";
} else {
    echo "Error: " . $stmt->error . "\n";
}

$stmt->close();
$conn->close();
?>
