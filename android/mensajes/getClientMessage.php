<?php
header('Content-Type: application/json; charset=utf-8');

//Conexión a la bd
require_once("../conexion.php"); 

if (!isset($_GET['email'])) {
    echo json_encode(["error" => "Falta el parámetro email"]);
    exit;
}

$emailCliente = $_GET['email'];

// Consulta: obtener respuestas del asesor dirigidas al cliente
$sql = "SELECT r.ID, r.ID_mensaje, r.Email_destino, r.Contenido, r.Fecha,
               m.Asunto
        FROM respuestas_asesor r
        INNER JOIN mensajes_cliente m ON r.ID_mensaje = m.ID
        WHERE r.Email_destino = ?
        ORDER BY r.Fecha DESC";

$stmt = $db->prepare($sql);
$stmt->execute([$emailCliente]);
$result = $stmt->fetchAll(PDO::FETCH_ASSOC);

$mensajes = [];
foreach ($result as $row) {
    $mensajes[] = [
        "id" => intval($row["ID"]),
        "id_mensaje" => intval($row["ID_mensaje"]),
        "email" => "asesor@empresa.com", // remitente fijo
        "asunto" => "Re: " . $row["Asunto"],
        "mensaje" => $row["Contenido"],
        "fecha" => $row["Fecha"],
        "leido" => false // puedes añadir lógica si gestionas lectura
    ];
}

echo json_encode($mensajes, JSON_UNESCAPED_UNICODE);
?>
