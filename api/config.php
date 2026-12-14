<?php
// Database configuration
define('DB_HOST', '127.0.0.1');
define('DB_PORT', 3306);
define('DB_USER', 'root');
define('DB_PASS', '');
define('DB_NAME', 'snoopkick');

// JWT Secret Key (change this in production!)
define('JWT_SECRET', 'snoopkick_secret_key_2024');

function loadApiEnv() {
    $envFile = __DIR__ . '/.env';
    if (!file_exists($envFile)) {
        return;
    }

    foreach (file($envFile, FILE_IGNORE_NEW_LINES | FILE_SKIP_EMPTY_LINES) as $line) {
        $line = trim($line);
        if ($line === '' || $line[0] === '#') {
            continue;
        }
        [$key, $value] = array_pad(explode('=', $line, 2), 2, '');
        $key = trim($key);
        $value = trim($value);
        if ($key !== '' && getenv($key) === false) {
            putenv($key . '=' . trim($value, "\"'"));
        }
    }
}

loadApiEnv();

function apiEnv($key, $default = null) {
    $value = getenv($key);
    return $value === false || $value === '' ? $default : $value;
}

function verifyRecaptchaEnterpriseToken($token, $expectedAction) {
    $projectId = apiEnv('RECAPTCHA_ENTERPRISE_PROJECT_ID');
    $siteKey = apiEnv('RECAPTCHA_ENTERPRISE_SITE_KEY');
    $apiKey = apiEnv('RECAPTCHA_ENTERPRISE_API_KEY');
    $minimumScore = apiEnv('RECAPTCHA_ENTERPRISE_MIN_SCORE', '0.5');

    if (!$projectId || !$siteKey || !$apiKey) {
        return [
            'valid' => false,
            'http_code' => 503,
            'message' => 'CAPTCHA service is not configured on the server.'
        ];
    }

    if (!is_numeric($minimumScore) || (float) $minimumScore < 0 || (float) $minimumScore > 1) {
        error_log('Invalid RECAPTCHA_ENTERPRISE_MIN_SCORE configuration.');
        return [
            'valid' => false,
            'http_code' => 503,
            'message' => 'CAPTCHA service is not configured correctly.'
        ];
    }

    if (!$token) {
        return [
            'valid' => false,
            'http_code' => 400,
            'message' => 'CAPTCHA verification is required.'
        ];
    }

    if (!function_exists('curl_init')) {
        return [
            'valid' => false,
            'http_code' => 503,
            'message' => 'CAPTCHA verification is unavailable because PHP cURL is disabled.'
        ];
    }

    $url = 'https://recaptchaenterprise.googleapis.com/v1/projects/' .
        rawurlencode($projectId) . '/assessments?key=' . urlencode($apiKey);
    $payload = json_encode([
        'event' => [
            'token' => $token,
            'siteKey' => $siteKey,
            'expectedAction' => $expectedAction,
            'userAgent' => isset($_SERVER['HTTP_USER_AGENT']) ? $_SERVER['HTTP_USER_AGENT'] : ''
        ]
    ]);

    if ($payload === false) {
        return [
            'valid' => false,
            'http_code' => 503,
            'message' => 'CAPTCHA assessment could not be created.'
        ];
    }

    $curl = curl_init($url);
    curl_setopt_array($curl, [
        CURLOPT_POST => true,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_CONNECTTIMEOUT => 5,
        CURLOPT_TIMEOUT => 12,
        CURLOPT_HTTPHEADER => ['Content-Type: application/json'],
        CURLOPT_POSTFIELDS => $payload
    ]);
    $responseBody = curl_exec($curl);
    $curlError = curl_error($curl);
    $httpCode = (int) curl_getinfo($curl, CURLINFO_HTTP_CODE);

    if ($responseBody === false || $httpCode < 200 || $httpCode >= 300) {
        error_log('reCAPTCHA assessment request failed: HTTP ' . $httpCode . ' ' . $curlError);
        return [
            'valid' => false,
            'http_code' => 503,
            'message' => 'CAPTCHA verification service is temporarily unavailable.'
        ];
    }

    $assessment = json_decode($responseBody, true);
    if (!is_array($assessment)) {
        error_log('reCAPTCHA assessment returned an invalid response.');
        return [
            'valid' => false,
            'http_code' => 503,
            'message' => 'CAPTCHA verification service returned an invalid response.'
        ];
    }

    $tokenProperties = isset($assessment['tokenProperties']) ? $assessment['tokenProperties'] : [];
    $riskAnalysis = isset($assessment['riskAnalysis']) ? $assessment['riskAnalysis'] : [];
    $score = isset($riskAnalysis['score']) ? $riskAnalysis['score'] : null;
    $tokenIsValid = isset($tokenProperties['valid']) && $tokenProperties['valid'] === true;
    $actionMatches = isset($tokenProperties['action']) &&
        hash_equals($expectedAction, (string) $tokenProperties['action']);
    $scoreIsAcceptable = is_numeric($score) && (float) $score >= (float) $minimumScore;

    if (!$tokenIsValid || !$actionMatches || !$scoreIsAcceptable) {
        return [
            'valid' => false,
            'http_code' => 400,
            'message' => 'CAPTCHA verification failed. Please try again.'
        ];
    }

    return [
        'valid' => true,
        'http_code' => 200,
        'message' => 'CAPTCHA verified.'
    ];
}


