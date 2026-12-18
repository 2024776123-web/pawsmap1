<?php
$host = "localhost";
$user = "root";
$pass = "ISI_PASSWORD_DI_SINI";";
$db   = "pawsmap";

$conn = new mysqli($host, $user, $pass, $db);

if ($conn->connect_error) {
    http_response_code(500);
    header('Content-Type: application/json');
    die(json_encode(['success' => false, 'message' => 'Database connection failed']));
}

$conn->set_charset("utf8mb4");