<?php
require 'config.php';

$result = $conn->query("SELECT * FROM reports ORDER BY created_at DESC, id DESC");

// Fungsi pendek untuk paparkan teks dengan selamat (cegah XSS)
function e($text) {
    return htmlspecialchars($text ?? '', ENT_QUOTES, 'UTF-8');
}

// Warna lencana ikut kategori (sama dengan warna marker di app nanti)
$badgeClass = [
    'Needs Help'      => 'help',
    'Feeding Spot'    => 'feed',
    'Up for Adoption' => 'adopt',
];
?>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>PawsMap - All Reports</title>
  <style>
    body { font-family: Arial, sans-serif; margin: 24px; background: #f7f7f7; color: #222; }
    h1 { margin-bottom: 4px; }
    table { width: 100%; border-collapse: collapse; background: #fff; }
    th, td { padding: 10px; border-bottom: 1px solid #ddd; text-align: left; vertical-align: top; font-size: 14px; }
    th { background: #333; color: #fff; }
    .badge { padding: 3px 8px; border-radius: 10px; font-size: 12px; color: #fff; white-space: nowrap; }
    .help  { background: #d32f2f; }
    .feed  { background: #f57c00; }
    .adopt { background: #388e3c; }
    .ua { font-size: 12px; color: #666; max-width: 260px; word-break: break-word; }
  </style>
</head>
<body>
  <h1>PawsMap Reports</h1>
  <p>Total reports: <?= $result->num_rows ?></p>

  <table>
    <tr>
      <th>#</th>
      <th>Username</th>
      <th>Date &amp; time</th>
      <th>Category</th>
      <th>Description</th>
      <th>Location (lat, lng)</th>
      <th>Device / user-agent</th>
    </tr>

    <?php while ($row = $result->fetch_assoc()): ?>
    <tr>
      <td><?= e($row['id']) ?></td>
      <td><?= e($row['username']) ?></td>
      <td><?= e(date('d M Y, h:i A', strtotime($row['created_at']))) ?></td>
      <td>
        <span class="badge <?= $badgeClass[$row['category']] ?? '' ?>">
          <?= e($row['category']) ?>
        </span>
      </td>
      <td><?= nl2br(e($row['description'])) ?></td>
      <td>
        <a href="https://www.google.com/maps?q=<?= e($row['latitude']) ?>,<?= e($row['longitude']) ?>" target="_blank">
          <?= e($row['latitude']) ?>, <?= e($row['longitude']) ?>
        </a>
      </td>
      <td>
        <strong><?= e($row['device_info']) ?></strong>
        <div class="ua"><?= e($row['user_agent']) ?></div>
      </td>
    </tr>
    <?php endwhile; ?>
  </table>
</body>
</html>