// Error handling - suppress PHP errors from being output, handle them as JSON
error_reporting(E_ALL);
ini_set('display_errors', 0);

// Custom error handler to return JSON for fatal errors only
set_error_handler(function($severity, $message, $file, $line) {
    // Only throw for errors, not warnings/notices
    if ($severity & (E_ERROR | E_PARSE | E_CORE_ERROR | E_COMPILE_ERROR | E_USER_ERROR)) {
        throw new ErrorException($message, 0, $severity, $file, $line);
    }
    return true; // Don't execute PHP internal error handler for warnings/notices
});

set_exception_handler(function($e) {
    http_response_code(500);
    header('Content-Type: application/json');
    echo json_encode([
        'success' => false,
        'message' => 'Server error: ' . $e->getMessage()
    ]);
    exit;
});

// Enable CORS
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");
header("Content-Type: application/json; charset=UTF-8");

// Handle preflight requests
if ($_SERVER['REQUEST_METHOD'] == 'OPTIONS') {
    http_response_code(200);
    exit();
}

// Database connection (MySQLi)
function getConnection() {
    $conn = new mysqli(DB_HOST, DB_USER, DB_PASS, DB_NAME, DB_PORT);
    
    if ($conn->connect_error) {
        die(json_encode([
            'success' => false,
            'message' => 'Database connection failed: ' . $conn->connect_error
        ]));
    }
    
    $conn->set_charset("utf8mb4");
    return $conn;
}

// PDO Database connection
function getPDOConnection() {
    try {
        $dsn = "mysql:host=" . DB_HOST . ";port=" . DB_PORT . ";dbname=" . DB_NAME . ";charset=utf8mb4";
        $pdo = new PDO($dsn, DB_USER, DB_PASS);
        $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        $pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);
        return $pdo;
    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode([
            'success' => false,
            'message' => 'Database connection failed: ' . $e->getMessage()
        ]);
        exit;
    }
}

// Global PDO instance (lazy initialization)
$pdo = null;
function getPDO() {
    global $pdo;
    if ($pdo === null) {
        $pdo = getPDOConnection();
    }
    return $pdo;
}

// Auto-initialize PDO for scripts that need it
$pdo = getPDOConnection();

// Response helper
function sendResponse($success, $message, $data = null, $code = 200) {
    http_response_code($code);
    $response = [
        'success' => $success,
        'message' => $message
    ];
    if ($data !== null) {
        $response['data'] = $data;
    }
    echo json_encode($response);
    exit();
}

// JWT functions
function generateToken($userId) {
    $header = base64_encode(json_encode(['typ' => 'JWT', 'alg' => 'HS256']));
    $payload = base64_encode(json_encode([
        'user_id' => $userId,
        'exp' => time() + (60 * 60 * 24 * 30) // 30 days
    ]));
    $signature = base64_encode(hash_hmac('sha256', "$header.$payload", JWT_SECRET, true));
    return "$header.$payload.$signature";
}

function verifyToken($token) {
    $parts = explode('.', $token);
    if (count($parts) !== 3) {
        return false;
    }
    
    list($header, $payload, $signature) = $parts;
    $expectedSignature = base64_encode(hash_hmac('sha256', "$header.$payload", JWT_SECRET, true));
    
    if ($signature !== $expectedSignature) {
        return false;
    }
    
    $payloadData = json_decode(base64_decode($payload), true);
    
    if ($payloadData['exp'] < time()) {
        return false;
    }
    
    return $payloadData['user_id'];
}

// Get user from token
function getUserFromToken() {
    $headers = getallheaders();
    $authHeader = isset($headers['Authorization']) ? $headers['Authorization'] : '';
    
    if (empty($authHeader) || !preg_match('/Bearer\s+(.*)$/i', $authHeader, $matches)) {
        sendResponse(false, 'Authorization token required', null, 401);
    }
    
    $token = $matches[1];
    $userId = verifyToken($token);
    
    if (!$userId) {
        sendResponse(false, 'Invalid or expired token', null, 401);
    }
    
    return $userId;
}
?>
