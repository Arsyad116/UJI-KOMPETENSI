<?php
require_once '../config.php';
$input = json_decode(file_get_contents('php://input'), true);
$to = isset($input['to']) ? trim($input['to']) : null;
$flow = isset($input['flow']) ? trim($input['flow']) : 'login';
$captchaToken = isset($input['captcha_token']) ? trim($input['captcha_token']) : '';

if (!$to || !filter_var($to, FILTER_VALIDATE_EMAIL)) {
    sendResponse(false, 'Valid email is required', null, 400);
}

if (!in_array($flow, ['login', 'register', 'reset_password'], true)) {
    sendResponse(false, 'Invalid OTP flow', null, 400);
}

$brevoApiKey = apiEnv('BREVO_API_KEY');
$fromEmail = apiEnv('MAIL_FROM_EMAIL');
$fromName = apiEnv('MAIL_FROM_NAME', 'SnoopKick');
if (
    !$brevoApiKey ||
    !$fromEmail ||
    $brevoApiKey === 'ISI_API_KEY_BREVO_DI_SINI' ||
    $fromEmail === 'your-verified-sender@example.com'
) {
    sendResponse(false, 'Layanan email OTP belum dikonfigurasi. Isi BREVO_API_KEY dan MAIL_FROM_EMAIL di api/.env.', null, 503);
}

$conn = getConnection();
$stmt = $conn->prepare('SELECT id FROM users WHERE email = ?');
$stmt->bind_param('s', $to);
$stmt->execute();
$exists = $stmt->get_result()->num_rows > 0;
$stmt->close();
$conn->close();

if ($flow === 'login' && !$exists) {
    sendResponse(false, 'No account found for this email', null, 404);
}

if ($flow === 'register' && $exists) {
    sendResponse(false, 'Email already registered', null, 409);
}

if ($flow === 'register') {
    $captcha = verifyRecaptchaEnterpriseToken($captchaToken, 'signup');
    if (!$captcha['valid']) {
        sendResponse(false, $captcha['message'], null, $captcha['http_code']);
    }
}

$code = (string) random_int(100000, 999999);
$storeFile = __DIR__ . '/../tmp_otps.json';
$data = [];
if (file_exists($storeFile)) {
    $data = json_decode(file_get_contents($storeFile), true) ?: [];
}

$data[$to] = [
    'code' => $code,
    'flow' => $flow,
    'attempts' => 0,
    'expires_at' => time() + 300
];
if (file_put_contents($storeFile, json_encode($data), LOCK_EX) === false) {
    sendResponse(false, 'Unable to create OTP', null, 500);
}

if (!function_exists('curl_init')) {
    unset($data[$to]);
    file_put_contents($storeFile, json_encode($data), LOCK_EX);
    sendResponse(false, 'PHP cURL belum aktif. Aktifkan extension=curl di php.ini lalu restart Apache.', null, 503);
}

$payload = json_encode([
    'sender' => ['name' => $fromName, 'email' => $fromEmail],
    'to' => [['email' => $to]],
    'subject' => 'Kode OTP SnoopKick',
    'htmlContent' => '<p>Kode verifikasi SnoopKick Anda:</p><h1 style="letter-spacing: 8px;">' . $code . '</h1><p>Kode berlaku selama 5 menit. Jangan bagikan kode ini kepada siapa pun.</p>',
    'textContent' => 'Kode verifikasi SnoopKick: ' . $code . '. Kode berlaku selama 5 menit.'
]);

$curl = curl_init('https://api.brevo.com/v3/smtp/email');
curl_setopt_array($curl, [
    CURLOPT_POST => true,
    CURLOPT_RETURNTRANSFER => true,
    CURLOPT_CONNECTTIMEOUT => 10,
    CURLOPT_TIMEOUT => 20,
    CURLOPT_HTTPHEADER => [
        'accept: application/json',
        'api-key: ' . $brevoApiKey,
        'content-type: application/json'
    ],
    CURLOPT_POSTFIELDS => $payload
]);
$responseBody = curl_exec($curl);
$curlError = curl_error($curl);
$httpCode = (int) curl_getinfo($curl, CURLINFO_HTTP_CODE);

if ($responseBody === false || $httpCode < 200 || $httpCode >= 300) {
    unset($data[$to]);
    file_put_contents($storeFile, json_encode($data), LOCK_EX);
    error_log('SnoopKick OTP Brevo error: HTTP ' . $httpCode . ' ' . $curlError . ' ' . $responseBody);
    if ($httpCode === 401 || $httpCode === 403) {
        sendResponse(false, 'Brevo API key ditolak. Periksa BREVO_API_KEY di api/.env.', null, 502);
    }
    sendResponse(false, 'Email OTP gagal dikirim melalui Brevo. Periksa konfigurasi Brevo dan koneksi internet server.', null, 502);
}

sendResponse(true, 'OTP sent to your email');
