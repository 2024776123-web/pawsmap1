<?php
require '../config.php';
header('Content-Type: application/json');

// 1. Terima POST sahaja
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['success' => false, 'message' => 'Use POST']);
    exit;
}

// 2. Ambil data yang dihantar
$username    = trim($_POST['username'] ?? '');
$category    = trim($_POST['category'] ?? '');
$description = trim($_POST['description'] ?? '');
$latitude    = filter_var($_POST['latitude'] ?? '', FILTER_VALIDATE_FLOAT);
$longitude   = filter_var($_POST['longitude'] ?? '', FILTER_VALIDATE_FLOAT);
$device_info = trim($_POST['device_info'] ?? '');
$user_agent  = $_SERVER['HTTP_USER_AGENT'] ?? '';

// 3. Validasi
$errors = [];
$allowed = ['Needs Help', 'Feeding Spot', 'Up for Adoption'];

if ($username === '' || mb_strlen($username) > 100) {
    $errors[] = 'Name is required (max 100 characters)';
}
if (!in_array($category, $allowed, true)) {
    $errors[] = 'Invalid category';
}
if ($description === '') {
    $errors[] = 'Description is required';
}
if ($latitude === false || $latitude < -90 || $latitude > 90) {
    $errors[] = 'Invalid latitude';
}
if ($longitude === false || $longitude < -180 || $longitude > 180) {
    $errors[] = 'Invalid longitude';
}

if (!empty($errors)) {
    http_response_code(400);
    echo json_encode(['success' => false, 'message' => implode(', ', $errors)]);
    exit;
}

// Potong teks panjang supaya muat dalam VARCHAR(255)
$user_agent  = mb_substr($user_agent, 0, 255);
$device_info = mb_substr($device_info, 0, 255);

// 4. Simpan guna prepared statement
$stmt = $conn->prepare(
    "INSERT INTO reports (username, category, description, latitude, longitude, user_agent, device_info)
     VALUES (?, ?, ?, ?, ?, ?, ?)"
);
$stmt->bind_param("sssddss", $username, $category, $description, $latitude, $longitude, $user_agent, $device_info);

// 5. Balas kepada app
if ($stmt->execute()) {
    http_response_code(201);
    echo json_encode(['success' => true, 'message' => 'Report saved', 'id' => $stmt->insert_id]);
} else {
    http_response_code(500);
    echo json_encode(['success' => false, 'message' => 'Failed to save report']);
}