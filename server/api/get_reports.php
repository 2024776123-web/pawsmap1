<?php
require '../config.php';
header('Content-Type: application/json');

$sql = "SELECT id, username, category, description, latitude, longitude, created_at
        FROM reports
        ORDER BY created_at DESC";

$result = $conn->query($sql);

$reports = [];
while ($row = $result->fetch_assoc()) {
    $row['latitude']  = (float) $row['latitude'];
    $row['longitude'] = (float) $row['longitude'];
    $reports[] = $row;
}

echo json_encode($reports);