<?php
/**
 * View Google Login Logs
 * Simple script to view Google login debugging logs
 */

$logFile = __DIR__ . '/../../storage/logs/google_login.log';

$logDir = dirname($logFile);
if (!is_dir($logDir)) {
    mkdir($logDir, 0777, true);
}

if (!file_exists($logFile)) {
    file_put_contents($logFile, '');
}

// Set JSON response header
header('Content-Type: application/json; charset=UTF-8');

// Read log file
$logContent = file_get_contents($logFile);
$logLines = array_filter(explode("\n", $logContent)); // Remove empty lines

// Prepare response
$response = [
    'success' => true,
    'message' => 'Google login logs retrieved successfully',
    'total_entries' => count($logLines),
    'logs' => array_values($logLines), // Re-index array
    'file_size' => filesize($logFile) . ' bytes',
    'last_modified' => date('Y-m-d H:i:s', filemtime($logFile))
];

echo json_encode($response, JSON_PRETTY_PRINT | JSON_UNESCAPED_SLASHES);
?>
