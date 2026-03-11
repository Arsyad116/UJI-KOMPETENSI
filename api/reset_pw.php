<?php
require_once 'config.php';

$conn = getConnection();
$password = password_hash('password123', PASSWORD_DEFAULT);

$stmt = $conn->prepare("UPDATE users SET password = ? WHERE email = ?");
$email = "john@example.com";
$stmt->bind_param("ss", $password, $email);

if ($stmt->execute()) {
    echo "Password reset successful for $email\n";
    echo "New password: password123\n";
} else {
    echo "Error: " . $conn->error;
}

$stmt->close();
$conn->close();
?>
